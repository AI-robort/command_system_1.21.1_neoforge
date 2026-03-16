package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData;

import java.nio.file.*;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

public class FileWatcherService implements Runnable {

    private final WatchService watchService;

    // 文件 -> 回调
    private final Map<Path, List<Consumer<Long>>> listeners = new ConcurrentHashMap<>();

    // 已注册目录
    private final Map<Path, WatchKey> registeredDirs = new ConcurrentHashMap<>();

    // 防抖
    private final Map<Path, Long> lastTrigger = new ConcurrentHashMap<>();

    // 防抖时间
    private final long debounceMillis = 100;

    private volatile boolean running = true;

    public static FileWatcherService startWatch() throws IOException {
        FileWatcherService watcher = new FileWatcherService();

        Thread thread = new Thread(watcher);
        thread.setDaemon(true);
        thread.start();
        return watcher;
    }

    public FileWatcherService() throws IOException {
        this.watchService = FileSystems.getDefault().newWatchService();
    }

    /**
     * 注册监听
     */
    public void register(Path file, Consumer<Long> callback) throws IOException {
        file = file.toAbsolutePath().normalize();
        Path dir = file.getParent();

        if (!registeredDirs.containsKey(dir)) {
            WatchKey key = dir.register(
                    watchService,
                    StandardWatchEventKinds.ENTRY_MODIFY,
                    StandardWatchEventKinds.ENTRY_CREATE,
                    StandardWatchEventKinds.ENTRY_DELETE
            );
            registeredDirs.put(dir, key);
        }

        listeners
                .computeIfAbsent(file, k -> new CopyOnWriteArrayList<>())
                .add(callback);
    }

    /**
     * 取消监听
     */
    public void unregister(Path file, Consumer<Long> callback) {
        file = file.toAbsolutePath().normalize();

        if (callback == null) {
            listeners.remove(file);
            return;
        }

        listeners.computeIfPresent(file, (k, list) -> {
            list.remove(callback);
            return list.isEmpty() ? null : list;
        });
    }

    /**
     * 停止监听
     */
    public void stop() {
        running = false;
        try {
            watchService.close();
        } catch (IOException ignored) {}
    }

    /**
     * 获取文件修改时间
     */
    private long getLastModified(Path file) {
        try {
            return Files.getLastModifiedTime(file).toMillis();
        } catch (IOException e) {
            return -1;
        }
    }

    /**
     * 等待文件稳定（避免读取到空文件或未写完的文件）
     */
    private long waitFileStable(Path file) {
        long last = getLastModified(file);

        for (int i = 0; i < 5; i++) {
            try {
                Thread.sleep(20);
            } catch (InterruptedException ignored) {}

            long now = getLastModified(file);
            if (now == last) {
                return now;
            }
            last = now;
        }

        return last;
    }

    /**
     * 监听循环
     */
    @Override
    public void run() {

        while (running) {

            WatchKey key;
            try {
                key = watchService.take();
            } catch (Exception e) {
                break;
            }

            Path dir = (Path) key.watchable();

            for (WatchEvent<?> event : key.pollEvents()) {

                WatchEvent.Kind<?> kind = event.kind();
                if (kind == StandardWatchEventKinds.OVERFLOW) continue;

                Path changedRelative = (Path) event.context();
                Path changed = dir.resolve(changedRelative)
                        .toAbsolutePath()
                        .normalize();

                List<Consumer<Long>> callbacks = listeners.get(changed);
                if (callbacks == null) continue;

                long now = System.currentTimeMillis();
                long last = lastTrigger.getOrDefault(changed, 0L);

                if (now - last < debounceMillis) continue;
                lastTrigger.put(changed, now);

                long modifiedTime = waitFileStable(changed);

                for (Consumer<Long> r : callbacks) {
                    try {
                        r.accept(modifiedTime);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            key.reset();
        }
    }
}