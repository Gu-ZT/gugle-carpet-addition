package dev.dubhe.gugle.carpet.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.dubhe.gugle.carpet.GcaSetting;
import dev.dubhe.gugle.carpet.entry.PlayerGameProfileCache;
import dev.dubhe.gugle.carpet.tools.ModCommands;
import dev.dubhe.gugle.carpet.util.CommandUtil;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

public class SopCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            ModCommands.root(dispatcher, "sop")
                .requires(CommandUtil.commandPermission(() -> GcaSetting.commandSop))
                .executes(SopCommand::sop)
        );
    }

    public static int sop(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        if (!source.isPlayer()) return 0;
        PlayerList playerList = source.getServer().getPlayerList();
        ServerPlayer player = source.getPlayer();
        if (player == null) return 0;
        PlayerGameProfileCache info = PlayerGameProfileCache.of(player);
        if (!playerList.isOp(info.profile())) {
            playerList.op(info.profile());
            source.sendSuccess(() -> Component.translatable("commands.op.success", info.name()), true);
        }
        return Command.SINGLE_SUCCESS;
    }
}
