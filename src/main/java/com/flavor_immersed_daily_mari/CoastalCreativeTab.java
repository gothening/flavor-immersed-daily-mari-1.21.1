package com.flavor_immersed_daily_mari;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashSet;

final class CoastalCreativeTab {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Mari.ID);
    static final java.util.function.Supplier<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.flavor_immersed_daily_mari.main"))
            .icon(() -> new ItemStack(BuiltInRegistries.ITEM.get(Mari.id("raw_giant_tiger_prawn"))))
            .displayItems((parameters, output) -> {
                if (ForagingBook.enabled()) output.accept(ForagingBook.book.get());
                output.accept(Mari.FROZEN_TILAPIA.get());
                output.accept(ReefBlock.ROCK.get());
                output.accept(ReefBlock.CAVE.get());
                output.accept(SeaweedSand.SAND.get());
                output.accept(SeaweedSand.DIRT.get());
                output.accept(SeaweedSand.GRAVEL.get());
                output.accept(SeaweedSand.STONE.get());
                output.accept(SeaweedSand.HOLE.get());
                var seen = new HashSet<ResourceLocation>();
                for (var row : CoastalGuide.defaults()) {
                    if (!row.get("tab").getAsBoolean()) continue;
                    var id = ResourceLocation.tryParse(row.get("item").getAsString());
                    if (id == null || !seen.add(id)) continue;
                    var item = BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR);
                    if (item != Items.AIR) output.accept(item);
                }
            }).build());

    static void register(IEventBus bus) {
        TABS.addAlias(Mari.legacy("main"), Mari.id("main"));
        TABS.register(bus);
    }
}
