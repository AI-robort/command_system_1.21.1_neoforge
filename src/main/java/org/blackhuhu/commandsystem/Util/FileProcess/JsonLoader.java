package org.blackhuhu.commandsystem.Util.FileProcess;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

public class JsonLoader {

    private static final Gson GSON = new Gson();

    private static final Type MAP_TYPE =
            new TypeToken<Map<String, Object>>(){}.getType();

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
    public static <T> T read(Path path, Type type) {

        try (Reader reader = Files.newBufferedReader(path)) {

            return GSON.fromJson(reader, type);

        } catch (Exception e) {

            throw new RuntimeException(e);

        }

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
}
