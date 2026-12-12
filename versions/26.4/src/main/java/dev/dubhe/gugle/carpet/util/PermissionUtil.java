package dev.dubhe.gugle.carpet.util;

import dev.dubhe.gugle.carpet.config.GcaConfig;
import dev.dubhe.gugle.carpet.entry.NameBooleanInfo;
import dev.dubhe.gugle.carpet.permission_check.ConfigPermissionCheck;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionSet;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class PermissionUtil {

    public static Predicate<CommandSourceStack> configPermission(Supplier<?> level, Supplier<GcaConfig<NameBooleanInfo>> permission) {
        return Commands.hasPermission(new ConfigPermissionCheck(level, permission));
    }

    public static boolean hasPermission(GcaConfig<NameBooleanInfo> permission, PermissionSet permissions, @Nullable UUID uuid) {
        return CommandPermissionLevels.LEVEL_GAMEMASTERS.check(permissions)
            || (uuid != null && Optional.ofNullable(permission.get(uuid.toString())).map(NameBooleanInfo::status).orElse(false));
    }

}
