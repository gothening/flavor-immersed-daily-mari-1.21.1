package com.fid_coastal_life;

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
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CoastalLife.ID);
    static final java.util.function.Supplier<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.fid_coastal_life.main"))
            .icon(() -> new ItemStack(BuiltInRegistries.ITEM.get(CoastalLife.id("raw_giant_tiger_prawn"))))
            .displayItems((parameters, output) -> {
                var seen = new HashSet<ResourceLocation>();
                for (var row : CoastalGuide.defaults()) {
                    if (!row.get("tab").getAsBoolean()) continue;
                    var id = ResourceLocation.tryParse(row.get("item").getAsString());
                    if (id == null || !seen.add(id)) continue;
                    var item = BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR);
                    if (item != Items.AIR) output.accept(item);
                }
            }).build());

    static void register(IEventBus bus) { TABS.register(bus); }
}
