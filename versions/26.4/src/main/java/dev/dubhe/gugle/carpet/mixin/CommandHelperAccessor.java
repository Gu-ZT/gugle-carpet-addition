package dev.dubhe.gugle.carpet.mixin;

import carpet.utils.CommandHelper;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CommandHelper.class)
public interface CommandHelperAccessor {
    @Invoker(remap = false)
    static boolean invokeCanUseCommand(PermissionSet permissions, Object commandLevel) {
        throw new AssertionError();
    }
}
