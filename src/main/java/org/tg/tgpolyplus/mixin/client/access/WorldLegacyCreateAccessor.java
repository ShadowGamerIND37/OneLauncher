package org.tg.tgpolyplus.mixin.client.access;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.world.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CreateWorldScreen.class)
public interface WorldLegacyCreateAccessor {
    @Accessor("parent")
    Screen tgpolyplusParent();

    @Accessor("worldName")
    String tgpolyplusWorldName();

    @Accessor("seed")
    String tgpolyplusSeed();

    @Accessor("gameModeName")
    String tgpolyplusGameModeName();

    @Accessor("structures")
    boolean tgpolyplusStructures();

    @Accessor("allowCommands")
    boolean tgpolyplusAllowCommands();

    @Accessor("generatorType")
    int tgpolyplusGeneratorType();

    @Accessor("worldName")
    void tgpolyplusSetWorldName(String value);

    @Accessor("seed")
    void tgpolyplusSetSeed(String value);

    @Accessor("gameModeName")
    void tgpolyplusSetGameModeName(String value);

    @Accessor("structures")
    void tgpolyplusSetStructures(boolean value);

    @Accessor("allowCommands")
    void tgpolyplusSetAllowCommands(boolean value);

    @Accessor("cheatsEnabled")
    void tgpolyplusSetCheatsEnabled(boolean value);

    @Accessor("bonusChest")
    void tgpolyplusSetBonusChest(boolean value);

    @Accessor("hardcore")
    void tgpolyplusSetHardcore(boolean value);

    @Accessor("generatorType")
    void tgpolyplusSetGeneratorType(int value);
}
*///?}
