package org.blackhuhu.commandsystem.Util.FileProcess;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class JsonLoad {

    private static final Gson GSON = new Gson();

    private static final Type MAP_TYPE =
            new TypeToken<Map<String, Object>>(){}.getType();

    public record RenderInformationType(
            JsonObject Layout,
            JsonObject Style,
            JsonObject Canvas

    ){}

    public static RenderInformationType renderInformationType(JsonObject object){
        return GSON.fromJson(object, RenderInformationType.class);
    }

    public static RenderInformationType renderInformationType(Path path){
        return read(path,RenderInformationType.class);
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

}
