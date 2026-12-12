package dev.dubhe.gugle.carpet.permission_check;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.storage.loot.Validatable;

import java.util.UUID;

public record PlayerParseContext(ParseContext delegate, UUID uuid) implements ParseContext {
    @Override
    public PermissionSet permissions() {
        return this.delegate.permissions();
    }

    @Override
    public HolderGetter.Provider holderGetters() {
        return this.delegate.holderGetters();
    }

    @Override
    public FeatureFlagSet enabledFeatures() {
        return this.delegate.enabledFeatures();
    }

    @Override
    public <T extends Validatable> ValidationWrapper<T> getOrCreateValidationWrapper(Holder<T> element, ContextKeySet contextKeySet) throws CommandSyntaxException {
        return this.delegate.getOrCreateValidationWrapper(element, contextKeySet);
    }
}
