package org.blackhuhu.commandsystem.API.GuiFunction;

import com.google.gson.JsonElement;
import org.blackhuhu.commandsystem.Dashboard.GUIRenderPackage.RenderInformation.RenderInformation;

import java.nio.file.Path;
import java.util.Map;

public interface TreeBuilder<T extends NodeFile & Node> {

    //´´½¨
    T createRoot(Node parent, Path root, String fileName);

    Node createNode(String type, Node parent, RenderInformation.LoadInformation info);

    void onScript(String type, Map<String, JsonElement> props, T node);

    void onStyle(String type, Map<String, JsonElement> props, T node);

    void onAssociation(Node node, T fileNode);
}