package dev.dubhe.gugle.carpet.entry;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;

import java.util.function.Predicate;

public enum PermissionLevelDelegate {
    ALL(Commands.LEVEL_ALL),
    MODERATORS(Commands.LEVEL_MODERATORS),
    GAMEMASTERS(Commands.LEVEL_GAMEMASTERS),
    ADMINS(Commands.LEVEL_ADMINS),
    OWNERS(Commands.LEVEL_OWNERS);

    PermissionLevelDelegate(PermissionCheck level) {
        this.level = level;
    }

    private final PermissionCheck level;

    public Predicate<CommandSourceStack> predicate() {
        return this::hasPermission;
    }

    public boolean hasPermission(PermissionSetSupplier source) {
        return this.level.check(source.permissions());
    }
}
