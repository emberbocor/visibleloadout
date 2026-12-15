package io.github.emberbocor.visibleloadout;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class Admin {
    private Admin() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var root = Commands.literal(VisibleLoadout.MODID).requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));
        for (String action : new String[]{"inspect", "return", "clear"}) {
            root.then(Commands.literal(action).then(Commands.argument("player", EntityArgument.player())
                    .executes(context -> run(context.getSource(), EntityArgument.getPlayer(context, "player"), action))));
        }
        dispatcher.register(root);
    }

    private static int run(CommandSourceStack source, ServerPlayer target, String action) {
        Loadout data = Loadout.of(target);
        if (action.equals("inspect")) {
            for (Gear gear : Gear.values()) {
                ItemStack stack = data.get(gear.ordinal());
                Component name = data.locked(gear.ordinal()) ? Component.translatable("visibleloadout.unresolved")
                        : stack.isEmpty() ? Component.translatable("visibleloadout.empty") : stack.getDisplayName();
                source.sendSuccess(() -> Component.translatable("visibleloadout.slot." + gear.key).append(": ").append(name), false);
            }
            return 1;
        }

        InventoryPlan plan = new InventoryPlan(target.getInventory());
        int count = 0;
        for (int i = 0; i < Loadout.SIZE; i++) {
            if (data.locked(i)) {
                source.sendFailure(Component.translatable("visibleloadout.locked"));
                return 0;
            }
            ItemStack stack = data.get(i);
            if (action.equals("return") && !plan.insert(stack, -1)) {
                source.sendFailure(Component.translatable("visibleloadout.return_failed", target.getDisplayName()));
                return 0;
            }
            count += stack.getCount();
        }
        if (action.equals("return")) plan.commit(target);
        for (int i = 0; i < Loadout.SIZE; i++) data.set(i, ItemStack.EMPTY);
        Transactions.syncInventory(target);
        data.sync(target);
        ((Loadout.Saver) source.getServer().getPlayerList()).visibleloadout$savePlayer(target);
        int total = count;
        source.sendSuccess(() -> Component.translatable("visibleloadout." + action, total, target.getDisplayName()), true);
        return total;
    }
}
