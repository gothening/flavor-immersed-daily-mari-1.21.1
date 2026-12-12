package com.flavor_immersed_daily_mari;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Append only; never replace upstream food, lore, weight or JEI information. */
@EventBusSubscriber(modid = Mari.ID, value = Dist.CLIENT)
final class CoastalItemTooltips {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void tooltip(ItemTooltipEvent event) {
        var row = CoastalGuide.clientRows.get(BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()));
        if (row == null) return; // Search trees can request tooltips before a player or server exists.
        for (String field : java.util.List.of("obtaining", "habitat", "usage")) {
            if (!row.has(field)) continue;
            String label = Component.translatable("guide.flavor_immersed_daily_mari.field." + field).getString();
            var text = Component.translatable("guide.flavor_immersed_daily_mari.line", Component.literal(label), CoastalGuide.component(row.get(field)));
            if (event.getToolTip().stream().anyMatch(existing -> existing.getString().equals(text.getString())
                    || existing.getString().startsWith(label + "：") || existing.getString().startsWith(label + ":"))) continue;
            if (field.equals("habitat")) text.withStyle(style -> style.withColor(TextColor.fromRgb(0x89A684)));
            else text.withStyle(ChatFormatting.GRAY);
            event.getToolTip().add(text);
        }
    }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        CoastalGuide.clientRows = java.util.Map.of();
    }
}
