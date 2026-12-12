package dev.dubhe.gugle.carpet.mixin;

import dev.dubhe.gugle.carpet.permission_check.ConfigPermissionCheck;
import dev.dubhe.gugle.carpet.permission_check.PlayerParseContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSetSupplier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(PermissionProviderCheck.class)
public class PermissionProviderCheckMixin {
    @Shadow @Final private PermissionCheck test;

    @Inject(method = "test(Lnet/minecraft/server/permissions/PermissionSetSupplier;)Z", at = @At("HEAD"), cancellable = true)
    private void checkConfigPermission(PermissionSetSupplier source, CallbackInfoReturnable<Boolean> cir) {
        if (!(this.test instanceof ConfigPermissionCheck check)) return;

        UUID uuid = switch (source) {
            case PlayerParseContext context -> context.uuid();
            case CommandSourceStack stack when stack.getEntity() instanceof ServerPlayer player -> player.getUUID();
            case SuggestionContext context when context.entity() instanceof ServerPlayer player -> player.getUUID();
            case ServerPlayer player -> player.getUUID();
            default -> null;
        };
        cir.setReturnValue(check.checkcheck(source.permissions(), uuid));
    }
}
