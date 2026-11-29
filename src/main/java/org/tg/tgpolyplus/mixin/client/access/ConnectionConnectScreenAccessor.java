package org.tg.tgpolyplus.mixin.client.access;

//? if > 1.8.9 {
import io.netty.channel.ChannelFuture;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ConnectScreen.class)
public interface ConnectionConnectScreenAccessor {
    @Accessor("parent")
    Screen tgpolyplusParent();

    @Accessor("status")
    Component tgpolyplusStatus();

    @Accessor("connection")
    Connection tgpolyplusConnection();

    @Accessor("channelFuture")
    ChannelFuture tgpolyplusChannelFuture();

    @Accessor("channelFuture")
    void tgpolyplusSetChannelFuture(ChannelFuture future);

    @Accessor("aborted")
    void tgpolyplusSetAborted(boolean aborted);
}
//?}
