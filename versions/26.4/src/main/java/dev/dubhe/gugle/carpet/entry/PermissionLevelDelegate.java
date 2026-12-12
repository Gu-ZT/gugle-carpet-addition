package dev.dubhe.gugle.carpet.entry;

import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;

import java.util.function.Predicate;

public enum PermissionLevelDelegate {
    ALL(CommandPermissionLevels.LEVEL_ALL),
    MODERATORS(CommandPermissionLevels.LEVEL_MODERATORS),
    GAMEMASTERS(CommandPermissionLevels.LEVEL_GAMEMASTERS),
    ADMINS(CommandPermissionLevels.LEVEL_ADMINS),
    OWNERS(CommandPermissionLevels.LEVEL_OWNERS);

    PermissionLevelDelegate(PermissionCheck level) {
        this.level = level;
    }

    private final PermissionCheck level;

    public Predicate<CommandSourceStack> predicate() {
        return Commands.hasPermission(this.level);
    }

    public boolean hasPermission(PermissionSetSupplier source) {
        return this.level.check(source.permissions());
    }
}
