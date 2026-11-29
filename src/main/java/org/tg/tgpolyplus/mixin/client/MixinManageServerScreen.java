package org.tg.tgpolyplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import org.tg.tgpolyplus.client.featured.FeaturedServerModelsKt;
import org.tg.tgpolyplus.client.featured.ServerFolders;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Objects;

//? if >= 1.21.10 {
import net.minecraft.client.gui.screens.ManageServerScreen;
//?} else {
/*import net.minecraft.client.gui.screens.EditServerScreen;
*///?}

//? if >= 1.21.10 {
@Mixin(ManageServerScreen.class)
//?} else {
/*@Mixin(EditServerScreen.class)
*///?}
public abstract class MixinManageServerScreen extends Screen {
    @Unique private static final int ROW_HEIGHT = 24;
    @Unique private static final int BOX_WIDTH = 176;
    @Unique private static final int PICK_SIZE = 20;
    @Unique private static final int MAX_FOLDER_LENGTH = 32;

    @Shadow @Final private ServerData serverData;
    @Shadow private EditBox ipEdit;
    @Shadow private EditBox nameEdit;
    @Unique private String tgpolyplus$folder;

    protected MixinManageServerScreen(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void tgpolyplus$addFolderBox(CallbackInfo ci) {
        int top = this.height / 4 + 72;
        for (var child : children()) {
            if (child instanceof AbstractWidget widget && widget != nameEdit && widget != ipEdit && widget.getY() >= top) {
                widget.setY(widget.getY() + ROW_HEIGHT);
            }
        }

        if (tgpolyplus$folder == null) tgpolyplus$folder = Objects.requireNonNullElse(ServerFolders.folderOf(serverData.ip), "");
        var box = new EditBox(this.font, this.width / 2 - 100, top, BOX_WIDTH, 20, Component.translatable("tgpolyplus.serverFolder"));
        box.setMaxLength(MAX_FOLDER_LENGTH);
        box.setValue(tgpolyplus$folder);
        box.setHint(Component.translatable("tgpolyplus.serverFolder.hint"));
        box.setTooltip(Tooltip.create(Component.translatable("tgpolyplus.serverFolder")));
        box.setResponder(value -> tgpolyplus$folder = value);
        addRenderableWidget(box);

        var pick = Button.builder(Component.literal("\u25BC"), button -> box.setValue(tgpolyplus$nextFolder(box.getValue())))
            .bounds(this.width / 2 + 100 - PICK_SIZE, top, PICK_SIZE, PICK_SIZE)
            .build();
        pick.setTooltip(Tooltip.create(Component.translatable("tgpolyplus.serverFolder.pick")));
        pick.active = !ServerFolders.names().isEmpty();
        addRenderableWidget(pick);
    }

    @Unique
    private static String tgpolyplus$nextFolder(String current) {
        var names = ServerFolders.names();
        var trimmed = current.trim();
        int index = -1;
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).equalsIgnoreCase(trimmed)) {
                index = i;
                break;
            }
        }
        return index + 1 < names.size() ? names.get(index + 1) : "";
    }

    @Inject(method = "onAdd", at = @At("HEAD"))
    private void tgpolyplus$saveFolder(CallbackInfo ci) {
        if (tgpolyplus$folder == null) return;
        var previous = serverData.ip;
        var address = ipEdit.getValue();
        if (previous != null && !previous.isBlank()
            && !FeaturedServerModelsKt.normalizeServerAddress(previous).equals(FeaturedServerModelsKt.normalizeServerAddress(address))) {
            ServerFolders.forget(previous);
        }
        ServerFolders.setFolder(address, tgpolyplus$folder);
    }
}
//?} else {
/*import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.multiplayer.AddServerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import org.tg.tgpolyplus.client.featured.FeaturedServerModelsKt;
import org.tg.tgpolyplus.client.featured.FeaturedServerVanillaRenderer;
import org.tg.tgpolyplus.client.featured.ServerFolders;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.lwjgl.input.Keyboard;
import java.util.Objects;

@Mixin(AddServerScreen.class)
public abstract class MixinManageServerScreen extends Screen {
    @Unique private static final int ROW_HEIGHT = 24;
    @Unique private static final int BOX_WIDTH = 176;
    @Unique private static final int PICK_SIZE = 20;
    @Unique private static final int MAX_FOLDER_LENGTH = 32;
    @Unique private static final int PICK_BUTTON_ID = 0x50505302;
    @Unique private static final int HINT_COLOR = 0x707070;

    @Shadow @Final private ServerListEntry server;
    @Shadow private TextFieldWidget addressField;
    @Shadow private TextFieldWidget serverNameField;

    @Unique private TextFieldWidget tgpolyplus$folderField;
    @Unique private ButtonWidget tgpolyplus$pickButton;
    @Unique private String tgpolyplus$folder;

    @Inject(method = "init", at = @At("RETURN"))
    private void tgpolyplus$addFolderBox(CallbackInfo ci) {
        int top = this.height / 4 + 72;
        for (var button : buttons) {
            if (button.y >= top) button.y += ROW_HEIGHT;
        }

        if (tgpolyplus$folderField != null) tgpolyplus$folder = tgpolyplus$folderField.getText();
        if (tgpolyplus$folder == null) tgpolyplus$folder = Objects.requireNonNullElse(ServerFolders.folderOf(server.ip), "");
        tgpolyplus$folderField = new TextFieldWidget(2, textRenderer, this.width / 2 - 100, top, BOX_WIDTH, 20);
        tgpolyplus$folderField.setMaxLength(MAX_FOLDER_LENGTH);
        tgpolyplus$folderField.setText(tgpolyplus$folder);

        tgpolyplus$pickButton = new ButtonWidget(PICK_BUTTON_ID, this.width / 2 + 100 - PICK_SIZE, top, PICK_SIZE, PICK_SIZE, "");
        tgpolyplus$pickButton.active = !ServerFolders.names().isEmpty();
        buttons.add(tgpolyplus$pickButton);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void tgpolyplus$tickFolderBox(CallbackInfo ci) {
        if (tgpolyplus$folderField != null) tgpolyplus$folderField.tick();
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$typeFolder(char chr, int key, CallbackInfo ci) {
        if (tgpolyplus$folderField == null) return;
        if (key == Keyboard.KEY_TAB) {
            boolean name = serverNameField.isFocused();
            boolean address = addressField.isFocused();
            boolean folder = tgpolyplus$folderField.isFocused();
            serverNameField.setFocused(folder || (!name && !address));
            addressField.setFocused(name);
            tgpolyplus$folderField.setFocused(address);
            ci.cancel();
            return;
        }
        tgpolyplus$folderField.keyPressed(chr, key);
    }

    @Inject(method = "mouseClicked", at = @At("RETURN"))
    private void tgpolyplus$clickFolderBox(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (tgpolyplus$folderField != null) tgpolyplus$folderField.mouseClicked(mouseX, mouseY, button);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void tgpolyplus$renderFolderBox(int mouseX, int mouseY, float tickDelta, CallbackInfo ci) {
        if (tgpolyplus$folderField == null) return;
        tgpolyplus$folderField.render();
        if (tgpolyplus$folderField.getText().isEmpty() && !tgpolyplus$folderField.isFocused()) {
            textRenderer.drawWithShadow(
                I18n.translate("tgpolyplus.serverFolder.hint"),
                tgpolyplus$folderField.x + 4,
                tgpolyplus$folderField.y + 6,
                HINT_COLOR
            );
        }
        var pick = tgpolyplus$pickButton;
        if (pick == null) return;
        FeaturedServerVanillaRenderer.triangleDown(pick.x + 7, pick.y + 8, pick.active ? 0xFFFFFFFF : 0xFFA0A0A0);
        if (pick.isHovered()) renderTooltip(I18n.translate("tgpolyplus.serverFolder.pick"), mouseX, mouseY);
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$handleFolderButtons(ButtonWidget button, CallbackInfo ci) {
        if (button == null || !button.active || tgpolyplus$folderField == null) return;
        if (button == tgpolyplus$pickButton) {
            tgpolyplus$folderField.setText(tgpolyplus$nextFolder(tgpolyplus$folderField.getText()));
            ci.cancel();
            return;
        }
        if (button.id != 0) return;
        var previous = server.ip;
        var address = addressField.getText();
        if (previous != null && !previous.isBlank()
            && !FeaturedServerModelsKt.normalizeServerAddress(previous).equals(FeaturedServerModelsKt.normalizeServerAddress(address))) {
            ServerFolders.forget(previous);
        }
        ServerFolders.setFolder(address, tgpolyplus$folderField.getText());
    }

    @Unique
    private static String tgpolyplus$nextFolder(String current) {
        var names = ServerFolders.names();
        var trimmed = current.trim();
        int index = -1;
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).equalsIgnoreCase(trimmed)) {
                index = i;
                break;
            }
        }
        return index + 1 < names.size() ? names.get(index + 1) : "";
    }
}
*///?}
