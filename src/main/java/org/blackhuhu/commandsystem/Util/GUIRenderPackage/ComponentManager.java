package org.blackhuhu.commandsystem.Util.GUIRenderPackage;

public class ComponentManager {
    public record renderInformation(
            double leftProportion,
            double topProportion,
            double rightProportion,
            double BottomProportion,
            int color
    ){}
}
