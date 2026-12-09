package org.blackhuhu.commandsystem.util.data_object;

import org.blackhuhu.commandsystem.api.DataObject;
import org.blackhuhu.commandsystem.register_list.DataObjectTypeRegister;
import org.squiddev.cobalt.LuaState;
import org.squiddev.cobalt.LuaTable;
import org.squiddev.cobalt.LuaThread;
import org.squiddev.cobalt.ValueFactory;
import org.squiddev.cobalt.compiler.LoadState;
import org.squiddev.cobalt.lib.CoreLibraries;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;

/** 用真实 Cobalt 脚本检查帧内视图、双向转换和错误隔离。 */
public final class LuaProjectionCheck {
    private LuaProjectionCheck() {}

    public static void main(String[] args) {
        run(DataObjectTypeRegister.builtins().create());
    }

    public static void run(DataObjectCodecImpl codec) {
        try {
            exercise(codec);
        } catch (Exception failure) {
            throw new AssertionError("Lua 数据投影失败", failure);
        }
    }

    private static void exercise(DataObjectCodecImpl codec) throws Exception {
        var registry = codec.registry();
        var state = new LuaState();
        CoreLibraries.standardGlobals(state);
        var globals = state.globals();
        var data = codec.builder().put("名称", "仓库🌍")
                .put("mesh", new byte[]{1, 2})
                .put("position", Map.of("x", 9))
                .putNull("empty")
                .put("items", Arrays.asList(1, null, new byte[]{3}, "四"))
                .build();
        globals.rawset("view", registry.toLuaView(data));
        globals.rawset("other", registry.toLuaView(data));
        globals.rawset("copy", registry.toLuaTable(data));
        var malformed = data.with("bad", registry.raw(DataTypes.LONG, new byte[1]));
        globals.rawset("lazy", registry.toLuaView(malformed));
        invalid(() -> registry.toLuaTable(malformed));

        String script = """
                assert(view["名称"] == "仓库🌍" and copy["名称"] == "仓库🌍")
                assert(view.mesh == nil and view.empty == nil and view.none == nil)
                assert(view.items[1] == 1 and view.items[2] == nil and view.items[3] == nil and view.items[4] == "四")
                assert(view.position == view.position and view.position ~= other.position)
                assert(not pcall(function() view.position = {} end))
                assert(not pcall(function() view.position.x = 8 end))
                assert(not pcall(rawset, view, "position", 0))
                assert(getmetatable(view) == false)
                copy.position.x = 7
                assert(view.position.x == 9 and other.position.x == 9)
                local keys = {}
                for k, v in pairs(view) do
                    assert(v == view[k])
                    keys[#keys + 1] = k
                end
                assert(table.concat(keys, ",") == "名称,position,items")
                assert(lazy.position.x == 9 and not pcall(function() return lazy.bad end))
                local cyclic = {}
                cyclic.self = cyclic
                local shared = {x = 1}
                local result = {["地名"] = "城堡", ["a.b"] = true, scores = {1, 2.5}, nested = shared}
                return result, {shared, shared}, cyclic, {[1]=1, [3]=3}, {true, extra=true}, {bad=function() end}
                """;
        var chunk = LoadState.load(state, new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)),
                "@data-object-check.lua", globals);
        var results = LuaThread.runMain(state, chunk);
        DataObject object = registry.object(registry.fromLua(DataTypes.OBJECT, results.arg(1)).orElseThrow());
        check(object.getString("地名").equals("城堡") && object.getBoolean("a\\.b"));
        check(object.getInt("nested.x") == 1 && data.getInt("position.x") == 9);
        check(registry.toJava(object.getList("scores").get(1), Double.class) == 2.5);
        check(registry.list(registry.fromLua(DataTypes.LIST, results.arg(2)).orElseThrow()).size() == 2);
        invalid(() -> registry.fromLua(DataTypes.OBJECT, results.arg(3)));
        invalid(() -> registry.fromLua(DataTypes.LIST, results.arg(4)));
        invalid(() -> registry.fromLua(DataTypes.LIST, results.arg(5)));
        invalid(() -> registry.fromLua(DataTypes.OBJECT, results.arg(6)));

        LuaTable invalidKey = new LuaTable();
        invalidKey.rawsetImpl(ValueFactory.valueOf(new byte[]{(byte) 0xff}), ValueFactory.valueOf(1));
        invalid(() -> registry.fromLua(DataTypes.OBJECT, invalidKey));
        LuaTable deep = new LuaTable();
        LuaTable cursor = deep;
        for (int i = 0; i < codec.limits().depth(); i++) {
            LuaTable child = new LuaTable();
            cursor.rawset("next", child);
            cursor = child;
        }
        invalid(() -> registry.fromLua(DataTypes.OBJECT, deep));
    }

    private static void invalid(Runnable operation) {
        try {
            operation.run();
            throw new AssertionError("应拒绝不合法的 Lua 值");
        } catch (IllegalArgumentException expected) {
            // 数据转换失败，调用方未收到半成品。
        }
    }

    private static void check(boolean passed) {
        if (!passed) throw new AssertionError("Lua 内容不匹配");
    }
}
