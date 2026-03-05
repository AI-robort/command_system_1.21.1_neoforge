package org.blackhuhu.commandsystem.API;

import net.minecraft.network.FriendlyByteBuf;

public interface ChangeCodec<T> {
    void encode(FriendlyByteBuf buf, T value);
    T decode(FriendlyByteBuf buf);
}
