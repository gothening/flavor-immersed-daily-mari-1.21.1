package com.flavor_immersed_daily_mari;

import com.google.gson.Gson;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@EventBusSubscriber(modid = Mari.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class CoastalClient {
    @SubscribeEvent
    static void itemProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var entry : GeneratedContent.OTHER) {
                if (!entry.role().equals("tongs")) continue;
                var item = BuiltInRegistries.ITEM.get(Mari.id(entry.id()));
                ItemProperties.register(item, Mari.id("tongs_open"),
                        (stack, level, user, seed) -> user instanceof Player player
                                && player.getCooldowns().getCooldownPercent(item, 0F) > 0.3F ? 1F : 0F);
            }
        });
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (var shell : Mari.SHELLFISH) {
            event.registerLayerDefinition(layer(shell), () -> {
                if (shell != Mari.CLAM && shell != Mari.RAZOR_CLAM
                        && shell != Mari.ABALONE && shell != Mari.SCALLOP && shell != Mari.OYSTER) {
                    return staticSeafoodLayer(shell.path());
                }
                MeshDefinition mesh = new MeshDefinition();
                mesh.getRoot().addOrReplaceChild("shell", shellShape(shell.path()),
                        PartPose.offset(0, shell.buried() ? 24.5F : 24, 0));
                return LayerDefinition.create(mesh, 32, 16);
            });
        }
        for (var mobile : Mari.MOBILE) {
            event.registerLayerDefinition(layer(mobile.path()), () -> bake(readDesign(mobile.path())));
        }
    }

    private static LayerDefinition staticSeafoodLayer(String name) {
        return bake(readDesign(name));
    }

    private static ModelDesign readDesign(String name) {
        String path = "/assets/" + Mari.ID + "/models/entity/" + name + ".json";
        try (var reader = new InputStreamReader(Objects.requireNonNull(
                CoastalClient.class.getResourceAsStream(path), path), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, ModelDesign.class);
        } catch (java.io.IOException error) {
            throw new java.io.UncheckedIOException(path, error);
        }
    }

    private static LayerDefinition bake(ModelDesign model) {
        var mesh = new MeshDefinition();
        int index = 0;
        for (var part : model.parts()) {
            var box = CubeListBuilder.create().texOffs(part.u(), part.v())
                    .addBox(-part.width() / 2F, -part.height() / 2F, -part.depth() / 2F,
                            part.width(), part.height(), part.depth());
            mesh.getRoot().addOrReplaceChild("segment_" + index++, box,
                    PartPose.offsetAndRotation(part.x(), part.y() + 24, part.z(),
                            part.pitch(), part.yaw(), part.roll()));
        }
        return LayerDefinition.create(mesh, model.width(), model.height());
    }

    private record ModelDesign(int width, int height, Segment[] parts) {}

    private record Segment(int u, int v, float x, float y, float z, int width, int height, int depth,
                           float pitch, float yaw, float roll, int motion) {}

    private static CubeListBuilder shellShape(String path) {
        CubeListBuilder shape = CubeListBuilder.create();
        return switch (path) {
            case "manila_clam" -> shape.texOffs(0, 0).addBox(-3, -1, -2, 6, 1, 4)
                    .texOffs(0, 6).addBox(-2.5F, -2, -1.5F, 5, 1, 3)
                    .texOffs(0, 11).addBox(-1.5F, -3, -1, 3, 1, 2);
            case "bamboo_razor_clam" -> shape.texOffs(0, 0).addBox(-1.5F, -2, -3.5F, 3, 2, 7)
                    .texOffs(0, 9).addBox(-1, -3, -3, 2, 1, 6);
            case "pacific_abalone" -> shape.texOffs(0, 0).addBox(-3, -1, -2, 6, 1, 4)
                    .texOffs(0, 6).addBox(-3.5F, -2, -1.5F, 7, 1, 3)
                    .texOffs(0, 11).addBox(-2.5F, -3, -1, 5, 1, 2);
            case "fida_scallop" -> shape.texOffs(0, 0).addBox(-3.5F, -1, -2.5F, 7, 1, 3)
                    .texOffs(0, 5).addBox(-2.5F, -2, -2, 5, 1, 4)
                    .texOffs(0, 11).addBox(-1.5F, -3, 1, 3, 2, 2);
            case "fida_oyster" -> shape.texOffs(0, 0).addBox(-3, -2, -3, 6, 2, 5)
                    .texOffs(0, 7).addBox(-2, -3, -2, 5, 1, 5)
                    .texOffs(0, 13).addBox(-1, -4, 0, 3, 1, 2);
            default -> throw new IllegalArgumentException("Missing shellfish model: " + path);
        };
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var shell : Mari.SHELLFISH) {
            ResourceLocation texture = Mari.id("textures/entity/" + shell.path() + ".png");
            event.registerEntityRenderer(shell.type().get(), context -> new MobRenderer<CoastalShellfish, ShellModel>(
                    context, new ShellModel(context.bakeLayer(layer(shell))), 0.0F) {
                @Override public ResourceLocation getTextureLocation(CoastalShellfish entity) { return texture; }
            });
        }
        for (var mobile : Mari.MOBILE) {
            ResourceLocation texture = Mari.id("textures/entity/" + mobile.path() + ".png");
            event.registerEntityRenderer(mobile.type().get(), context -> new MobRenderer<CoastalMobileSeafood, MovingModel>(
                    context, new MovingModel(context.bakeLayer(layer(mobile.path())),
                    readDesign(mobile.path()), mobile.sideways()), 0.0F) {
                @Override public ResourceLocation getTextureLocation(CoastalMobileSeafood entity) { return texture; }
            });
        }
    }

    private static ModelLayerLocation layer(Mari.Shellfish shell) {
        return layer(shell.path());
    }

    private static ModelLayerLocation layer(String path) {
        return new ModelLayerLocation(Mari.id(path), "main");
    }

    private static final class MovingModel extends EntityModel<CoastalMobileSeafood> {
        private final ModelPart root;
        private final ModelPart[] parts;
        private final Segment[] design;
        private final boolean sideways;

        private MovingModel(ModelPart root, ModelDesign model, boolean sideways) {
            this.root = root;
            this.design = model.parts();
            this.sideways = sideways;
            parts = new ModelPart[design.length];
            for (int i = 0; i < parts.length; i++) parts[i] = root.getChild("segment_" + i);
        }

        @Override
        public void setupAnim(CoastalMobileSeafood entity, float walk, float amount, float age, float yaw, float pitch) {
            float movement = Mth.clamp(amount * 2.5F, 0F, 1F);
            float stride = Mth.sin(walk * 1.2F) * movement;
            root.yRot = sideways ? movement * Mth.HALF_PI : 0F;
            for (int i = 0; i < parts.length; i++) {
                var part = parts[i];
                part.resetPose();
                switch (design[i].motion()) {
                    case 1 -> part.zRot += stride * 0.14F;
                    case -1 -> part.zRot -= stride * 0.14F;
                    case 2 -> part.yRot += Mth.sin(walk * 0.9F - i * 0.28F) * movement * 0.19F;
                    case 3 -> part.xRot += Mth.sin(age * 0.12F + i * 0.5F) * 0.035F;
                }
            }
        }

        @Override
        public void renderToBuffer(PoseStack poses, VertexConsumer vertices, int light, int overlay, int color) {
            root.render(poses, vertices, light, overlay, color);
        }
    }

    private static final class ShellModel extends EntityModel<CoastalShellfish> {
        private final ModelPart root;
        private ShellModel(ModelPart root) { this.root = root; }

        @Override
        public void setupAnim(CoastalShellfish clam, float walk, float amplitude, float age, float yaw, float pitch) {}

        @Override
        public void renderToBuffer(PoseStack poses, VertexConsumer vertices, int light, int overlay, int color) {
            root.render(poses, vertices, light, overlay, color);
        }
    }
}
