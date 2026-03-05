package org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.DataUtil;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;

public record ServerLoadData(MinecraftServer server, ResourceManager serverRM){}
