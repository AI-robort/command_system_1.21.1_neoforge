package org.blackhuhu.commandsystem.util.data_object;

import org.blackhuhu.commandsystem.api.DataObject;
import org.blackhuhu.commandsystem.api.data.DataType;
import org.blackhuhu.commandsystem.api.data.DataValue;
import org.blackhuhu.commandsystem.api.data.codec.DataObjectCodec;
import org.squiddev.cobalt.Constants;
import org.squiddev.cobalt.LuaError;
import org.squiddev.cobalt.LuaString;
import org.squiddev.cobalt.LuaTable;
import org.squiddev.cobalt.LuaValue;
import org.squiddev.cobalt.function.LibFunction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.blackhuhu.commandsystem.auto_register.data_object_type_register.BuiltinCodecs.luaBytes;
import static org.blackhuhu.commandsystem.auto_register.data_object_type_register.BuiltinCodecs.text;
import static org.blackhuhu.commandsystem.auto_register.data_object_type_register.BuiltinCodecs.utf8;
import static org.squiddev.cobalt.Constants.NIL;
import static org.squiddev.cobalt.ValueFactory.userdataOf;
import static org.squiddev.cobalt.ValueFactory.valueOf;
import static org.squiddev.cobalt.ValueFactory.varargsOf;

/** 每次投影都创建当前帧私有的 Lua 数据。这里不保存 Lua 表、视图或状态。 */
final class LuaProjection {
    private final DataCodecRegistryImpl registry;

    LuaProjection(DataCodecRegistryImpl registry) {
        this.registry = registry;
    }

    LuaValue table(DataObject object) {
        LuaTable result = new LuaTable();
        object.values().forEach((key, field) -> {
            LuaValue value = registry.toLua(field).orElse(NIL);
            if (!value.isNil()) result.rawsetImpl(valueOf(utf8(key)), value);
        });
        return result;
    }

    LuaValue list(List<DataValue> fields) {
        LuaTable result = new LuaTable(fields.size(), 0);
        int index = 1;
        for (DataValue field : fields) {
            LuaValue value = registry.toLua(field).orElse(NIL);
            if (!value.isNil()) result.rawset(index, value);
            index++;
        }
        return result;
    }

    LuaValue view(DataObject object) {
        Map<String, DataValue> fields = object.values();
        Map<String, LuaValue> cache = new HashMap<>();
        LuaTable meta = new LuaTable();
        meta.rawsetImpl(Constants.METATABLE, Constants.FALSE);
        meta.rawsetImpl(Constants.NEWINDEX, LibFunction.create((LibFunction.ThreeArg) (state, self, key, value) -> {
            throw new LuaError("DataObject view is read-only");
        }));
        meta.rawsetImpl(Constants.INDEX, LibFunction.create((LibFunction.TwoArg) (state, self, key) -> {
            if (!(key instanceof LuaString name) || name.length() > registry.codec().limits().keyBytes()) return NIL;
            String field;
            try {
                field = text(luaBytes(name));
            } catch (IllegalArgumentException invalidUtf8) {
                return NIL;
            }
            return read(fields, cache, field);
        }));
        meta.rawsetImpl(Constants.PAIRS, LibFunction.createV((state, args) -> {
            var keys = fields.keySet().iterator();
            var next = LibFunction.createV((vm, ignored) -> {
                while (keys.hasNext()) {
                    String key = keys.next();
                    LuaValue value = read(fields, cache, key);
                    if (!value.isNil()) return varargsOf(valueOf(utf8(key)), value);
                }
                return NIL;
            });
            return varargsOf(next, args.first(), NIL);
        }));
        return userdataOf(new Object(), meta);
    }

    private LuaValue read(Map<String, DataValue> fields, Map<String, LuaValue> cache, String key) throws LuaError {
        DataValue field = fields.get(key);
        if (field == null) return NIL;
        try {
            return cache.computeIfAbsent(key, ignored -> DataTypes.OBJECT.equals(field.type())
                    ? view(registry.object(field)) : registry.toLua(field).orElse(NIL));
        } catch (IllegalArgumentException failure) {
            throw new LuaError(valueOf(utf8("读取字段 " + key + " 失败: " + failure.getMessage())));
        }
    }

    DataValue fromTable(DataType type, LuaValue value) {
        if (!(value instanceof LuaTable table) || !(DataTypes.OBJECT.equals(type) || DataTypes.LIST.equals(type))) {
            throw new IllegalArgumentException("容器转换需要 Lua 表和对象或列表类型");
        }
        try {
            return registry.fromJava(type, new Reader().container(table, type, 1));
        } catch (LuaError e) {
            throw new IllegalArgumentException("无法遍历 Lua 表", e);
        }
    }

    /** 只读原始键值，不调用用户的 __pairs、__len 或 __index。整棵树共享一次额度。 */
    private final class Reader {
        private final DataObjectCodec.Limits limits = registry.codec().limits();
        private final IdentityHashMap<LuaTable, Boolean> active = new IdentityHashMap<>();
        private int remaining = limits.elements();
        private int remainingBytes = limits.objectBytes();

        /** 重复引用同一 Lua 字符串时，展开前就限制复制出的总字节数。 */
        private void consumeBytes(int count) {
            if (count > remainingBytes) throw new IllegalArgumentException("Lua 表内容超出字节限额");
            remainingBytes -= count;
        }

        Object container(LuaTable table, DataType expected, int depth) throws LuaError {
            if (depth > limits.depth()) throw new IllegalArgumentException("Lua 表嵌套过深");
            if (active.put(table, Boolean.TRUE) != null) throw new IllegalArgumentException("Lua 表循环引用");
            try {
                var pair = table.next(NIL);
                // 嵌套空表按对象处理。最外层由调用方的完整类型指定。
                boolean list = expected == null ? pair.first().type() == Constants.TNUMBER : DataTypes.LIST.equals(expected);
                if (list) {
                    int size = 0;
                    int maxIndex = 0;
                    for (; !pair.first().isNil(); pair = table.next(pair.first())) {
                        if (--remaining < 0) throw new IllegalArgumentException("Lua 列表元素超限");
                        LuaValue key = pair.first();
                        if (key.type() != Constants.TNUMBER) throw new IllegalArgumentException("Lua 列表需要数字键");
                        double index = key.toDouble();
                        if (index < 1 || index > limits.elements() || index != Math.rint(index)) {
                            throw new IllegalArgumentException("Lua 列表必须使用连续的正整数键");
                        }
                        maxIndex = Math.max(maxIndex, (int) index);
                        size++;
                    }
                    // 先校验连续性，不能按不可信的最大下标预分配。
                    if (size != maxIndex) throw new IllegalArgumentException("Lua 列表不能有空洞");
                    List<Object> result = new ArrayList<>(size);
                    for (int i = 0; i < size; i++) result.add(element(table.rawget(i + 1), depth));
                    return result;
                }
                Map<String, Object> result = new LinkedHashMap<>();
                for (; !pair.first().isNil(); pair = table.next(pair.first())) {
                    if (--remaining < 0 || result.size() >= limits.fields()) throw new IllegalArgumentException("Lua 对象字段超限");
                    if (!(pair.first() instanceof LuaString key) || key.length() == 0 || key.length() > limits.keyBytes()) {
                        throw new IllegalArgumentException("Lua 对象需要有效的字符串键");
                    }
                    consumeBytes(key.length());
                    result.put(text(luaBytes(key)), element(pair.arg(2), depth));
                }
                return result;
            } finally {
                active.remove(table);
            }
        }

        private Object element(LuaValue value, int depth) throws LuaError {
            if (value instanceof LuaTable table) return container(table, null, depth + 1);
            DataType type = switch (value.type()) {
                case Constants.TBOOLEAN -> DataTypes.BOOLEAN;
                case Constants.TSTRING -> {
                    int length = ((LuaString) value).length();
                    if (length > limits.valueBytes()) throw new IllegalArgumentException("Lua 字符串超限");
                    consumeBytes(length);
                    yield DataTypes.STRING;
                }
                case Constants.TNUMBER -> {
                    double n = value.toDouble();
                    yield n == Math.rint(n) && n >= -0x1p63 && n < 0x1p63 ? DataTypes.LONG : DataTypes.DOUBLE;
                }
                default -> throw new IllegalArgumentException("不支持的 Lua 表元素类型 " + value.typeName());
            };
            return registry.fromLua(type, value).orElseThrow(() -> new IllegalArgumentException("缺少 Lua 转换器 " + type));
        }
    }
}
