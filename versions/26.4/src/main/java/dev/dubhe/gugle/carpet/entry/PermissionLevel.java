package dev.dubhe.gugle.carpet.entry;

import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionCheck;

public enum PermissionLevel {
    ALL(CommandPermissionLevels.LEVEL_ALL),
    MODERATORS(CommandPermissionLevels.LEVEL_MODERATORS),
    GAMEMASTERS(CommandPermissionLevels.LEVEL_GAMEMASTERS),
    ADMINS(CommandPermissionLevels.LEVEL_ADMINS),
    OWNERS(CommandPermissionLevels.LEVEL_OWNERS);

    PermissionLevel(PermissionCheck level) {
        this.level = level;
    }

    private final PermissionCheck level;

    public boolean hasPermission(CommandSourceStack source) {
        return this.level.check(source.permissions());
    }
}
