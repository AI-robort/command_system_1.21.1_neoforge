package org.blackhuhu.commandsystem.Util.DataUtil;

import net.minecraft.resources.ResourceLocation;

import java.util.Objects;

public record ModControlPackRegister(
        String packName,
        ResourceLocation location
) {
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ModControlPackRegister other = (ModControlPackRegister) obj;
        return Objects.equals(this.packName, other.packName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(packName);
    }
}
