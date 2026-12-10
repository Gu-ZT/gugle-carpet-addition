package dev.dubhe.gugle.carpet.entry;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.function.Predicate;

public enum PermissionLevelDelegate {
    ALL(Commands.LEVEL_ALL),
    MODERATORS(Commands.LEVEL_MODERATORS),
    GAMEMASTERS(Commands.LEVEL_GAMEMASTERS),
    ADMINS(Commands.LEVEL_ADMINS),
    OWNERS(Commands.LEVEL_OWNERS);

    PermissionLevelDelegate(int level) {
        this.level = level;
    }

    private final int level;

    public Predicate<CommandSourceStack> predicate() {
        return this::hasPermission;
    }

    public boolean hasPermission(CommandSourceStack source) {
        return source.hasPermission(this.level);
    }
}
