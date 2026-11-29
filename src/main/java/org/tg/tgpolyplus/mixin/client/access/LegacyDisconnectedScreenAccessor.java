package org.tg.tgpolyplus.mixin.client.access;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.multiplayer.DisconnectedScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DisconnectedScreen.class)
public interface LegacyDisconnectedScreenAccessor {
    @Accessor("parent")
    Screen tgpolyplusParent();

    @Accessor("title")
    String tgpolyplusTitle();

    @Accessor("reason")
    Text tgpolyplusReason();
}
*///?}
