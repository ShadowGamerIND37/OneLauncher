package org.tg.tgpolyplus.client.cosmetics.access;

//? if > 1.8.9 {
import net.minecraft.client.model.geom.ModelPart;

public interface PlayerModelRootAccess {
    ModelPart tgpolyplus$root();
}
//?} else {
/*import net.minecraft.client.render.model.ModelPart;

public interface PlayerModelRootAccess {
    ModelPart tgpolyplus$root();

    void tgpolyplus$resetPart(ModelPart part);

    void tgpolyplus$markPosed();
}
*///?}
