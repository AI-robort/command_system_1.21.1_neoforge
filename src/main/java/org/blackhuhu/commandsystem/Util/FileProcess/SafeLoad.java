package org.blackhuhu.commandsystem.Util.FileProcess;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;


public class SafeLoad {



    public static class clientLoad{

        public static CompletableFuture<ImageResource> ImageSafe(String pathStr, String locationStr) {

            if (pathStr != null && !pathStr.isEmpty()) {

                Path path = Path.of(pathStr);

                if (Files.exists(path) && Files.isRegularFile(path)) {
                    return ImageResource.loadAsync(path);
                }
            }

            if (locationStr != null && !locationStr.isEmpty()) {
                return ImageResource.loadAsync(ResourceLocation.parse(locationStr));
            }

            return null;
        }

        public static List<RenderInformation.Decoration> decorationSafe(JsonArray decorationsArray){
            List<RenderInformation.Decoration> decorations =new ArrayList<>();
            for (JsonElement element : decorationsArray) {
                if (element.isJsonObject()) decorations.add(new RenderInformation.Decoration(element.getAsJsonObject()));
            }
            return decorations;
        }

        public static Map<String,String> actionSafe(JsonObject actionMap){
            Map<String,String> Action = new HashMap<>();

            for (Map.Entry<String, JsonElement> entry : actionMap.entrySet()) {
                Action.put(entry.getKey(),entry.getValue().getAsString());
            }
            return Action;
        }

    }



}
