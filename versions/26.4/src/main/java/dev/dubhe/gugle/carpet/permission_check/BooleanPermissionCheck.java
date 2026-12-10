package dev.dubhe.gugle.carpet.permission_check;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;

import java.util.function.Supplier;

public record BooleanPermissionCheck(Supplier<Boolean> value, PermissionCheck origin) implements PermissionCheck {
    public static final MapCodec<BooleanPermissionCheck> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.BOOL.fieldOf("value").forGetter(check -> check.value().get()),
        PermissionCheck.CODEC.fieldOf("origin").forGetter(BooleanPermissionCheck::origin)
    ).apply(instance, (value, origin) -> new BooleanPermissionCheck(() -> value, origin)));

    @Override
    public boolean check(PermissionSet permissionSet) {
        return this.value.get() || this.origin.check(permissionSet);
    }

    @Override
    public MapCodec<BooleanPermissionCheck> codec() {
        return CODEC;
    }
}
