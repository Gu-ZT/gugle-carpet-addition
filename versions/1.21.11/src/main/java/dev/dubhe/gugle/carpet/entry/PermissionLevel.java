package dev.dubhe.gugle.carpet.entry;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;

public enum PermissionLevel {
    ALL(Commands.LEVEL_ALL),
    MODERATORS(Commands.LEVEL_MODERATORS),
    GAMEMASTERS(Commands.LEVEL_GAMEMASTERS),
    ADMINS(Commands.LEVEL_ADMINS),
    OWNERS(Commands.LEVEL_OWNERS);

    PermissionLevel(PermissionCheck level) {
        this.level = level;
    }

    private final PermissionCheck level;

    public boolean hasPermission(CommandSourceStack source) {
        return this.level.check(source.permissions());
    }
}
