package org.blackhuhu.commandsystem.Util.FileProcess;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.client.renderer.texture.DynamicTexture;
import org.blackhuhu.commandsystem.API.GuiFunction.IOSupplier;
import org.jetbrains.annotations.NotNull;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public final class ImageResource implements AutoCloseable {

    /* =========================================================
       全局管理器,多线程图片加载函数
       ========================================================= */

    private static final class Manager {

        private static final ExecutorService IO_POOL =
                Executors.newFixedThreadPool(
                        Math.max(2, Runtime.getRuntime().availableProcessors())
                );

        private static final ConcurrentHashMap<String, CompletableFuture<ImageResource>> CACHE =
                new ConcurrentHashMap<>();

        private static final ConcurrentLinkedQueue<ImageResource> LRU =
                new ConcurrentLinkedQueue<>();

        private static final AtomicLong TOTAL_MEMORY = new AtomicLong();

        private static final long MAX_MEMORY =
                256L * 1024 * 1024; // 256MB


        private static void register(ImageResource resource) {

            LRU.add(resource);

            TOTAL_MEMORY.addAndGet(resource.sizeBytes);

            cleanup();
        }


        private static void cleanup() {

            while (TOTAL_MEMORY.get() > MAX_MEMORY) {

                ImageResource oldest = LRU.poll();

                if (oldest == null)
                    return;

                if (oldest.refCount.get() == 0) {

                    oldest.forceRelease();

                    TOTAL_MEMORY.addAndGet(-oldest.sizeBytes);

                    CACHE.remove(oldest.key);

                } else {

                    LRU.add(oldest);

                    return;
                }
            }
        }


        private static CompletableFuture<ImageResource> load(
                String key,
                IOSupplier<InputStream> supplier
        ) {
            // 核心：Map的compute方法（原子操作），解决并发加载同一key的问题
            return CACHE.compute(key, (k, existing) -> {
                // 缓存命中：已有该key对应的图片资源Future
                if (existing != null) {
                    // thenApply：在Future完成后，对结果做同步处理（不新开线程）
                    return existing.thenApply(resource -> {
                        // retain()：资源引用计数+1，防止图片资源被GC回收
                        resource.retain();
                        return resource;
                    });
                }

                // 缓存未命中：异步加载+烘焙图片
                return CompletableFuture
                        // 1. 异步加载图片：loadImage是实际读取/解析图片的逻辑，用IO_POOL线程池
                        .supplyAsync(() -> loadImage(key, supplier), IO_POOL)
                        // 2. 烘焙处理：bakeAsync返回CompletableFuture，用thenCompose串联异步操作
                        .thenCompose(ImageResource::bakeAsync);
            });
        }


        private static ImageResource loadImage(
                String key,
                IOSupplier<InputStream> supplier
        ) {

            try (InputStream stream = supplier.get()) {

                NativeImage image = NativeImage.read(stream);

                return new ImageResource(key, image);

            } catch (Exception e) {

                System.err.println(
                        "[ImageResource] Missing image: " + key
                );

                NativeImage fallback =
                        getCheckerboardImage();

                return new ImageResource(
                        "__checkerboard__:" + key,
                        fallback
                );
            }
        }
    }

    /* =========================================================
       实例字段
       ========================================================= */

    private final String key;

    private NativeImage image;

    private DynamicTexture texture;

    private ResourceLocation location;

    private final AtomicInteger refCount = new AtomicInteger(1);

    private volatile boolean baked;

    private volatile boolean closed;

    private final long sizeBytes;

    private static volatile NativeImage CHECKERBOARD_IMAGE;

    private static NativeImage getCheckerboardImage() {

        if (CHECKERBOARD_IMAGE == null){
            synchronized (ImageResource.class) {
                if (CHECKERBOARD_IMAGE == null){
                    CHECKERBOARD_IMAGE = getNativeImage();
                }
            }
        }
        NativeImage copy =
                new NativeImage(
                        CHECKERBOARD_IMAGE.format(),
                        CHECKERBOARD_IMAGE.getWidth(),
                        CHECKERBOARD_IMAGE.getHeight(),
                        false
                );

        copy.copyFrom(CHECKERBOARD_IMAGE);
        return copy;
    }

    private static @NotNull NativeImage getNativeImage() {
        final int size = 64;
        final int block = 8;

        NativeImage img =
                new NativeImage(
                        NativeImage.Format.RGBA,
                        size,
                        size,
                        false
                );

        int color1 = 0xFFFF00FF; // 紫色
        int color2 = 0xFF000000; // 黑色
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                boolean checker = ((x / block) + (y / block)) % 2 == 0;
                img.setPixelRGBA(
                        x,
                        y,
                        checker ? color1 : color2
                );
            }
        }
        return img;
    }

    private ImageResource(String key, NativeImage image) {

        this.key = key;

        this.image = image;

        this.sizeBytes =
                (long) image.getWidth()
                        * image.getHeight()
                        * 4;
    }


    /* =========================================================
       Bake (RenderThread)
       ========================================================= */

    private CompletableFuture<ImageResource> bakeAsync() {
        // 第一步：判断当前线程是否是Minecraft的渲染线程
        if (RenderSystem.isOnRenderThread()) {
            // 若是渲染线程：直接同步执行烘焙，返回已完成的Future
            bake();
            return CompletableFuture.completedFuture(this);
        }

        // 若不是渲染线程：创建空的Future，异步提交到渲染线程执行
        CompletableFuture<ImageResource> future = new CompletableFuture<>();

        // RenderSystem.recordRenderCall：将任务提交到渲染线程队列，等待渲染线程执行
        RenderSystem.recordRenderCall(() -> {
            try {
                // 渲染线程中执行实际的烘焙逻辑
                bake();
                // 烘焙成功：完成Future，返回当前ImageResource对象
                future.complete(this);
            } catch (Exception e) {
                // 烘焙失败：Future抛出异常
                future.completeExceptionally(e);
            }
        });

        return future;
    }


    private synchronized void bake() {

        if (baked || closed)
            return;

        texture = new DynamicTexture(image);

        location =
                Minecraft.getInstance()
                        .getTextureManager()
                        .register(
                                "dynamic/" + System.identityHashCode(this),
                                texture
                        );

        baked = true;

        Manager.register(this);
    }


    /* =========================================================
       Public Load API
       ========================================================= */

    public static CompletableFuture<ImageResource> loadAsync(Path path) {

        return Manager.load(
                path.toAbsolutePath().toString(),
                () -> Files.newInputStream(path)
        );
    }


    public static CompletableFuture<ImageResource> loadAsync(ResourceLocation location) {

        return Manager.load(
                location.toString(),
                () -> Minecraft.getInstance()
                        .getResourceManager()
                        .open(location)
        );
    }


    public static ImageResource load(Path path) {

        return loadAsync(path).join();
    }


    public static ImageResource load(ResourceLocation location) {

        return loadAsync(location).join();
    }


    /* =========================================================
       引用计数
       ========================================================= */

    public void retain() {

        check();

        refCount.incrementAndGet();
    }


    @Override
    public void close() {

        if (closed)
            return;

        if (refCount.decrementAndGet() <= 0)
            Manager.cleanup();
    }


    private synchronized void forceRelease() {

        if (closed)
            return;

        closed = true;

        if (texture != null) {

            texture.close();

            texture = null;
        }

        if (image != null) {

            image.close();

            image = null;
        }
    }


    /* =========================================================
       Getters
       ========================================================= */

    public ResourceLocation getTextureLocation() {

        check();

        if (!baked)
            throw new IllegalStateException("Not baked");

        return location;
    }


    public int getWidth() {

        check();

        return image.getWidth();
    }


    public int getHeight() {

        check();

        return image.getHeight();
    }


    public boolean isClosed() {

        return closed;
    }


    private void check() {

        if (closed)
            throw new IllegalStateException("ImageResource closed");
    }


    /* =========================================================
       Debug / Monitoring
       ========================================================= */

    public static long getTotalMemory() {

        return Manager.TOTAL_MEMORY.get();
    }


    public static int getCacheSize() {

        return Manager.CACHE.size();
    }


    public static void clearAll() {

        Manager.CACHE.values().forEach(f -> {

            if (f.isDone()) {

                try {

                    f.get().forceRelease();

                } catch (Exception ignored) {
                }
            }

        });

        Manager.CACHE.clear();

        Manager.LRU.clear();

        Manager.TOTAL_MEMORY.set(0);
    }

}