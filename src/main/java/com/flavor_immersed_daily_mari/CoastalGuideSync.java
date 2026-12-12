package com.flavor_immersed_daily_mari;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** Login and /reload share the same server-derived guide snapshot. */
@EventBusSubscriber(modid = Mari.ID, bus = EventBusSubscriber.Bus.MOD)
record CoastalGuideSync(List<String> rows) implements CustomPacketPayload {
    static final Type<CoastalGuideSync> TYPE = new Type<>(Mari.id("item_guide"));
    static final StreamCodec<ByteBuf, CoastalGuideSync> CODEC = StreamCodec.composite(
            ByteBufCodecs.<ByteBuf, String, List<String>>collection(ArrayList::new, ByteBufCodecs.STRING_UTF8),
            CoastalGuideSync::rows, CoastalGuideSync::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    @SubscribeEvent static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> {
            var loaded = new HashMap<ResourceLocation, JsonObject>();
            for (String text : payload.rows()) {
                var row = JsonParser.parseString(text).getAsJsonObject();
                var id = ResourceLocation.tryParse(row.get("item").getAsString());
                if (id != null) loaded.put(id, row);
            }
            CoastalGuide.clientRows = java.util.Map.copyOf(loaded);
        });
    }
}
