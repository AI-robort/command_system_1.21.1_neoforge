package org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.DataUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;

public record ClientLoadData(Minecraft minecraft, ResourceManager ClientRM) {
}
