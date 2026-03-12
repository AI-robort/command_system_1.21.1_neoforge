package org.blackhuhu.commandsystem.Util.HotUpData;

import java.nio.file.*;

public class FileWatcher implements Runnable {

    private final Path file;
    private final Runnable onChange;

    public FileWatcher(Path file, Runnable onChange) {
        this.file = file;
        this.onChange = onChange;
    }

    @Override
    public void run() {

        try {

            WatchService watchService =
                    FileSystems.getDefault().newWatchService();

            Path dir = file.getParent();

            dir.register(
                    watchService,
                    StandardWatchEventKinds.ENTRY_MODIFY
            );

            while (true) {

                WatchKey key = watchService.take();

                for (WatchEvent<?> event : key.pollEvents()) {

                    Path changed = (Path) event.context();

                    if (changed.equals(file.getFileName())) {
                        onChange.run();
                    }
                }

                key.reset();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}