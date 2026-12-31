package dev.dubhe.gugle.carpet.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.dubhe.gugle.carpet.api.inject.IFakeResident;
import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IntegratedServer.class)
public class IntegratedServerMixin {
    @WrapOperation(
        method = "halt",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/server/IntegratedServer;executeBlocking(Ljava/lang/Runnable;)V"
        )
    )
    private void saveResident(IntegratedServer instance, Runnable runnable, Operation<Void> original) {
        original.call(instance, (Runnable) () -> {
            try {
                if (instance.isRunning() && !instance.isStopped()) {
                    ((IFakeResident) instance).saveGCAResidentOnShutdown();
                }
            } finally {
                runnable.run();
            }
        });
    }
}
