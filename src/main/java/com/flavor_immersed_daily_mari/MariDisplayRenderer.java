package com.flavor_immersed_daily_mari;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Reuses each entity's real renderer, geometry and UV without adding it to the world. */
@EventBusSubscriber(modid = Mari.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
final class MariDisplayRenderer implements BlockEntityRenderer<MariDisplays.SpecimenEntity> {
    private final BlockEntityRendererProvider.Context context;
    private final java.util.Map<net.minecraft.resources.ResourceLocation, Entity> previews = new java.util.HashMap<>();
    private net.minecraft.world.level.Level previewLevel;
    MariDisplayRenderer(BlockEntityRendererProvider.Context context) { this.context = context; }
    @SubscribeEvent static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MariDisplays.SPECIMEN_TYPE.get(), MariDisplayRenderer::new);
    }
    @Override @SuppressWarnings({"unchecked", "rawtypes"})
    public void render(MariDisplays.SpecimenEntity block, float partialTicks, PoseStack poses, MultiBufferSource buffers, int light, int overlay) {
        if (!(block.getBlockState().getBlock() instanceof MariDisplays.SpecimenBlock specimen) || block.getLevel() == null) return;
        if (previewLevel != block.getLevel()) { previews.clear(); previewLevel = block.getLevel(); }
        Entity preview = previews.computeIfAbsent(specimen.entityId, id -> BuiltInRegistries.ENTITY_TYPE.get(id).create(previewLevel));
        if (preview == null) return;
        preview.tickCount = 0; // Fixed natural rest pose; never tick, spawn, breed or run AI.
        poses.pushPose();
        poses.translate(.5, 0, .5);
        poses.mulPose(Axis.YP.rotationDegrees(-block.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()));
        net.minecraft.client.renderer.entity.EntityRenderer renderer = context.getEntityRenderer().getRenderer(preview);
        renderer.render(preview, 0, 0, poses, buffers, light);
        poses.popPose();
    }
}
