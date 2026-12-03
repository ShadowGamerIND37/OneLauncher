package pl.smpessentials.feature;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.List;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1799;
import net.minecraft.class_2172;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import pl.smpessentials.Compat;
import pl.smpessentials.gui.KitViewScreen;
import pl.smpessentials.gui.TierProfileScreen;
import pl.smpessentials.module.Modules;

public class Commands {
   public static void register() {
      ClientCommandRegistrationCallback.EVENT.register((ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> register(dispatcher));
   }

   public static int reply(CommandContext<FabricClientCommandSource> context, String message) {
      ((FabricClientCommandSource)context.getSource()).sendFeedback(class_2561.method_43470(message));
      return 1;
   }

   public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
      SuggestionProvider<FabricClientCommandSource> kits = (context, builder) -> class_2172.method_9265(ClientKits.names(), builder);
      if (!FabricLoader.getInstance().isModLoaded("clientkits")) {
         dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("ck").requires((source) -> Modules.CLIENT_KITS.enabled && Modules.CLIENT_KITS_COMMAND.value)).then(ClientCommandManager.literal("save").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes((context) -> reply(context, ClientKits.save(StringArgumentType.getString(context, "name"))))))).then(ClientCommandManager.literal("load").then(((RequiredArgumentBuilder)ClientCommandManager.argument("name", StringArgumentType.word()).suggests(kits).executes((context) -> reply(context, ClientKits.load(StringArgumentType.getString(context, "name"))))).then(ClientCommandManager.argument("player", StringArgumentType.word()).suggests((context, builder) -> class_2172.method_9265(((FabricClientCommandSource)context.getSource()).method_9262(), builder)).executes((context) -> reply(context, ClientKits.loadTo(StringArgumentType.getString(context, "name"), StringArgumentType.getString(context, "player"), ((FabricClientCommandSource)context.getSource()).method_9262()))))))).then(ClientCommandManager.literal("delete").then(ClientCommandManager.argument("name", StringArgumentType.word()).suggests(kits).executes((context) -> reply(context, ClientKits.delete(StringArgumentType.getString(context, "name"))))))).then(ClientCommandManager.literal("view").then(ClientCommandManager.argument("name", StringArgumentType.word()).suggests(kits).executes((context) -> view(context, StringArgumentType.getString(context, "name")))))).then(ClientCommandManager.literal("preview").then(ClientCommandManager.argument("name", StringArgumentType.word()).suggests(kits).executes((context) -> view(context, StringArgumentType.getString(context, "name")))))).then(ClientCommandManager.literal("copy").then(ClientCommandManager.argument("name", StringArgumentType.word()).suggests(kits).executes((context) -> reply(context, ClientKits.copy(StringArgumentType.getString(context, "name"))))))).then(ClientCommandManager.literal("paste").executes((context) -> reply(context, ClientKits.paste())))).then(ClientCommandManager.literal("list").executes((context) -> reply(context, ClientKits.names().isEmpty() ? "You have no kits" : "Kits: " + String.join(", ", ClientKits.names())))));
      }

      dispatcher.register((LiteralArgumentBuilder)ClientCommandManager.literal("tiers").then(ClientCommandManager.argument("player", StringArgumentType.word()).suggests((context, builder) -> class_2172.method_9265(((FabricClientCommandSource)context.getSource()).method_9262(), builder)).executes((context) -> {
         String name = StringArgumentType.getString(context, "player");
         class_310 minecraft = class_310.method_1551();
         minecraft.execute(() -> minecraft.method_29970(new TierProfileScreen(name)));
         return 1;
      })));
      dispatcher.register((LiteralArgumentBuilder)ClientCommandManager.literal("clearchat").executes((context) -> {
         Compat.chat().method_1808(false);
         return 1;
      }));
   }

   public static int view(CommandContext<FabricClientCommandSource> context, String name) {
      if (!Modules.CLIENT_KITS.enabled) {
         return reply(context, "Client Kits is turned off");
      } else {
         List<class_1799> stacks = ClientKits.stacks(name);
         if (stacks == null) {
            return reply(context, "No kit named " + name);
         } else {
            class_310 minecraft = class_310.method_1551();
            minecraft.execute(() -> minecraft.method_29970(new KitViewScreen(name, stacks)));
            return 1;
         }
      }
   }
}
