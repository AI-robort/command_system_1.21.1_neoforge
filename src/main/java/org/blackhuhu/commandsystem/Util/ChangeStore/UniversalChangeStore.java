package org.blackhuhu.commandsystem.Util.ChangeStore;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.apache.logging.log4j.util.TriConsumer;
import org.blackhuhu.commandsystem.API.ChangeCodec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UniversalChangeStore {

    public enum ChangeOp {
        SET,
        ADD,
        REDUCE,
        CLEAR
    }

    public record ChangeRecord(String path, ChangeOp op, byte[] payload) {}

    public UniversalChangeStore() {}

    // 复制构造器（深拷贝 records）
    public UniversalChangeStore(UniversalChangeStore other) {
        this.records.addAll(other.records);
    }


    /* ================= 注册表 ================= */

    private static final Map<String, ChangeBinding<?, ?>> BINDINGS = new HashMap<>();

    public static <TGT, VAL> void register(
            String path,
            ChangeCodec<VAL> codec,
            TriConsumer<TGT, ChangeOp, VAL> applier
    ) {
        BINDINGS.put(path, new ChangeBinding<>(codec, applier));
    }

    /* ================= 存储 ================= */

    private final List<ChangeRecord> records = new ArrayList<>();

    /* ================= 自动序列化写入 ================= */

    public <VAL> void addAuto(String path, ChangeOp op, VAL value) {
        @SuppressWarnings("unchecked")
        ChangeBinding<?, VAL> binding =
                (ChangeBinding<?, VAL>) BINDINGS.get(path);

        if (binding == null) {
            throw new IllegalStateException("No binding registered for path: " + path);
        }

        FriendlyByteBuf tmp = new FriendlyByteBuf(Unpooled.buffer());
        binding.codec().encode(tmp, value);

        byte[] data = new byte[tmp.readableBytes()];
        tmp.getBytes(0, data);

        records.add(new ChangeRecord(path, op, data));
    }

    public boolean isEmpty() {
        return records.isEmpty();
    }

    public List<ChangeRecord> getAll() {
        return records;
    }

    public void clear() {
        records.clear();
    }

    /* ================= 网络写入 ================= */

    public void writeToBuf(FriendlyByteBuf buf) {
        buf.writeVarInt(records.size());

        for (ChangeRecord r : records) {
            buf.writeUtf(r.path());
            buf.writeEnum(r.op());

            buf.writeVarInt(r.payload().length);
            buf.writeBytes(r.payload());
        }
    }

    /* ================= 网络读取 ================= */

    public static UniversalChangeStore readFromBuf(FriendlyByteBuf buf) {
        UniversalChangeStore store = new UniversalChangeStore();

        int size = buf.readVarInt();
        for (int i = 0; i < size; i++) {
            String path = buf.readUtf();
            ChangeOp op = buf.readEnum(ChangeOp.class);

            int len = buf.readVarInt();
            byte[] data = new byte[len];
            buf.readBytes(data);

            store.records.add(new ChangeRecord(path, op, data));
        }

        return store;
    }

    /* ================= 自动反序列化 + 应用 ================= */

    @SuppressWarnings("unchecked")
    public <TARGET> void applyAllTo(TARGET target) {
        for (ChangeRecord r : records) {
            ChangeBinding<TARGET, Object> binding =
                    (ChangeBinding<TARGET, Object>) BINDINGS.get(r.path());

            if (binding == null) {
                System.err.println("[UniversalChangeStore] No binding for path: " + r.path());
                continue;
            }

            FriendlyByteBuf tmp =
                    new FriendlyByteBuf(Unpooled.wrappedBuffer(r.payload()));

            Object value = binding.codec().decode(tmp);
            binding.applier().accept(target, r.op(), value);
        }
    }

    public record ChangeBinding<TARGET, VALUE>(ChangeCodec<VALUE> codec, TriConsumer<TARGET, ChangeOp, VALUE> applier) {}
}



