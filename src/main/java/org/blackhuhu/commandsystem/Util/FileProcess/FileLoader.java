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

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.Optional;

public class FileLoader {

    private static final Gson GSON = new Gson();

    private static final Type MAP_TYPE =
            new TypeToken<Map<String, Object>>(){}.getType();
    private static final Path ConfigPath = FMLPaths.CONFIGDIR.get().resolve("command_system");

    public static RenderInformation.RenderInformationType renderInformationType(JsonObject object){
        return GSON.fromJson(object, RenderInformation.RenderInformationType.class);
    }

    public static RenderInformation.RenderInformationType renderInformationType(Path path){
        return read(path, RenderInformation.RenderInformationType.class);
    }

    public static RenderInformation.RenderInformationType renderInformationType(ResourceManager manager, ResourceLocation location){
        return read(manager,location,RenderInformation.RenderInformationType.class);
    }

    /**
     * 读取为 Map
     */
    public static Map<String, Object> readMap(Path path) {

        return read(path, MAP_TYPE);

    }

    /**
     * 读取为 JsonObject（推荐）
     */
    public static JsonObject readObject(Path path) {

        return read(path, JsonObject.class);

    }

    /**
     * 通用读取方法（核心）
     */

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
                                     ResourceManager manager){
        try {
            //  尝试复制模组资源
            if (copyResourceToPath(path, manager, loc)) return read(path, type);
            //  创建空文件
            createEmpty(path, emptyInstance);
            return emptyInstance;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load json: " + path, e);
        }

    }

    public static <T> T read(Path path, Type type) {
        try (Reader reader = Files.newBufferedReader(path)) {
            return GSON.fromJson(reader, type);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    public static boolean copyResourceToPath(Path path,
                                             ResourceManager manager,
                                             ResourceLocation loc) throws IOException {

        Optional<Resource> resourceOpt = manager.getResource(loc);

        if (resourceOpt.isEmpty()) {
            return false;
        }

        Files.createDirectories(path.getParent());

        try (InputStream is = resourceOpt.get().open()) {
            Files.copy(is, path, StandardCopyOption.REPLACE_EXISTING);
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

    public static Path getBasePath(FilePath path , String Name){
        boolean NameIsUseless = (Name == null || Name.isEmpty());
        if (path == null && NameIsUseless) return createDir(ConfigPath);
        else if(path != null && NameIsUseless) return createDir(ConfigPath.resolve(path.get()));
        else if (path == null) return createDir(ConfigPath.resolve(Name));
        else return createDir(ConfigPath.resolve(path.get()).resolve(Name));
    }

    public static Path getBaseFile(FilePath path, String Name, boolean overwrite) {
        boolean nameIsUseless = (Name == null || Name.isEmpty());
        if (path == null && nameIsUseless) throw new IllegalArgumentException("File name cannot be null or empty");
        else if (path != null && nameIsUseless) return createFile(ConfigPath.resolve(path.get()), overwrite);
        else if (path == null) return createFile(ConfigPath.resolve(Name), overwrite);
        else return createFile(ConfigPath.resolve(path.get()).resolve(Name), overwrite);
    }

}
