package dev.dubhe.gugle.carpet.entry;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public enum PermissionLevel {
    ALL(Commands.LEVEL_ALL),
    MODERATORS(Commands.LEVEL_MODERATORS),
    GAMEMASTERS(Commands.LEVEL_GAMEMASTERS),
    ADMINS(Commands.LEVEL_ADMINS),
    OWNERS(Commands.LEVEL_OWNERS);

    PermissionLevel(int level) {
        this.level = level;
    }

    private final int level;

    public boolean hasPermission(CommandSourceStack source) {
        return source.hasPermission(this.level);
    }
}
