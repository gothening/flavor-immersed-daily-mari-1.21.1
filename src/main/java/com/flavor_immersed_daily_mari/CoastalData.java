package com.flavor_immersed_daily_mari;

import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import static com.flavor_immersed_daily_mari.CoastalEcology.Region.*;

@EventBusSubscriber(modid = Mari.ID, bus = EventBusSubscriber.Bus.MOD)
final class CoastalData {
    @SubscribeEvent
    static void gather(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        generator.addProvider(event.includeServer(), new BlockTagsProvider(
                output, event.getLookupProvider(), Mari.ID, event.getExistingFileHelper()) {
            @Override protected void addTags(net.minecraft.core.HolderLookup.Provider lookup) {
                tag(CoastalEcology.SAND).add(Blocks.SAND, Blocks.RED_SAND, SeaweedSand.SAND.get(), SeaweedSand.HOLE.get())
                        .addOptional(ResourceLocation.fromNamespaceAndPath("spawn", "algal_sand"))
                        .addOptionalTag(TagKey.create(Registries.BLOCK, ResourceLocation.parse("c:sands")));
                tag(CoastalEcology.MUD).add(Blocks.MUD);
                tag(CoastalEcology.ROCK).add(Blocks.STONE, Blocks.ANDESITE, Blocks.GRAVEL, Blocks.COBBLESTONE,
                                SeaweedSand.GRAVEL.get(), SeaweedSand.STONE.get())
                        .addOptionalTag(TagKey.create(Registries.BLOCK, ResourceLocation.parse("c:stones")));
                tag(CoastalEcology.blockTag(Mari.id("substrate/reef")))
                        .add(Blocks.TUBE_CORAL_BLOCK, Blocks.BRAIN_CORAL_BLOCK, Blocks.BUBBLE_CORAL_BLOCK,
                                Blocks.FIRE_CORAL_BLOCK, Blocks.HORN_CORAL_BLOCK, Blocks.DEAD_TUBE_CORAL_BLOCK,
                                Blocks.DEAD_BRAIN_CORAL_BLOCK, Blocks.DEAD_BUBBLE_CORAL_BLOCK,
                                Blocks.DEAD_FIRE_CORAL_BLOCK, Blocks.DEAD_HORN_CORAL_BLOCK);
                tag(CoastalEcology.blockTag(Mari.id("clam_substrate"))).add(Blocks.SAND, Blocks.RED_SAND, Blocks.MUD);
            }
        });
        generator.addProvider(event.includeServer(), new BiomeTagsProvider(
                output, event.getLookupProvider(), Mari.ID, event.getExistingFileHelper()) {
            @Override protected void addTags(net.minecraft.core.HolderLookup.Provider lookup) {
                tag(SANDY_SHORE.biomes).addTag(BiomeTags.IS_BEACH).addTag(BiomeTags.IS_OCEAN);
                tag(ROCKY_SHORE.biomes).add(Biomes.STONY_SHORE);
                tag(WARM_OCEAN.biomes).add(Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN);
                tag(COLD_OCEAN.biomes).add(Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN,
                        Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN);
                tag(MANGROVE_MUDFLAT.biomes).add(Biomes.MANGROVE_SWAMP);
                tag(ESTUARY.biomes).addTag(BiomeTags.IS_RIVER).addTag(MANGROVE_MUDFLAT.biomes);
                tag(CoastalEcology.biomeTag(Mari.id("cold_or_rocky_coast")))
                        .add(Biomes.STONY_SHORE, Biomes.COLD_OCEAN, Biomes.DEEP_COLD_OCEAN,
                                Biomes.FROZEN_OCEAN, Biomes.DEEP_FROZEN_OCEAN);
            }
        });
    }
}
