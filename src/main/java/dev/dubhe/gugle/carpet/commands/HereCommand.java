package dev.dubhe.gugle.carpet.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.dubhe.gugle.carpet.GcaSetting;
import dev.dubhe.gugle.carpet.GcaValidators;
import dev.dubhe.gugle.carpet.tools.ModCommands;
import dev.dubhe.gugle.carpet.util.CommandUtil;
import dev.dubhe.gugle.carpet.util.PosUtil;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class HereCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        if (GcaValidators.CARPET_AMS_ADDITION) {
            return;
        }
        dispatcher.register(
            ModCommands.root(dispatcher, "here")
                .requires(CommandUtil.commandPermission(() -> GcaSetting.commandHere))
                .executes(HereCommand::execute)
        );
    }

    public static int execute(CommandContext<CommandSourceStack> context) {
        MinecraftServer server = context.getSource().getServer();
        CommandSourceStack source = context.getSource();
        if (!source.isPlayer()) return 0;
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        for (MutableComponent component : PosUtil.playerPos(player)) {
            server.getPlayerList().broadcastSystemMessage(component, false);
        }
        return Command.SINGLE_SUCCESS;
    }
}
