package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation;

import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.blackhuhu.commandsystem.Util.FileProcess.FileLoader;

import java.nio.file.Path;
import java.util.*;

/*
脚本方法注册,识别字段：
import:用于加载外部json文件

 */
public class Script {

    private importField import_field;
    private functionField function_field;
    private eventField event_field;

    public Script(ResourceManager manager,JsonObject script_set,Path base_path){

    }

    public record ImportEntry(String source, JsonObject data) {}
    private static class importField{
        private final Map<String, List<ImportEntry>> components = new HashMap<>();
        public importField(ResourceManager manager, Path basePath, JsonObject importJson) {
            if (importJson == null) return;
            for (Map.Entry<String, JsonElement> entry : importJson.entrySet()) {
                String path = entry.getKey();
                JsonElement value = entry.getValue();
                JsonObject fileJson = loadFile(manager, basePath, path);
                if (value.isJsonPrimitive()) {
                    String name = value.getAsString();
                    addComponent(name, path, fileJson);
                } else if (value.isJsonArray()) {
                    JsonArray array = value.getAsJsonArray();
                    for (JsonElement element : array) {
                        String name = element.getAsString();
                        if (!fileJson.has(name)) {
                            throw new RuntimeException(
                                    "Component '" + name + "' not found in " + path
                            );
                        }
                        addComponent(name, path, fileJson.getAsJsonObject(name));
                    }
                }
            }
        }
        private JsonObject loadFile(ResourceManager manager, Path basePath, String path) {
            try {
                if (path.contains(":")) {
                    ResourceLocation rl = ResourceLocation.parse(path);
                    return FileLoader.read(manager,rl,JsonObject.class);
                } else {
                    // 外部文件
                    Path filePath = basePath.resolve(path);
                    return FileLoader.read(filePath,JsonObject.class);
                }

            } catch (Exception e) {
                throw new RuntimeException("Failed to load import file: " + path, e);
            }
        }

        private void addComponent(String name, String source, JsonObject data) {

            components
                    .computeIfAbsent(name, k -> new ArrayList<>())
                    .add(new ImportEntry(source, data));
        }

        public List<ImportEntry> get(String name) {
            return components.get(name);
        }

        public ImportEntry get(String name, String source) {

            List<ImportEntry> list = components.get(name);

            if (list == null) return null;

            for (ImportEntry entry : list) {
                if (entry.source().equals(source)) {
                    return entry;
                }
            }

            return null;
        }

        public Map<String, List<ImportEntry>> getAll() {
            return components;
        }


    }
    
    private static class functionField{

    }
    private static class eventField{

    }


}
