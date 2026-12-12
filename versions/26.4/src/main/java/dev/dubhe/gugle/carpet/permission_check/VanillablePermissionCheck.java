package dev.dubhe.gugle.carpet.permission_check;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.dubhe.gugle.carpet.mixin.CommandHelperAccessor;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;

import java.util.function.Supplier;

public record VanillablePermissionCheck(Supplier<String> level, PermissionCheck origin) implements PermissionCheck {
    public static final MapCodec<VanillablePermissionCheck> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.STRING.fieldOf("level").forGetter(permission -> permission.level().get()),
        PermissionCheck.CODEC.fieldOf("origin").forGetter(VanillablePermissionCheck::origin)
    ).apply(instance, (level, check) -> new VanillablePermissionCheck(() -> level, check)));

    @Override
    public boolean check(PermissionSet permissionSet) {
        String commandLevel = this.level.get();
        return "vanilla".equals(commandLevel)
            ? this.origin.check(permissionSet)
            : CommandHelperAccessor.invokeCanUseCommand(permissionSet, commandLevel);
    }

    @Override
    public MapCodec<VanillablePermissionCheck> codec() {
        return CODEC;
    }
}
