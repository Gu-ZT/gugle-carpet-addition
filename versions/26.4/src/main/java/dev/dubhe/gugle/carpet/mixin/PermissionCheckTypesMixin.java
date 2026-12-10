package dev.dubhe.gugle.carpet.mixin;

import com.mojang.serialization.MapCodec;
import dev.dubhe.gugle.carpet.GcaExtension;
import dev.dubhe.gugle.carpet.permission_check.BooleanPermissionCheck;
import dev.dubhe.gugle.carpet.permission_check.ConfigPermissionCheck;
import dev.dubhe.gugle.carpet.permission_check.VanillablePermissionCheck;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionCheckTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PermissionCheckTypes.class)
public class PermissionCheckTypesMixin {
    @Inject(method = "bootstrap", at = @At("RETURN"))
    private static void registerGCAChecks(WritableRegistry<MapCodec<? extends PermissionCheck>> registry, CallbackInfo ci) {
        Registry.register(registry, GcaExtension.id("vanillable_command_permission"), VanillablePermissionCheck.CODEC);
        Registry.register(registry, GcaExtension.id("config_command_permission"), ConfigPermissionCheck.CODEC);
        Registry.register(registry, GcaExtension.id("boolean_command_permission"), BooleanPermissionCheck.CODEC);
    }
}
