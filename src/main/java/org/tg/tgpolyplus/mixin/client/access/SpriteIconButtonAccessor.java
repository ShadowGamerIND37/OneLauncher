package org.tg.tgpolyplus.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.SpriteIconButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >= 1.21.9 {
import net.minecraft.client.gui.components.WidgetSprites;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

@Mixin(SpriteIconButton.class)
public interface SpriteIconButtonAccessor {
    //? if >= 1.21.9 {
    @Accessor("sprite")
    WidgetSprites tgpolyplus$sprite();
    //?} else {
    /*@Accessor("sprite")
    ResourceLocation tgpolyplus$sprite();
    *///?}

    @Accessor("spriteWidth")
    int tgpolyplus$spriteWidth();

    @Accessor("spriteHeight")
    int tgpolyplus$spriteHeight();
}
//?}
