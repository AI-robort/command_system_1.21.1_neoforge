package org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation;

import com.google.gson.*;
import org.blackhuhu.commandsystem.Util.FileProcess.JsonLoader;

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

    public Script(JsonObject script_set,Path base_path){

    }

    public record ImportEntry(Path source, JsonObject data) {}
    private static class importField{
        private final Map<String, List<ImportEntry>> components = new HashMap<>();

        public importField(JsonObject importJson, Path basePath) {

            if (importJson == null) return;

            for (Map.Entry<String, JsonElement> entry : importJson.entrySet()) {

                String fileName = entry.getKey();
                JsonElement value = entry.getValue();

                Path filePath = basePath.resolve(fileName);

                JsonObject fileJson = JsonLoader.readObject(filePath);

                if (value.isJsonPrimitive()) {

                    String name = value.getAsString();

                    addComponent(name, filePath, fileJson);

                } else if (value.isJsonArray()) {

                    JsonArray array = value.getAsJsonArray();

                    for (JsonElement element : array) {

                        String name = element.getAsString();

                        if (!fileJson.has(name)) {
                            throw new RuntimeException(
                                    "Component '" + name + "' not found in " + fileName
                            );
                        }

                        addComponent(
                                name,
                                filePath,
                                fileJson.getAsJsonObject(name)
                        );
                    }
                }
            }
        }

        private void addComponent(String name, Path source, JsonObject data) {

            components
                    .computeIfAbsent(name, k -> new ArrayList<>())
                    .add(new ImportEntry(source, data));
        }

        public List<ImportEntry> get(String name) {
            return components.get(name);
        }

        public ImportEntry get(String name, Path source) {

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
