package org.blackhuhu.commandsystem;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacksManager;
import org.blackhuhu.commandsystem.RegistrationManual.ModPackRegister;
import org.blackhuhu.commandsystem.RegistrationManual.RegistrationRules;
import org.blackhuhu.commandsystem.Util.AutoRegistry;
import org.blackhuhu.commandsystem.RegistrationManual.JsonParsingRegister;
import org.blackhuhu.commandsystem.Dashboard.KeyBind.KeyAction;
import org.blackhuhu.commandsystem.Util.DataUtil.LoadDataStorer;
import org.blackhuhu.commandsystem.Util.DataUtil.ModControlPackRegister;

import java.nio.file.Path;

import static org.blackhuhu.commandsystem.Dashboard.KeyBind.Keybind.*;

/*

 */
@Mod(CommandSystem.MODID)
public class CommandSystem {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "commandsystem";
    public static final Path ConfigPath = FMLPaths.CONFIGDIR.get().resolve("command_system");

    public CommandSystem(IEventBus modEventBus, ModContainer modContainer) {
        //·þÎñ¶Ë×¢²á
        JsonParsingRegister.register();
        RegistrationRules.Register();
        ModPackRegister.Register();
        AutoRegistry.init();
        // ×¢²á clientOnlyÀà
        modEventBus.addListener(this::clientRegister);
    }

    private void clientRegister(final FMLClientSetupEvent event) {
        LoadDataStorer.Client.init(Minecraft.getInstance());
        JsonParsingRegister.clientRegister.register();
    }

    @EventBusSubscriber(modid = MODID)
    public static class ServerEvent{
        @SubscribeEvent
        private static void onServerStarting(ServerStartingEvent event) {
            LoadDataStorer.init(event.getServer());
            ControlPacksManager.init();
        }

        @SubscribeEvent
        private static void onServerStopped(ServerStoppedEvent event) {
            LoadDataStorer.close();
        }
        @SubscribeEvent
        private static void onServerTick(ServerTickEvent.Post event) {


        }
    }

    @EventBusSubscriber(modid = MODID,value = Dist.CLIENT)
    public static class ClientEvent{
        @SubscribeEvent
        private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(CommandView.get());
            event.register(CommandPack.get());
        }

        @SubscribeEvent
        private static void onClientTick(ClientTickEvent.Post event) {
            KeyAction.tick();
        }

        @SubscribeEvent
        private static void ClientStart(final ClientPlayerNetworkEvent.LoggingIn event){
            ControlPacksManager.Client.init();
        }
    }
}
