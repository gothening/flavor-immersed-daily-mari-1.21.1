package com.flavor_immersed_daily_mari;

import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

final class ForagingBook extends Item {
    static Supplier<Item> book;
    private static final String GIVEN = Mari.ID + "_guide_received";

    private ForagingBook() { super(new Properties().stacksTo(1)); }

    static boolean enabled() { return ModList.get().isLoaded("patchouli"); }

    static void register(DeferredRegister.Items items) {
        book = items.register("coastal_guide", ForagingBook::new);
        if (enabled()) {
            NeoForge.EVENT_BUS.addListener(ForagingBook::login);
            NeoForge.EVENT_BUS.addListener(ForagingBook::retry);
        }
    }

    private static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        deliver(player);
    }

    private static void retry(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 100 == 0
                && player.isAlive() && player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(GIVEN+"_waiting"))
            deliver(player);
    }

    private static void deliver(ServerPlayer player) {
        if (!CoastalSettings.giveCoastalGuide.get()) return;
        var data = player.getPersistentData();
        var persistent = data.getCompound(Player.PERSISTED_NBT_TAG);
        if (persistent.getBoolean(GIVEN)) return;
        var stack = new ItemStack(book.get());
        if (!player.getInventory().add(stack)) {
            persistent.putBoolean(GIVEN+"_waiting",true);
            data.put(Player.PERSISTED_NBT_TAG,persistent);
            return;
        }
        persistent.remove(GIVEN+"_waiting");
        persistent.putBoolean(GIVEN, true);
        data.put(Player.PERSISTED_NBT_TAG, persistent);
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!enabled()) return InteractionResultHolder.pass(stack);
        if (player instanceof ServerPlayer server) Reader.open(server);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static final class Reader {
        static void open(ServerPlayer player) {
            vazkii.patchouli.api.PatchouliAPI.get().openBookGUI(player, Mari.id("coastal_guide"));
        }
    }
}
