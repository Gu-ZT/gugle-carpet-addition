package dev.dubhe.gugle.carpet.mixin;

import dev.dubhe.gugle.carpet.permission_check.PlayerParseContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParseContext.class)
public interface ParseContextMixin {
    @Inject(method = "of(Lnet/minecraft/commands/CommandSourceStack;)Lnet/minecraft/commands/ParseContext;", at = @At("RETURN"), cancellable = true)
    private static void attachSourcePlayer(CommandSourceStack source, CallbackInfoReturnable<ParseContext> cir) {
        ServerPlayer player = source.getPlayer();
        if (player != null) {
            cir.setReturnValue(new PlayerParseContext(cir.getReturnValue(), player.getUUID()));
        }
    }

    @Inject(method = "of(Lnet/minecraft/server/level/ServerPlayer;)Lnet/minecraft/commands/ParseContext;", at = @At("RETURN"), cancellable = true)
    private static void attachPlayer(ServerPlayer player, CallbackInfoReturnable<ParseContext> cir) {
        cir.setReturnValue(new PlayerParseContext(cir.getReturnValue(), player.getUUID()));
    }
}
