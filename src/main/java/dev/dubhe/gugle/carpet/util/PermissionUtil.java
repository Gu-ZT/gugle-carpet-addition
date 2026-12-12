package dev.dubhe.gugle.carpet.util;

import carpet.utils.CommandHelper;
import dev.dubhe.gugle.carpet.config.GcaConfig;
import dev.dubhe.gugle.carpet.entry.NameBooleanInfo;
import dev.dubhe.gugle.carpet.entry.PermissionLevelDelegate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class PermissionUtil {

    public static Predicate<CommandSourceStack> configPermission(Supplier<?> level, Supplier<GcaConfig<NameBooleanInfo>> permission) {
        return stack -> CommandHelper.canUseCommand(stack, level.get()) && hasPermission(permission.get(), stack);
    }

    private static boolean hasPermission(GcaConfig<NameBooleanInfo> permission, CommandSourceStack stack) {
        if (PermissionLevelDelegate.GAMEMASTERS.hasPermission(stack)) return true;
        if (!stack.isPlayer()) return true;
        ServerPlayer player = stack.getPlayer();
        if (player == null) return false;
        return Optional.ofNullable(permission.get(player.getUUID().toString())).map(NameBooleanInfo::status).orElse(false);
    }

}
