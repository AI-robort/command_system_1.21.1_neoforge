package org.blackhuhu.commandsystem.Util.FileProcess;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.fml.loading.FMLPaths;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.FilePath;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.JsonLoadUnit;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileLoader {

    private static final Gson GSON = new Gson();

    private static final Type MAP_TYPE =
            new TypeToken<Map<String, Object>>(){}.getType();
    private static final Type LOAD_TYPE =
            new TypeToken<List<JsonLoadUnit>>(){}.getType();

    private static final Path ConfigPath = FMLPaths.CONFIGDIR.get().resolve("command_system");

    public static RenderInformation.LoadInformation renderInformationType(JsonObject object){
        return GSON.fromJson(object, RenderInformation.LoadInformation.class);
    }

    public static RenderInformation.LoadInformation renderInformationType(Path path){
        return read(path, RenderInformation.LoadInformation.class);
    }

    public static RenderInformation.LoadInformation renderInformationType(ResourceManager manager, ResourceLocation location){
        return read(manager,location, RenderInformation.LoadInformation.class);
    }


    /**
     * 读取为 JsonObject（推荐）
     */
    public static JsonObject readObject(Path path) {
        return read(path, JsonObject.class);
    }

    public static List<JsonLoadUnit> readList(Path path){
        return read(path,LOAD_TYPE);
    }

    /**
     * 通用读取方法（核心）
     */

    public static List<Path> DirectoryScanner(Path dir) {
        return scan(dir, Files::isDirectory);
    }
    private static List<Path> scan(Path dir, Predicate<Path> filter) {
        List<Path> result = new ArrayList<>();
        if (dir == null) return result;
        try {
            createDir(dir);
            try (Stream<Path> s = Files.list(dir)) {
                result = s.filter(filter).collect(Collectors.toList());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return result;
    }


    public static <T> T readOrCreate(Path path,
                                     Class<T> type,
                                     T emptyInstance) {
        try {
            //  已存在文件
            if (Files.exists(path)) return read(path, type);
            //  创建空文件
            createEmpty(path, emptyInstance);
            return emptyInstance;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load json: " + path, e);
        }
    }

    public static <T> T readOrCreate(Path path,
                                     Class<T> type,
                                     T emptyInstance,
                                     ResourceLocation loc,
                                     ResourceManager manager,
                                     boolean forceOverWrite){
        try {
            //  尝试复制模组资源
            if (copyResourceToPath(path, manager, loc,forceOverWrite)) return read(path, type);
            //  创建空文件
            createEmpty(path, emptyInstance);
            return emptyInstance;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load json: " + path, e);
        }

    }

    private record CacheEntry(Object data, long lastModified) {}
    private static final Map<Path, CacheEntry> CACHE = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public static <T> T read(Path path, Type type) {
        if (path == null) return null;
        try {
            Path key = path.toAbsolutePath().normalize();
            long fileLastModified = Files.getLastModifiedTime(key).toMillis();
            // 1. 查缓存
            CacheEntry entry = CACHE.get(key);
            if (entry != null && fileLastModified <= entry.lastModified) return (T) entry.data;
            // 2. 重新读取
            try (Reader reader = Files.newBufferedReader(key)) {
                T data = GSON.fromJson(reader, type);
                // 3. 写入缓存
                CACHE.put(key, new CacheEntry(data, fileLastModified));
                return data;
            }
        } catch (Exception e) {
            // 出错时清掉缓存（防止脏数据）
            CACHE.remove(path.toAbsolutePath().normalize());
            return null;
        }
    }

    public static void invalidate(Path path) {
        CACHE.remove(path.toAbsolutePath().normalize());
    }

    public static boolean copyResourceToPath(Path path,
                                             ResourceManager manager,
                                             ResourceLocation loc,
                                             boolean forceOverwrite) throws IOException {

        Optional<Resource> resourceOpt = manager.getResource(loc);
        if (resourceOpt.isEmpty()) return false;
        Files.createDirectories(path.getParent());
        // 如果文件存在且不允许覆盖
        if (Files.exists(path) && !forceOverwrite) return false;
        try (InputStream is = resourceOpt.get().open()) {
            CopyOption[] options = forceOverwrite
                    ? new CopyOption[]{StandardCopyOption.REPLACE_EXISTING}
                    : new CopyOption[]{};
            Files.copy(is, path, options);
        }
        return true;
    }

    public static <T> void createEmpty(Path path, T emptyInstance) throws IOException {

        Files.createDirectories(path.getParent());

        String json = GSON.toJson(emptyInstance);

        Files.writeString(
                path,
                json,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    public static Path createDir(Path dir) {
        try {
            Files.createDirectories(dir);
            return dir;
        } catch (IOException e) {
            throw new RuntimeException("Directory create failed: " + dir, e);
        }
    }

    public static Path createFile(Path file, boolean overwrite) {
        try {
            Path parent = file.getParent();
            if (parent != null) Files.createDirectories(parent);
            if (overwrite) {
                Files.deleteIfExists(file);Files.createFile(file);
            } else {
                if (Files.notExists(file)) Files.createFile(file);
            }
            return file;
        } catch (IOException e) {
            throw new RuntimeException("File create failed: " + file, e);
        }
    }

    public static Path subtract(Path parent, Path child) {
        if (!child.startsWith(parent)) {
            throw new IllegalArgumentException("child is not inside parent");
        }
        return createDir(parent.relativize(child));
    }

    public static Path Increase(Path parent, String child){
        return createDir(parent.resolve(child));
    }

    public static <T> T read(ResourceManager manager, ResourceLocation location, Type type) {

        try {
            Optional<Resource> optional = manager.getResource(location);
            if (optional.isEmpty()) return null;
            try (Reader reader = new InputStreamReader(optional.get().open())) {
                return GSON.fromJson(reader, type);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Path getPath(FilePath path , String Name){
        boolean NameIsUseless = (Name == null || Name.isEmpty());
        if (path == null && NameIsUseless) return ConfigPath;
        else if(path != null && NameIsUseless) return ConfigPath.resolve(path.get());
        else if (path == null) return ConfigPath.resolve(Name);
        else return ConfigPath.resolve(path.get()).resolve(Name);
    }

    public static Path getOrCreateBasePath(FilePath path , String Name){
        boolean NameIsUseless = (Name == null || Name.isEmpty());
        if (path == null && NameIsUseless) return createDir(ConfigPath);
        else if(path != null && NameIsUseless) return createDir(ConfigPath.resolve(path.get()));
        else if (path == null) return createDir(ConfigPath.resolve(Name));
        else return createDir(ConfigPath.resolve(path.get()).resolve(Name));
    }

    public static Path getOrCreateBaseFile(FilePath path, String Name, boolean overwrite) {
        boolean nameIsUseless = (Name == null || Name.isEmpty());
        if (path == null && nameIsUseless) throw new IllegalArgumentException("File name cannot be null or empty");
        else if (path != null && nameIsUseless) return createFile(ConfigPath.resolve(path.get()), overwrite);
        else if (path == null) return createFile(ConfigPath.resolve(Name), overwrite);
        else return createFile(ConfigPath.resolve(path.get()).resolve(Name), overwrite);
    }

}
