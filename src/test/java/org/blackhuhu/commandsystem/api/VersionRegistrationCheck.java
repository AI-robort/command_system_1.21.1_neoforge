package org.blackhuhu.commandsystem.api;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.modscan.ModClassVisitor;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.blackhuhu.commandsystem.api.util.version.Version;
import org.blackhuhu.commandsystem.version.VersionManager;
import org.blackhuhu.commandsystem.version.VersionManager.Entry;
import org.blackhuhu.commandsystem.version.VersionManager.Result;
import org.objectweb.asm.ClassReader;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** 用本项目实际使用的 FML 扫描器验证版本归属和分发，不启动 Minecraft。 */
public final class VersionRegistrationCheck {
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    private @interface Module {}

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    private @interface Plain {}

    @Version("1.9") @Module @Plain
    static class Old {
        Old() { throw new AssertionError("落选类不应实例化"); }
        void follow() {}
    }

    @Module @Plain @Version("1.10")
    static class New {
        @Module void patrol() {}
    }

    @Module @Version("1.10.0")
    static class Equal {}

    @Module @Plain
    static class Missing extends Old {}

    @Version("  ") @Module
    static class Blank {}

    public static void main(String[] args) throws Exception {
        check(Arrays.equals(Version.class.getAnnotation(Target.class).value(),
                new ElementType[]{ElementType.TYPE}), "版本只能标在类上");

        Map<String, Entry<Lazy<Object>>> entries = new HashMap<>();
        var constructions = new AtomicInteger();
        var versions = new VersionManager<>("server/backend", entries);
        check(versions.currentVersion("entity").isEmpty(), "空注册表");
        List<Result> results = new ArrayList<>();
        Map<String, String> plain = new HashMap<>();
        AutoRegistry.VersionedRegistryHandler versioned = (data, dist, modId, version) -> {
            String name = data.clazz().getClassName();
            Lazy<Object> factory = Lazy.of(() -> {
                constructions.incrementAndGet();
                try {
                    return Class.forName(name).getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError(name, e);
                }
            });
            results.add(versions.register("entity", new Entry<>(version, modId, name, factory)));
        };
        Map<String, AutoRegistry.RegistryHandler> handlers = Map.of(
                Module.class.getName(), versioned,
                Plain.class.getName(), (data, dist, modId) -> plain.put("entity", data.clazz().getClassName()));

        AutoRegistry.scan(read(Old.class, Missing.class), Dist.DEDICATED_SERVER, "base", handlers);
        check(plain.get("entity").equals(Missing.class.getName()), "普通注册忽略版本，保留最后一项");
        AutoRegistry.scan(read(New.class, Blank.class, Equal.class), Dist.DEDICATED_SERVER, "addon", handlers);
        AutoRegistry.scan(read(Old.class), Dist.DEDICATED_SERVER, "base", handlers);
        check(results.equals(List.of(Result.INSERTED, Result.REPLACED, Result.SKIPPED_EQUAL, Result.SKIPPED_LOWER)),
                "版本顺序、缺失或空版本、方法过滤、同版本继续扫描 " + results);
        check(versions.currentVersion("entity").orElseThrow().equals("1.10"), "同版不能改写原声明");
        Entry<Lazy<Object>> selected = entries.get("entity");
        check(selected.provider().equals("addon") && selected.member().equals(New.class.getName()), "整条替换");

        check(constructions.get() == 0, "扫描、比较和查版本都不应构造实例");
        Object instance = concurrentFirstUse(selected.declaration());
        check(instance instanceof New && constructions.get() == 1, "只有胜出类应构造一次");
        var methods = Arrays.stream(instance.getClass().getDeclaredMethods()).map(m -> m.getName()).toList();
        check(methods.equals(List.of("patrol")), "旧类的 follow 不应留在新实例中");
        check(versions.compare("1.0-beta", "1.0") < 0, "预发布版本应低于正式版本");
        System.out.println("VersionRegistrationCheck passed");
    }

    private static Object concurrentFirstUse(Lazy<Object> factory) throws Exception {
        int workers = 8;
        var start = new CyclicBarrier(workers);
        List<Future<Object>> calls = new ArrayList<>();
        try (var pool = Executors.newFixedThreadPool(workers)) {
            for (int i = 0; i < workers; i++) {
                calls.add(pool.submit(() -> {
                    start.await(10, TimeUnit.SECONDS);
                    return factory.get();
                }));
            }
            Object first = calls.getFirst().get(10, TimeUnit.SECONDS);
            for (var call : calls) {
                check(call.get(10, TimeUnit.SECONDS) == first, "并发首次调用必须取得同一实例");
            }
            check(factory.get() == first, "后续调用应复用已构造的实例");
            return first;
        }
    }

    /** 保持 FML 的插入顺序，并让重复遍历同一文件的注解在测试中直接失败。 */
    private static final class SinglePassScanData extends ModFileScanData {
        private final Set<AnnotationData> annotations = new LinkedHashSet<>() {
            private boolean iterated;

            @Override
            public Iterator<AnnotationData> iterator() {
                check(!iterated, "同一文件的注解被重复扫描");
                iterated = true;
                return super.iterator();
            }
        };

        @Override
        public Set<AnnotationData> getAnnotations() {
            return annotations;
        }
    }

    static ModFileScanData read(Class<?>... types) throws Exception {
        var data = new SinglePassScanData();
        for (Class<?> type : types) {
            var visitor = new ModClassVisitor();
            new ClassReader(type.getName()).accept(visitor,
                    ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            visitor.buildData(data.getClasses(), data.getAnnotations());
        }
        return data;
    }

    private static void check(boolean passed, String message) {
        if (!passed) {
            throw new AssertionError(message);
        }
    }
}
