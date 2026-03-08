package org.blackhuhu.commandsystem.RegistrationManual;

import net.minecraft.resources.ResourceLocation;
import org.blackhuhu.commandsystem.CommandSystem;
import org.blackhuhu.commandsystem.DataStoreSystem.ControlPacksManager;
import org.blackhuhu.commandsystem.Util.DataUtil.ModControlPackRegister;


public class ModPackRegister {
    public static void Register(){
//        ModControlPackList.add(new ModControlPackRegister("villager",ResourceLocation.tryBuild(CommandSystem.MODID,"control_packs/villager")));
//        ModControlPackList.add(new ModControlPackRegister("monster",ResourceLocation.tryBuild(CommandSystem.MODID,"control_packs/monster")));
        ControlPacksManager.ModControlPackList.add(new ModControlPackRegister("empty_pack",ResourceLocation.tryBuild(CommandSystem.MODID,"empty_pack")));



    }
}
