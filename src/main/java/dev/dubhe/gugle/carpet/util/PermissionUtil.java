package dev.dubhe.gugle.carpet.util;

import carpet.utils.CommandHelper;
import dev.dubhe.gugle.carpet.config.GcaConfig;
import dev.dubhe.gugle.carpet.entry.NameBooleanInfo;
import dev.dubhe.gugle.carpet.entry.PermissionLevelDelegate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

//#if MC >= 260400
//$$ import dev.dubhe.gugle.carpet.permission_check.ConfigPermissionCheck;
//$$ import net.minecraft.commands.CommandPermissionLevels;
//$$ import net.minecraft.commands.Commands;
//$$ import javax.annotation.Nullable;
//$$ import net.minecraft.server.permissions.PermissionSet;
//$$ import java.util.UUID;
//#endif

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class PermissionUtil {

    public static Predicate<CommandSourceStack> configPermission(Supplier<?> level, Supplier<GcaConfig<NameBooleanInfo>> permission) {
        //#if MC >= 260400
        //$$ return Commands.hasPermission(new ConfigPermissionCheck(level, permission));
        //#else
        return stack -> CommandHelper.canUseCommand(stack, level.get()) && hasPermission(permission.get(), stack);
        //#endif
    }

    public static boolean hasPermission(GcaConfig<NameBooleanInfo> permission, CommandSourceStack stack) {
        if (PermissionLevelDelegate.GAMEMASTERS.hasPermission(stack)) return true;
        if (!stack.isPlayer()) return true;
        ServerPlayer player = stack.getPlayer();
        if (player == null) return false;
        return hasPlayerPermission(permission, player.getUUID().toString());
    }

    //#if MC >= 260400
    //$$ public static boolean hasPermission(GcaConfig<NameBooleanInfo> permission, PermissionSet permissions, @Nullable UUID uuid) {
    //$$     return CommandPermissionLevels.LEVEL_GAMEMASTERS.check(permissions)
    //$$         || (uuid != null && hasPlayerPermission(permission, uuid.toString()));
    //$$ }
    //#endif

    private static boolean hasPlayerPermission(GcaConfig<NameBooleanInfo> permission, String uuid) {
        return Optional.ofNullable(permission.get(uuid)).map(NameBooleanInfo::status).orElse(false);
    }

}
