package com.flavor_immersed_daily_mari;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.FoodProperties;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Supplier;

@Mod(Mari.ID)
public final class Mari {
    public static final String ID = "flavor_immersed_daily_mari";
    // Official NeoForge aliases resolve old registry keys without registering duplicate objects.
    static final String LEGACY_ID = "fid_coastal_life";
    static final String ARGO = "flavor_immersed_daily_argo";
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);

    static final Supplier<Item> FROZEN_TILAPIA = ITEMS.register("frozen_tilapia", FrozenTilapia::new);
    static final Supplier<Item> NET = ITEMS.registerSimpleItem("coastal_net", new Item.Properties().durability(96));
    static final Supplier<Item> HARD_CLAM = ITEMS.registerSimpleItem("raw_asiatic_hard_clam",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build()));
    static final Shellfish CLAM = shellfish("manila_clam", true, 0.42F, 0.21F);
    static final Shellfish RAZOR_CLAM = shellfish("bamboo_razor_clam", true, 0.42F, 0.17F);
    static final Shellfish ABALONE = shellfish("pacific_abalone", false, 0.45F, 0.21F);
    static final Shellfish SCALLOP = shellfish("fida_scallop", false, 0.47F, 0.23F);
    static final Shellfish OYSTER = shellfish("fida_oyster", false, 0.48F, 0.27F);
    static final List<Shellfish> SHELLFISH = new ArrayList<>(List.of(CLAM, RAZOR_CLAM, ABALONE, SCALLOP, OYSTER));
    static final List<Mobile> MOBILE = new ArrayList<>();
    private static final List<Supplier<Item>> RAW_MATERIALS = new ArrayList<>(List.of(HARD_CLAM));
    private static final List<Supplier<Item>> SPECIMENS = new ArrayList<>();

    static {
        StaticSeafood.register();
        MobileSeafood.register();
        GeneratedContent.registerSpecies();
        CoastalCuisine.register(ITEMS);
        for (var entry : GeneratedContent.OTHER) {
            ITEMS.register(entry.id(), () -> {
                if (!entry.kind().equals("tool")) return MariDisplays.item(entry.id(), MariFoods.material(entry.id()));
                var properties = new Item.Properties().durability(entry.durability());
                return entry.role().equals("tongs") ? new CoastalTongsItem(properties) : new Item(properties);
            });
        }
        MariSpawnEggs.register(ITEMS);
    }

    record Shellfish(String path, boolean buried, Supplier<EntityType<CoastalShellfish>> type) {}
    record Mobile(String path, boolean sideways, float speed, double health,
                  Supplier<EntityType<CoastalMobileSeafood>> type) {}

    static void registerStatic(String path, String localItem, boolean buried, float width, float height) {
        SHELLFISH.add(shellfish(path, buried, width, height));
        registerMaterial(localItem);
    }

    static void registerMobile(String path, String localItem, EntityType.EntityFactory<CoastalMobileSeafood> factory,
                               boolean sideways, float width, float height, float speed, double health) {
        var type = ENTITIES.register(path, () -> EntityType.Builder.of(factory, MobCategory.WATER_AMBIENT)
                .sized(width, height).clientTrackingRange(5).build(id(path).toString()));
        MOBILE.add(new Mobile(path, sideways, speed, health, type));
        registerMaterial(localItem);
    }

    private static void registerMaterial(String localItem) {
        if (localItem == null) return;
        var collection = localItem.startsWith("specimen_") ? SPECIMENS : RAW_MATERIALS;
        collection.add(ITEMS.register(localItem, () -> MariDisplays.item(localItem, MariFoods.material(localItem))));
    }

    private static Shellfish shellfish(String path, boolean buried, float width, float height) {
        return new Shellfish(path, buried, ENTITIES.register(path,
                () -> EntityType.Builder.of(CoastalShellfish::new, MobCategory.WATER_AMBIENT)
                        .sized(width, height).clientTrackingRange(5).build(id(path).toString())));
    }

    static final CoastalSpecies SPECIES = new CoastalSpecies();

    public Mari(IEventBus modBus, ModContainer container) {
        ShorePlants.register(modBus, ITEMS);
        MariDisplays.register(modBus);
        SeaweedSand.register(modBus, ITEMS);
        SpawnClamBalance.register(modBus);
        ReefBlock.register(modBus, ITEMS);
        container.registerConfig(ModConfig.Type.SERVER, CoastalSettings.SPEC);
        ForagingBook.register(ITEMS);
        container.registerConfig(ModConfig.Type.CLIENT, SurfOptions.SPEC);
        NeoForge.EVENT_BUS.addListener(Reefs::hurt);
        NeoForge.EVENT_BUS.addListener(Reefs::tick);
        NeoForge.EVENT_BUS.addListener(Reefs::leave);
        NeoForge.EVENT_BUS.addListener(Reefs::retry);
        NeoForge.EVENT_BUS.addListener(Burrows::loaded);
        NeoForge.EVENT_BUS.addListener(Burrows::retry);
        NeoForge.EVENT_BUS.addListener(Burrows::rejectDuplicate);
        ITEMS.getEntries().forEach(entry -> ITEMS.addAlias(legacy(entry.getId().getPath()), entry.getId()));
        ENTITIES.getEntries().forEach(entry -> ENTITIES.addAlias(legacy(entry.getId().getPath()), entry.getId()));
        ITEMS.addAlias(ResourceLocation.parse("himeko_adventure:frozen_tilapia"), id("frozen_tilapia"));
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        modBus.addListener(this::attributes);
        CoastalCreativeTab.register(modBus);
        NeoForge.EVENT_BUS.addListener(ShoalWorldgen::load);
        NeoForge.EVENT_BUS.addListener(ShoalWorldgen::reload);
        NeoForge.EVENT_BUS.addListener(ShoalWorldgen::unload);
        NeoForge.EVENT_BUS.addListener(ShoalWorldgen::spawns);
        NeoForge.EVENT_BUS.addListener(ShoalWorldgen::finalizeSpawn);
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(SPECIES));
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(CoastalGuide.INSTANCE));
        NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> {
            try {
                var rows = CoastalGuide.INSTANCE.build(event.getPlayerList().getServer());
                var packet = new CoastalGuideSync(rows.values().stream().map(Object::toString).toList());
                event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, packet));
            } catch (RuntimeException error) {
                com.mojang.logging.LogUtils.getLogger().error("Failed to sync Mari coastal guide", error);
            }
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, CollectionEvents::onEntityInteractSpecific);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, CollectionEvents::onTongsInteract);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, CollectionEvents::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, CoastalSpawning::onNaturalJoin);
        NeoForge.EVENT_BUS.addListener(CoastalTongsItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(ArgoSpawning::tick);
        NeoForge.EVENT_BUS.addListener(CoastalSpawning::onLevelTick);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        SHELLFISH.forEach(shell -> event.put(shell.type().get(), Mob.createMobAttributes().build()));
        MOBILE.forEach(mobile -> event.put(mobile.type().get(), Mob.createMobAttributes()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, mobile.health())
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, mobile.speed())
                .build()));
    }

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    static ResourceLocation legacy(String path) {
        return ResourceLocation.fromNamespaceAndPath(LEGACY_ID, path);
    }

    static ResourceLocation argo(String path) {
        return ResourceLocation.fromNamespaceAndPath(ARGO, path);
    }

}
