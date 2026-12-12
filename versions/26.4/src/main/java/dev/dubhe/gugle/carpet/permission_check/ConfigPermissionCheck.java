package dev.dubhe.gugle.carpet.permission_check;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.dubhe.gugle.carpet.config.GcaConfig;
import dev.dubhe.gugle.carpet.entry.NameBooleanInfo;
import dev.dubhe.gugle.carpet.mixin.CommandHelperAccessor;
import dev.dubhe.gugle.carpet.util.PermissionUtil;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionSet;

import javax.annotation.Nullable;
import java.util.UUID;
import java.util.function.Supplier;

public record ConfigPermissionCheck(Supplier<?> level, Supplier<GcaConfig<NameBooleanInfo>> permission) implements PermissionCheck {
    public static final MapCodec<ConfigPermissionCheck> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.STRING.fieldOf("level").forGetter(check -> check.level().get().toString()),
        Codec.STRING.fieldOf("permission").forGetter(ConfigPermissionCheck::permissionName)
    ).apply(instance, (level, permission) -> new ConfigPermissionCheck(
        () -> level, new ConfigReference(permission)
    )));

    private String permissionName() {
        if (this.permission instanceof ConfigReference reference) return reference.name;
        return this.permission.get().name();
    }

    @Override
    public boolean check(PermissionSet permissionSet) {
        return this.checkcheck(permissionSet, null);
    }

    public boolean checkcheck(PermissionSet permissionSet, @Nullable UUID uuid) {
        return CommandHelperAccessor.invokeCanUseCommand(permissionSet, this.level.get()) &&
            PermissionUtil.hasPermission(this.permission.get(), permissionSet, uuid);
    }

    @Override
    public MapCodec<ConfigPermissionCheck> codec() {
        return CODEC;
    }

    private static final class ConfigReference implements Supplier<GcaConfig<NameBooleanInfo>> {
        private final String name;
        private final Supplier<GcaConfig<NameBooleanInfo>> config;

        private ConfigReference(String name) {
            this.name = name;
            this.config = Suppliers.memoize(() -> GcaConfig.create(name, NameBooleanInfo.CODEC));
        }

        @Override
        public GcaConfig<NameBooleanInfo> get() {
            return this.config.get();
        }
    }
}
