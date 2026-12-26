package dev.dubhe.gugle.carpet.util;

import carpet.utils.CommandHelper;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.dubhe.gugle.carpet.config.GcaConfig;
import dev.dubhe.gugle.carpet.entry.NameBooleanInfo;
import dev.dubhe.gugle.carpet.entry.PermissionLevelDelegate;
import dev.dubhe.gugle.carpet.entry.PlayerGameProfileCache;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.function.Supplier;
//#if MC >= 260400
//$$ import net.minecraft.commands.suggestions.SuggestionProviders;
//$$ import carpet.helpers.CommandSourceRequirement;
//#endif

public class CommandUtil {

    public static List<PlayerGameProfileCache> parseGameProfiles(
        CommandContext<CommandSourceStack> context,
        String name
    ) throws CommandSyntaxException {
        return GameProfileArgument.getGameProfiles(context, name)
            .stream()
            .map(PlayerGameProfileCache::of)
            .toList();
    }

    public static <T> Optional<T> getOptional(CommandSupplier<T> getter) throws CommandSyntaxException {
        try {
            return Optional.of(getter.get());
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public static <T> T getArgOrDefault(CommandSupplier<T> getter, Supplier<T> defaultValue) throws CommandSyntaxException {
        try {
            return getter.get();
        } catch (IllegalArgumentException e) {
            return defaultValue.get();
        }
    }

    public static SuggestionProvider<CommandSourceStack> suggest(ServerSuggestionProvider provider) {
        //#if MC >= 260400
        //$$ return SuggestionProviders.serverOnly(provider::getSuggestions);
        //#else
        return (context, builder) -> provider.getSuggestions(context.getSource().getServer(), context, builder);
        //#endif
    }

    public static Predicate<CommandSourceStack> commandPermission(Supplier<Object> commandLevel) {
        //#if MC < 260400
        return stack -> CommandHelper.canUseCommand(stack, commandLevel.get());
        //#else
        //$$ return CommandHelper.commandPermission(commandLevel);
        //#endif
    }

    public static Predicate<CommandSourceStack> configPermission(Supplier<?> level, Supplier<GcaConfig<NameBooleanInfo>> permission) {
        return
            //#if MC >= 260400
            //$$ new CommandSourceRequirement<>(
            //#endif
            source -> CommandHelper.canUseCommand(source, level.get()) && hasPermission(permission.get(), source)
            //#if MC >= 260400
            //$$ )
            //#endif
            ;
    }

    private static boolean hasPermission(GcaConfig<NameBooleanInfo> permission, CommandSourceStack source) {
        if (PermissionLevelDelegate.GAMEMASTERS.hasPermission(source)) return true;
        ServerPlayer player = source.getPlayer();
        if (player == null) return false;
        return Optional.ofNullable(permission.get(player.getUUID().toString())).map(NameBooleanInfo::status).orElse(false);
    }

    @FunctionalInterface
    public interface ServerSuggestionProvider {
        CompletableFuture<Suggestions> getSuggestions(MinecraftServer server, CommandContext<?> context, SuggestionsBuilder builder) throws CommandSyntaxException;
    }

    @FunctionalInterface
    public interface CommandSupplier<T> {
        T get() throws CommandSyntaxException;
    }
}
