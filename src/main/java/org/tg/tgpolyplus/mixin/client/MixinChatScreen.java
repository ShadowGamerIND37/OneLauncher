package org.tg.tgpolyplus.mixin.client;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.tg.tgpolyplus.client.emoji.EmojiChatPicker;
import org.tg.tgpolyplus.client.emoji.EmojiRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//? if >= 26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}

//? if >= 1.21.10 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}

//? if < 26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

@Mixin(ChatScreen.class)
public abstract class MixinChatScreen {
    @Shadow protected EditBox input;
    @Shadow private CommandSuggestions commandSuggestions;

    @Unique private static final Pattern TGPOLYPLUS_TOKEN = Pattern.compile("(?<![A-Za-z0-9_:/.+\\-]):([a-z0-9_+\\-]{2,})$");
    @Unique private static final int TGPOLYPLUS_MAX = 10;
    @Unique private static final int TGPOLYPLUS_LINE_H = 12;
    @Unique private static final int TGPOLYPLUS_CHAT_BACKGROUND = 0x80000000;

    @Unique private final EmojiChatPicker tgpolyplus$picker = new EmojiChatPicker();

    @Unique private List<String> tgpolyplus$suggestions = Collections.emptyList();
    @Unique private int tgpolyplus$selected = 0;
    @Unique private int tgpolyplus$tokenStart = -1;
    @Unique private String tgpolyplus$token = null;

    @Inject(method = "init", at = @At("TAIL"))
    private void tgpolyplus$installEmojiFormatter(CallbackInfo ci) {
        if (input == null) return;
        //? if >= 1.21.10 {
        input.addFormatter((str, offset) -> tgpolyplus$formatInput(str));
        //?} else {
        /*input.setFormatter((str, offset) -> tgpolyplus$formatInput(str));
        *///?}
    }

    @Unique
    private FormattedCharSequence tgpolyplus$formatInput(String str) {
        if (EmojiRegistry.enabled()) {
            FormattedCharSequence styled = EmojiRegistry.styleInput(str, Style.EMPTY);
            if (styled != null) return styled;
        }
        return FormattedCharSequence.forward(str, Style.EMPTY);
    }

    @Unique
    private void tgpolyplus$refresh() {
        tgpolyplus$suggestions = Collections.emptyList();
        tgpolyplus$tokenStart = -1;
        if (input == null || !EmojiRegistry.enabled()) {
            tgpolyplus$token = null;
            return;
        }
        if (commandSuggestions != null && commandSuggestions.isVisible()) {
            tgpolyplus$token = null;
            return;
        }
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        Matcher m = TGPOLYPLUS_TOKEN.matcher(value.substring(0, cursor));
        if (!m.find()) {
            tgpolyplus$token = null;
            return;
        }
        String prefix = m.group(1);
        List<String> found = EmojiRegistry.completions(prefix, TGPOLYPLUS_MAX);
        if (found.isEmpty()) {
            tgpolyplus$token = null;
            return;
        }
        if (!prefix.equals(tgpolyplus$token)) {
            tgpolyplus$selected = 0;
            tgpolyplus$token = prefix;
        }
        tgpolyplus$suggestions = found;
        tgpolyplus$tokenStart = m.start();
        if (tgpolyplus$selected >= found.size()) tgpolyplus$selected = 0;
    }

    @Unique
    private boolean tgpolyplus$accept() {
        if (tgpolyplus$suggestions.isEmpty() || tgpolyplus$tokenStart < 0) return false;
        String alias = tgpolyplus$suggestions.get(tgpolyplus$selected);
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        String before = value.substring(0, tgpolyplus$tokenStart);
        String after = value.substring(cursor);
        String insert = ":" + alias + ":";
        input.setValue(before + insert + after);
        input.setCursorPosition((before + insert).length());
        tgpolyplus$suggestions = Collections.emptyList();
        tgpolyplus$tokenStart = -1;
        tgpolyplus$token = null;
        return true;
    }

    @Unique
    private boolean tgpolyplus$handleKey(int key, boolean shiftDown) {
        if (tgpolyplus$picker.handleKey(key, shiftDown, this::tgpolyplus$insertEmoji)) return true;
        if (tgpolyplus$suggestions.isEmpty()) return false;
        int n = tgpolyplus$suggestions.size();
        switch (key) {
            case InputConstants.KEY_UP:
                tgpolyplus$selected = (tgpolyplus$selected - 1 + n) % n;
                return true;
            case InputConstants.KEY_DOWN:
                tgpolyplus$selected = (tgpolyplus$selected + 1) % n;
                return true;
            case InputConstants.KEY_TAB:
            case InputConstants.KEY_RETURN:
            case InputConstants.KEY_NUMPADENTER:
                return tgpolyplus$accept();
            case InputConstants.KEY_ESCAPE:
                tgpolyplus$suggestions = Collections.emptyList();
                tgpolyplus$tokenStart = -1;
                tgpolyplus$token = null;
                return true;
            default:
                return false;
        }
    }

    @Inject(
        //? if >= 26.1 {
        method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
        //?} else {
        /*method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
        *///?}
        at = @At("TAIL")
    )
    private void tgpolyplus$renderEmoji(
        //? if >= 26.1 {
        GuiGraphicsExtractor graphics,
        //?} else {
        /*GuiGraphics graphics,
        *///?}
        int mouseX, int mouseY, float delta, CallbackInfo ci
    ) {
        Font font = Minecraft.getInstance().font;
        if (input != null && EmojiRegistry.enabled()) {
            tgpolyplus$picker.layout(input.getX(), input.getY(), input.getWidth());
            tgpolyplus$picker.render(graphics, font, mouseX, mouseY);
        }
        tgpolyplus$refresh();
        if (tgpolyplus$suggestions.isEmpty() || tgpolyplus$picker.isOpen()) return;
        int x = input.getX();
        int bottom = input.getY() - 2;
        int top = bottom - tgpolyplus$suggestions.size() * TGPOLYPLUS_LINE_H;
        int width = 0;
        for (String a : tgpolyplus$suggestions) width = Math.max(width, font.width(EmojiRegistry.suggestionRow(a)));
        width += 6;
        graphics.fill(x, top, x + width, bottom, Minecraft.getInstance().options.getBackgroundColor(TGPOLYPLUS_CHAT_BACKGROUND));
        for (int i = 0; i < tgpolyplus$suggestions.size(); i++) {
            int rowY = top + i * TGPOLYPLUS_LINE_H;
            if (i == tgpolyplus$selected) graphics.fill(x, rowY, x + width, rowY + TGPOLYPLUS_LINE_H, 0x40FFFFFF);
            int color = i == tgpolyplus$selected ? 0xFFFFFF00 : 0xFFAAAAAA;
            //? if >= 26.1 {
            graphics.text(font, EmojiRegistry.suggestionRow(tgpolyplus$suggestions.get(i)), x + 3, rowY + 2, color);
            //?} else {
            /*graphics.drawString(font, EmojiRegistry.suggestionRow(tgpolyplus$suggestions.get(i)), x + 3, rowY + 2, color);
            *///?}
        }
    }

    //? if >= 1.21.10 {
    public boolean charTyped(CharacterEvent event) {
        if (tgpolyplus$picker.charTyped(event.codepoint())) return true;
        GuiEventListener focused = ((Screen) (Object) this).getFocused();
        return focused != null && focused.charTyped(event);
    }
    //?} else {
    /*public boolean charTyped(char codepoint, int modifiers) {
        if (tgpolyplus$picker.charTyped(codepoint)) return true;
        GuiEventListener focused = ((Screen) (Object) this).getFocused();
        return focused != null && focused.charTyped(codepoint, modifiers);
    }
    *///?}

    @WrapMethod(
        //? if >= 1.21.10 {
        method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z"
        //?} else {
        /*method = "keyPressed(III)Z"
        *///?}
    )
    //? if >= 1.21.10 {
    private boolean tgpolyplus$keyPressed(KeyEvent event, Operation<Boolean> original) {
        return tgpolyplus$handleKey(event.key(), event.hasShiftDown()) || original.call(event);
    }
    //?} else {
    /*private boolean tgpolyplus$keyPressed(int key, int scan, int mods, Operation<Boolean> original) {
        return tgpolyplus$handleKey(key, Screen.hasShiftDown()) || original.call(key, scan, mods);
    }
    *///?}

    @Unique
    private boolean tgpolyplus$emojiClicked(double mouseX, double mouseY, int button, boolean shiftDown) {
        if (input == null || !EmojiRegistry.enabled()) return false;
        tgpolyplus$picker.layout(input.getX(), input.getY(), input.getWidth());
        return tgpolyplus$picker.mouseClicked(mouseX, mouseY, button, shiftDown, this::tgpolyplus$insertEmoji);
    }

    @Unique
    private boolean tgpolyplus$emojiScrolled(double mouseX, double mouseY, double deltaY) {
        if (input == null || !EmojiRegistry.enabled()) return false;
        tgpolyplus$picker.layout(input.getX(), input.getY(), input.getWidth());
        return tgpolyplus$picker.mouseScrolled(mouseX, mouseY, deltaY);
    }

    @Unique
    private void tgpolyplus$insertEmoji(String alias) {
        String value = input.getValue();
        int cursor = Math.min(input.getCursorPosition(), value.length());
        String insert = ":" + alias + ":";
        input.setValue(value.substring(0, cursor) + insert + value.substring(cursor));
        input.setCursorPosition(cursor + insert.length());
    }

    @WrapMethod(
        //? if >= 1.21.10 {
        method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"
        //?} else {
        /*method = "mouseClicked(DDI)Z"
        *///?}
    )
    //? if >= 1.21.10 {
    private boolean tgpolyplus$mouseClicked(MouseButtonEvent event, boolean doubleClick, Operation<Boolean> original) {
        if (tgpolyplus$emojiClicked(event.x(), event.y(), event.button(), event.hasShiftDown())) return true;
        return original.call(event, doubleClick);
    }
    //?} else {
    /*private boolean tgpolyplus$mouseClicked(double mouseX, double mouseY, int button, Operation<Boolean> original) {
        if (tgpolyplus$emojiClicked(mouseX, mouseY, button, Screen.hasShiftDown())) return true;
        return original.call(mouseX, mouseY, button);
    }
    *///?}

    @WrapMethod(method = "mouseScrolled(DDDD)Z")
    private boolean tgpolyplus$mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY, Operation<Boolean> original) {
        if (tgpolyplus$emojiScrolled(mouseX, mouseY, deltaY)) return true;
        return original.call(mouseX, mouseY, deltaX, deltaY);
    }
}
//?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.game.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.TextRenderer;
import org.lwjgl.input.Mouse;
import com.mojang.blaze3d.platform.InputConstants;
import org.tg.tgoneconfig.internal.legacy.KeyCodes;
import org.tg.tgpolyplus.client.emoji.EmojiChatPicker;
import org.tg.tgpolyplus.client.emoji.EmojiRegistry;
import org.tg.tgpolyplus.client.emoji.PickerGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(ChatScreen.class)
public abstract class MixinChatScreen extends Screen {
    @Shadow protected TextFieldWidget chatField;

    @Unique private static final Pattern TGPOLYPLUS_TOKEN = Pattern.compile("(?<![A-Za-z0-9_:/.+\\-]):([a-z0-9_+\\-]{2,})$");
    @Unique private static final int TGPOLYPLUS_MAX = 10;
    @Unique private static final int TGPOLYPLUS_LINE_H = 12;
    @Unique private static final int TGPOLYPLUS_CHAT_BACKGROUND = 0x80000000;

    @Unique private final EmojiChatPicker tgpolyplus$picker = new EmojiChatPicker();

    @Unique private List<String> tgpolyplus$suggestions = Collections.emptyList();
    @Unique private int tgpolyplus$selected = 0;
    @Unique private int tgpolyplus$tokenStart = -1;
    @Unique private String tgpolyplus$token = null;

    @Unique
    private void tgpolyplus$layout() {
        tgpolyplus$picker.layout(chatField.x, chatField.y, chatField.getInnerWidth());
    }

    @Unique
    private void tgpolyplus$refresh() {
        tgpolyplus$suggestions = Collections.emptyList();
        tgpolyplus$tokenStart = -1;
        if (chatField == null || !EmojiRegistry.enabled()) {
            tgpolyplus$token = null;
            return;
        }
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        Matcher m = TGPOLYPLUS_TOKEN.matcher(value.substring(0, cursor));
        if (!m.find()) {
            tgpolyplus$token = null;
            return;
        }
        String prefix = m.group(1);
        List<String> found = EmojiRegistry.completions(prefix, TGPOLYPLUS_MAX);
        if (found.isEmpty()) {
            tgpolyplus$token = null;
            return;
        }
        if (!prefix.equals(tgpolyplus$token)) {
            tgpolyplus$selected = 0;
            tgpolyplus$token = prefix;
        }
        tgpolyplus$suggestions = found;
        tgpolyplus$tokenStart = m.start();
        if (tgpolyplus$selected >= found.size()) tgpolyplus$selected = 0;
    }

    @Unique
    private boolean tgpolyplus$accept() {
        if (tgpolyplus$suggestions.isEmpty() || tgpolyplus$tokenStart < 0) return false;
        String alias = tgpolyplus$suggestions.get(tgpolyplus$selected);
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        String before = value.substring(0, tgpolyplus$tokenStart);
        String after = value.substring(cursor);
        String insert = ":" + alias + ":";
        chatField.setText(before + insert + after);
        chatField.setCursor((before + insert).length());
        tgpolyplus$suggestions = Collections.emptyList();
        tgpolyplus$tokenStart = -1;
        tgpolyplus$token = null;
        return true;
    }

    @Unique
    private boolean tgpolyplus$handleKey(int key, boolean shiftDown) {
        if (tgpolyplus$picker.handleKey(key, shiftDown, this::tgpolyplus$insertEmoji)) return true;
        if (tgpolyplus$suggestions.isEmpty()) return false;
        int n = tgpolyplus$suggestions.size();
        switch (key) {
            case InputConstants.KEY_UP:
                tgpolyplus$selected = (tgpolyplus$selected - 1 + n) % n;
                return true;
            case InputConstants.KEY_DOWN:
                tgpolyplus$selected = (tgpolyplus$selected + 1) % n;
                return true;
            case InputConstants.KEY_TAB:
            case InputConstants.KEY_RETURN:
            case InputConstants.KEY_NUMPADENTER:
                return tgpolyplus$accept();
            case InputConstants.KEY_ESCAPE:
                tgpolyplus$suggestions = Collections.emptyList();
                tgpolyplus$tokenStart = -1;
                tgpolyplus$token = null;
                return true;
            default:
                return false;
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void tgpolyplus$renderEmoji(int mouseX, int mouseY, float delta, CallbackInfo ci) {
        TextRenderer font = Minecraft.getInstance().textRenderer;
        if (chatField != null && EmojiRegistry.enabled()) {
            tgpolyplus$layout();
            tgpolyplus$picker.render(PickerGraphics.INSTANCE, font, mouseX, mouseY);
        }
        tgpolyplus$refresh();
        if (tgpolyplus$suggestions.isEmpty() || tgpolyplus$picker.isOpen()) return;
        int x = chatField.x;
        int bottom = chatField.y - 2;
        int top = bottom - tgpolyplus$suggestions.size() * TGPOLYPLUS_LINE_H;
        int width = 0;
        for (String a : tgpolyplus$suggestions) width = Math.max(width, font.getWidth(EmojiRegistry.suggestionText(a)));
        width += 6;
        GuiElement.fill(x, top, x + width, bottom, TGPOLYPLUS_CHAT_BACKGROUND);
        for (int i = 0; i < tgpolyplus$suggestions.size(); i++) {
            int rowY = top + i * TGPOLYPLUS_LINE_H;
            if (i == tgpolyplus$selected) GuiElement.fill(x, rowY, x + width, rowY + TGPOLYPLUS_LINE_H, 0x40FFFFFF);
            int color = i == tgpolyplus$selected ? 0xFFFFFF00 : 0xFFAAAAAA;
            font.drawWithShadow(EmojiRegistry.suggestionText(tgpolyplus$suggestions.get(i)), x + 3, rowY + 2, color);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$keyPressed(char chr, int key, CallbackInfo ci) {
        if (tgpolyplus$handleKey(KeyCodes.fromLegacy(key).getValue(), Screen.isShiftDown())
                || (chr >= ' ' && tgpolyplus$picker.charTyped(chr))) {
            ci.cancel();
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$mouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (chatField == null || !EmojiRegistry.enabled()) return;
        tgpolyplus$layout();
        if (tgpolyplus$picker.mouseClicked(mouseX, mouseY, KeyCodes.mouseFromLegacy(button), Screen.isShiftDown(), this::tgpolyplus$insertEmoji)) ci.cancel();
    }

    @Inject(method = "handleMouse", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$mouseScrolled(CallbackInfo ci) {
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0 || chatField == null || !EmojiRegistry.enabled()) return;
        int mouseX = Mouse.getEventX() * this.width / this.minecraft.width;
        int mouseY = this.height - Mouse.getEventY() * this.height / this.minecraft.height - 1;
        tgpolyplus$layout();
        if (tgpolyplus$picker.mouseScrolled(mouseX, mouseY, wheel)) ci.cancel();
    }

    @Unique
    private void tgpolyplus$insertEmoji(String alias) {
        String value = chatField.getText();
        int cursor = Math.min(chatField.getCursor(), value.length());
        String insert = ":" + alias + ":";
        chatField.setText(value.substring(0, cursor) + insert + value.substring(cursor));
        chatField.setCursor(cursor + insert.length());
    }
}
*///?}
