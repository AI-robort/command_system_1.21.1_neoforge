package org.blackhuhu.commandsystem.RegistrationManual;

import org.blackhuhu.commandsystem.API.AutoRegister.RegisterComponent;
import org.blackhuhu.commandsystem.Util.AutoRegistry;
import org.blackhuhu.commandsystem.RegistrationAuto.ComponentAutoRegistry;

public class RegistrationRules {
    public static void Register(){
        AutoRegistry.registerHandler(RegisterComponent.class, ComponentAutoRegistry::register);



    }
}
