package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.HotUpData;

import java.nio.file.*;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;

public class FileWatcherService implements Runnable {

    private final WatchService watchService;

    // ÎÄ¼þ -> »Øµ÷
    private final Map<Path, List<Runnable>> listeners = new ConcurrentHashMap<>();

    // ÒÑ×¢²áÄ¿Â¼
    private final Map<Path, WatchKey> registeredDirs = new ConcurrentHashMap<>();

    // ·À¶¶
    private final Map<Path, Long> lastTrigger = new ConcurrentHashMap<>();

    // ·À¶¶Ê±¼ä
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
     * ×¢²á¼àÌý
     */
    public void register(Path file, Runnable callback) throws IOException {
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
     * È¡Ïû¼àÌý
     */
    public void unregister(Path file, Runnable callback) {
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
     * Í£Ö¹¼àÌý
     */
    public void stop() {
        running = false;
        try {
            watchService.close();
        } catch (IOException ignored) {}
    }

    /**
     * ¼àÌýÑ­»·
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
                Path changed = dir.resolve(changedRelative).toAbsolutePath().normalize();
                List<Runnable> callbacks = listeners.get(changed);
                if (callbacks == null) continue;
                long now = System.currentTimeMillis();
                long last = lastTrigger.getOrDefault(changed, 0L);
                if (now - last < debounceMillis) continue;
                lastTrigger.put(changed, now);
                for (Runnable r : callbacks) {
                    try {
                        r.run();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            key.reset();
        }
    }
}