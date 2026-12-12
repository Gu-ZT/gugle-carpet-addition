package dev.dubhe.gugle.carpet.mixin;

import carpet.utils.CommandHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.dubhe.gugle.carpet.GcaSetting;
import dev.dubhe.gugle.carpet.permission_check.VanillablePermissionCheck;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.commands.SeedCommand;
import net.minecraft.server.permissions.PermissionProviderCheck;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(SeedCommand.class)
public class SeedCommandMixin {
    @WrapOperation(method = "register", at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;requires(Ljava/util/function/Predicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;", remap = false))
    private static ArgumentBuilder modify(LiteralArgumentBuilder instance, Predicate<CommandSourceStack> predicate, Operation<ArgumentBuilder> original) {
        if (predicate instanceof PermissionProviderCheck<?> check) {
            VanillablePermissionCheck permissionCheck = new VanillablePermissionCheck(() -> GcaSetting.commandSeed, check.test());
            return original.call(instance, Commands.hasPermission(permissionCheck));
        }

        Predicate<CommandSourceStack> permissionCheck = stack -> "vanilla".equals(GcaSetting.commandSeed) ?
            predicate.test(stack) : CommandHelper.canUseCommand(stack, GcaSetting.commandSeed);
        return original.call(instance, permissionCheck);
    }
}
