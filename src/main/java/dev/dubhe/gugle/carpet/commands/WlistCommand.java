package dev.dubhe.gugle.carpet.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import dev.dubhe.gugle.carpet.GcaSetting;
import dev.dubhe.gugle.carpet.config.GcaConfig;
import dev.dubhe.gugle.carpet.entry.NameBooleanInfo;
import dev.dubhe.gugle.carpet.entry.PermissionLevelDelegate;
import dev.dubhe.gugle.carpet.entry.PlayerGameProfileCache;
import dev.dubhe.gugle.carpet.tools.ModCommands;
import dev.dubhe.gugle.carpet.util.CommandUtil;
import dev.dubhe.gugle.carpet.util.PermissionUtil;
import net.minecraft.commands.CommandSourceStack;
//#if MC >= 260400
//$$ import net.minecraft.commands.suggestions.SuggestionContext;
//$$ import net.minecraft.commands.suggestions.SuggestionProviders;
//#endif
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;

import java.util.List;

public class WlistCommand {
    private static final SimpleCommandExceptionType ERROR_ALREADY_WHITELISTED = new SimpleCommandExceptionType(Component.translatable(
        "commands.whitelist.add.failed"));
    private static final SimpleCommandExceptionType ERROR_NOT_WHITELISTED = new SimpleCommandExceptionType(Component.translatable(
        "commands.whitelist.remove.failed"));

    private static final GcaConfig<NameBooleanInfo> WLIST_PERMISSION_CONFIG = GcaConfig.create("wlist", NameBooleanInfo.CODEC);

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            ModCommands.root(dispatcher, "wlist")
                .requires(PermissionUtil.configPermission(() -> GcaSetting.commandWlist, () -> WLIST_PERMISSION_CONFIG))
                .executes(WlistCommand::list)
                .then(
                    Commands.literal("permission")
                        .requires(PermissionLevelDelegate.GAMEMASTERS.predicate())
                        .then(
                            Commands.literal("add")
                                .then(
                                    Commands.argument("targets", GameProfileArgument.gameProfile())
                                        .executes(WlistCommand::permissionAdd)
                                )
                        )
                        .then(
                            Commands.literal("remove")
                                .then(
                                    Commands.argument("targets", GameProfileArgument.gameProfile())
                                        .executes(WlistCommand::permissionRemove)
                                )
                        )
                )
                .then(
                    Commands.literal("add")
                        .then(
                            Commands.argument("targets", GameProfileArgument.gameProfile())
                                //#if MC >= 260400
                                //$$ .suggests(SuggestionProviders.serverOnly((server, context, suggestionsBuilder) -> {
                                //#else
                                .suggests((context, suggestionsBuilder) -> {
                                    MinecraftServer server = context.getSource().getServer();
                                //#endif
                                    PlayerList playerList = server.getPlayerList();
                                    return SharedSuggestionProvider.suggest(
                                        playerList.getPlayers()
                                            .stream()
                                            .filter(player -> !playerList.getWhiteList()
                                                .isWhiteListed(PlayerGameProfileCache.of(player).profile()))
                                            .map(player -> player.getGameProfile().getName()),
                                        suggestionsBuilder
                                    );
                                //#if MC >= 260400
                                //$$ }))
                                //#else
                                })
                                //#endif
                                .executes(WlistCommand::add)
                        )
                )
                .then(
                    Commands.literal("remove")
                        .then(
                            Commands.argument("targets", GameProfileArgument.gameProfile())
                                //#if MC >= 260400
                                //$$ .suggests(SuggestionProviders.serverOnly((server, context, builder) ->
                                //$$     SuggestionContext.suggest(server.getPlayerList().getWhiteListNames(), builder)))
                                //#else
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                    context.getSource().getServer().getPlayerList().getWhiteListNames(), builder))
                                //#endif
                                .executes(WlistCommand::remove)
                        )
                )
        );
    }

    public static int add(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        UserWhiteList whiteList = source.getServer().getPlayerList().getWhiteList();

        int counter = 0;
        List<PlayerGameProfileCache> profiles = CommandUtil.parseGameProfiles(context, "targets");
        for (PlayerGameProfileCache info : profiles) {
            if (whiteList.isWhiteListed(info.profile())) continue;
            UserWhiteListEntry userWhiteListEntry = new UserWhiteListEntry(info.profile());
            whiteList.add(userWhiteListEntry);
            counter++;
            source.sendSuccess(() -> Component.translatable("commands.whitelist.add.success", Component.literal(info.name())), true);
        }
        if (counter == 0) throw ERROR_ALREADY_WHITELISTED.create();
        return counter;
    }

    public static int remove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        UserWhiteList whiteList = source.getServer().getPlayerList().getWhiteList();

        int counter = 0;
        List<PlayerGameProfileCache> profiles = CommandUtil.parseGameProfiles(context, "targets");
        for (PlayerGameProfileCache info : profiles) {
            if (whiteList.isWhiteListed(info.profile())) {
                UserWhiteListEntry userWhiteListEntry = new UserWhiteListEntry(info.profile());
                whiteList.remove(userWhiteListEntry);
                counter++;
                source.sendSuccess(() -> Component.translatable("commands.whitelist.remove.success", Component.literal(info.name())), true);
            }
        }
        if (counter == 0) throw ERROR_NOT_WHITELISTED.create();
        source.getServer().kickUnlistedPlayers(
            //#if MC<12109
            source
            //#endif
        );
        return counter;
    }

    public static int list(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String[] strings = source.getServer().getPlayerList().getWhiteListNames();
        if (strings.length == 0) {
            source.sendSuccess(() -> Component.translatable("commands.whitelist.none"), false);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.whitelist.list", strings.length, String.join(", ", strings)), false);
        }
        return strings.length;
    }

    private static int permissionAdd(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        WLIST_PERMISSION_CONFIG.tryInit(context);

        int counter = 0;
        List<PlayerGameProfileCache> profiles = CommandUtil.parseGameProfiles(context, "targets");
        for (PlayerGameProfileCache info : profiles) {
            WLIST_PERMISSION_CONFIG.update(new NameBooleanInfo(info.uuid().toString(), true), false);
            counter++;
            context.getSource()
                .sendSuccess(
                    () -> Component.literal("Player %s has been granted permission to operate the whitelist.".formatted(info.name())),
                    true
                );
        }
        if (counter > 0) WLIST_PERMISSION_CONFIG.setDirty();
        return counter;
    }

    private static int permissionRemove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        WLIST_PERMISSION_CONFIG.tryInit(context);


        int counter = 0;
        List<PlayerGameProfileCache> profiles = CommandUtil.parseGameProfiles(context, "targets");
        for (PlayerGameProfileCache info : profiles) {
            WLIST_PERMISSION_CONFIG.update(new NameBooleanInfo(info.uuid().toString(), false), false);
            counter++;
            context.getSource()
                .sendSuccess(() -> Component.literal("Revoked player %s's permission to operate the whitelist".formatted(info.name())), true);
        }
        if (counter > 0) WLIST_PERMISSION_CONFIG.setDirty();
        return counter;
    }
}
