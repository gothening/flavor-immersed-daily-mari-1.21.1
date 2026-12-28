package com.flavor_immersed_daily_mari;

import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.*;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

@GameTestHolder(Mari.ID)
@PrefixGameTestTemplate(false)
public final class MariContentGameTests {
    static net.minecraft.server.level.ServerPlayer player(GameTestHelper test) {
        var player=FakePlayerFactory.get(test.getLevel(),new GameProfile(UUID.randomUUID(),"MariContentTest"));
        if(player.connection.getConnection().channel()==null)new EmbeddedChannel(player.connection.getConnection());
        player.setGameMode(GameType.SURVIVAL);return player;
    }

    @GameTest(template="shore",batch="mari_displays",timeoutTicks=150)
    public static void allSpecimensPlaceSaveRecover(GameTestHelper test) {
        var level=test.getLevel();var player=player(test);var pos=test.absolutePos(new BlockPos(3,2,3));
        int count=0;
        for(var entry:GeneratedContent.SPECIMENS.entrySet()) {
            var id=Mari.id(entry.getKey());var item=BuiltInRegistries.ITEM.get(id);var block=BuiltInRegistries.BLOCK.get(id);
            test.assertTrue(item instanceof BlockItem,"Not placeable specimen "+id);
            for(boolean water:List.of(false,true)) {
                level.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(pos,water?Blocks.WATER.defaultBlockState():Blocks.AIR.defaultBlockState());
                player.moveTo(pos.getX()+2.5,pos.getY(),pos.getZ()+.5,90,0);
                player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item,2));
                var hit=new BlockHitResult(Vec3.atCenterOf(pos.below()).add(0,.5,0),Direction.UP,pos.below(),false);
                test.assertTrue(item.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit)).consumesAction(),"Placement failed "+id);
                var state=level.getBlockState(pos);
                test.assertTrue(state.is(block)&&state.getValue(BlockStateProperties.WATERLOGGED)==water,"Water state wrong "+id);
                test.assertTrue(player.getMainHandItem().getCount()==1,"Placement did not consume one specimen");
                test.assertTrue(!state.getCollisionShape(level,pos).isEmpty(),"Empty specimen collision "+id);
                var be=level.getBlockEntity(pos);test.assertTrue(be!=null,"Missing specimen block entity");
                var saved=be.saveWithFullMetadata(level.registryAccess());
                var loaded=BlockEntity.loadStatic(pos,state,saved,level.registryAccess());
                test.assertTrue(loaded instanceof MariDisplays.SpecimenEntity,"Specimen save/load failed "+id);
                test.assertTrue(level.getEntitiesOfClass(Mob.class,new AABB(pos)).isEmpty(),"Decoration released a living mob");
                var drops=Block.getDrops(state,level,pos,be,player,ItemStack.EMPTY);
                test.assertTrue(drops.size()==1&&drops.getFirst().is(item)&&drops.getFirst().getCount()==1,"Incorrect specimen loot "+id);
                level.destroyBlock(pos,true);
                var entities=level.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(1));
                test.assertTrue(entities.stream().mapToInt(e->e.getItem().is(item)?e.getItem().getCount():0).sum()==1,"Wrong actual break payout "+id);
                test.assertTrue(!level.destroyBlock(pos,true),"Destroyed the same specimen twice");
                entities.forEach(ItemEntity::discard);
            }
            count++;
        }
        test.assertTrue(count==16,"All sixteen specimens required");test.succeed();
    }

    @GameTest(template="shore",batch="mari_eggs",timeoutTicks=150)
    public static void everyEggSpawnsItsRealEntity(GameTestHelper test) {
        var level=test.getLevel();var player=player(test);var pos=test.absolutePos(new BlockPos(3,2,3));int count=0;
        for(var id:BuiltInRegistries.ENTITY_TYPE.keySet().stream().filter(id->id.getNamespace().equals(Mari.ID)).sorted().toList()) {
            var item=BuiltInRegistries.ITEM.get(Mari.id(id.getPath()+"_spawn_egg"));
            test.assertTrue(item instanceof SpawnEggItem,"Not a real SpawnEggItem: "+id);
            var stack=new ItemStack(item,2);var egg=(SpawnEggItem)item;
            test.assertTrue(egg.getType(stack)==BuiltInRegistries.ENTITY_TYPE.get(id),"Egg points to wrong type "+id);
            for(boolean water:List.of(false,true)) {
                level.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(pos,water?Blocks.WATER.defaultBlockState():Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(pos.above(),water?Blocks.WATER.defaultBlockState():Blocks.AIR.defaultBlockState());
                player.setItemInHand(InteractionHand.MAIN_HAND,stack.copy());
                var hit=new BlockHitResult(Vec3.atCenterOf(pos.below()).add(0,.5,0),Direction.UP,pos.below(),false);
                test.assertTrue(egg.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit)).consumesAction(),"Egg use failed "+id);
                var mobs=level.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(2));
                test.assertTrue(mobs.size()==1&&mobs.getFirst().getType()==BuiltInRegistries.ENTITY_TYPE.get(id),"Actual egg spawn mismatch "+id);
                test.assertTrue(mobs.getFirst().getBoundingBox().minY>=pos.getY()-.01,"Egg buried entity in floor "+id);
                if(mobs.getFirst() instanceof CoastalShellfish)test.assertTrue(mobs.getFirst().isNoAi(),"Static egg gained AI");
                mobs.forEach(Mob::discard);
            }
            count++;
        }
        test.assertTrue(count==48,"Expected 48 local eggs");test.succeed();
    }

    @GameTest(template="shore",batch="mari_placed_food",timeoutTicks=150)
    public static void placedFoodConsumptionAndRecovery(GameTestHelper test) {
        var level=test.getLevel();var player=player(test);var pos=test.absolutePos(new BlockPos(3,2,3));
        test.assertTrue(GeneratedContent.PLACED_FOODS.size()==10 && GeneratedContent.SPECIMENS.size()==16,"RC display roster must be 10 dishes and 16 specimens");
        for(var name:GeneratedContent.PLACED_FOODS) {
            var item=BuiltInRegistries.ITEM.get(Mari.id(name));var block=BuiltInRegistries.BLOCK.get(Mari.id(name));
            level.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());level.setBlockAndUpdate(pos,block.defaultBlockState());
            var stack=new ItemStack(item);var food=stack.get(DataComponents.FOOD);test.assertTrue(food!=null,"Display lost food "+name);
            player.getInventory().clearContent();player.getFoodData().setFoodLevel(0);player.removeAllEffects();
            var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
            test.assertTrue(level.getBlockState(pos).useWithoutItem(level,player,hit).consumesAction(),"Placed eating failed "+name);
            test.assertTrue(level.getBlockState(pos).isAir()&&player.getFoodData().getFoodLevel()==food.nutrition(),"Placed food payout failed "+name);
            test.assertTrue(player.getInventory().countItem(Items.BOWL)==(food.usingConvertsTo().isPresent()?1:0),"Wrong placed container "+name);
            test.assertTrue(player.hasEffect(MobEffects.POISON)==name.equals("stir_fried_sea_anemone"),"Placed toxic effect mismatch "+name);
            test.assertTrue(!level.getBlockState(pos).useWithoutItem(level,player,hit).consumesAction(),"Consumed placed food twice "+name);
            level.setBlockAndUpdate(pos,block.defaultBlockState());level.destroyBlock(pos,true);
            var drops=level.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(1));
            test.assertTrue(drops.stream().mapToInt(e->e.getItem().is(item)?e.getItem().getCount():0).sum()==1,"Wrong placed dish recovery "+name);drops.forEach(ItemEntity::discard);
        }
        player.removeAllEffects();test.succeed();
    }

    @GameTest(template="shore",batch="mari_rc_nonplaceable")
    public static void sixFoodsStayEdibleWithoutPlacement(GameTestHelper test) {
        var level=test.getLevel();var player=player(test);var pos=test.absolutePos(new BlockPos(3,2,3));
        level.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());
        for(var name:List.of("sea_squirt_salad","stir_fried_sea_anemone","sea_anemone_tempura","sea_squirt_sashimi","steamed_barnacle","grilled_sea_urchin")) {
            var id=Mari.id(name);var item=BuiltInRegistries.ITEM.get(id);var stack=new ItemStack(item);
            test.assertTrue(!(item instanceof BlockItem)&&stack.has(DataComponents.FOOD)&&!BuiltInRegistries.BLOCK.containsKey(id),"RC food still placeable or not edible "+name);
            test.assertTrue(level.getRecipeManager().byKey(id).isPresent(),"RC food recipe missing "+name);
            player.setItemInHand(InteractionHand.MAIN_HAND,stack);
            var hit=new BlockHitResult(Vec3.atCenterOf(pos.below()).add(0,.5,0),Direction.UP,pos.below(),false);
            test.assertTrue(!item.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit)).consumesAction()&&level.getBlockState(pos).isAir(),"RC food placed a block "+name);
            var guide=CoastalGuide.INSTANCE.build(level.getServer()).get(id);
            test.assertTrue(guide!=null&&!guide.has("usage"),"RC food retains placement tooltip "+name);
        }
        test.succeed();
    }

    @GameTest(template="shore",batch="mari_food",timeoutTicks=150)
    public static void componentsConsumptionAndToxicSeparation(GameTestHelper test) throws Exception {
        var level=test.getLevel();var player=player(test);var effects=List.of(MobEffects.POISON,MobEffects.CONFUSION,MobEffects.BLINDNESS);
        var report=new JsonArray();int toxic=0;
        for(var entry:GeneratedContent.FOOD.entrySet()) {
            var stack=new ItemStack(BuiltInRegistries.ITEM.get(Mari.id(entry.getKey())));var p=entry.getValue();var food=stack.get(DataComponents.FOOD);
            test.assertTrue((food!=null)==p.edible(),"Edibility component mismatch "+entry.getKey());
            if(food==null)continue;
            test.assertTrue(food.nutrition()==p.nutrition()&&Math.abs(food.saturation()-p.nutrition()*p.saturation()*2)<.001,"Food stats changed "+entry.getKey());
            test.assertTrue(food.effects().size()==(p.toxic()?3:0),"Incorrect effect count "+entry.getKey());
            if(p.toxic()) {
                for(var expected:effects) {
                    var effect=food.effects().stream().filter(e->e.effect().getEffect().equals(expected)).findFirst().orElseThrow();
                    test.assertTrue(effect.probability()==1&&effect.effect().getAmplifier()==1&&effect.effect().getDuration()==300,"Wrong toxic component "+entry.getKey());
                }
                toxic++;
            }
            player.removeAllEffects();player.getFoodData().setFoodLevel(0);
            stack.copy().finishUsingItem(level,player);
            for(var effect:effects)test.assertTrue(player.hasEffect(effect)==p.toxic(),"Actual consumption effect mismatch "+entry.getKey());
            if(p.toxic())for(var effect:effects)test.assertTrue(player.getEffect(effect).getDuration()==300&&player.getEffect(effect).getAmplifier()==1,"Consumed effect duration/amplifier");
            var encoded=stack.save(level.registryAccess());var decoded=ItemStack.parse(level.registryAccess(),encoded).orElseThrow();
            test.assertTrue(ItemStack.isSameItemSameComponents(stack,decoded),"Food component codec mismatch");
            var row=new JsonObject();row.addProperty("item",Mari.id(entry.getKey()).toString());row.addProperty("toxic",p.toxic());row.addProperty("effects",food.effects().size());report.add(row);
        }
        test.assertTrue(toxic==3,"Two toxic raw specimens and one fixed toxic dish required");
        player.removeAllEffects();
        for(var holder:level.getRecipeManager().getRecipes()) {
            var output=holder.value().getResultItem(level.registryAccess());var food=output.get(DataComponents.FOOD);
            if(food==null||!food.effects().isEmpty())continue;
            for(var input:holder.value().getIngredients())for(var candidate:input.getItems()) {
                var source=candidate.get(DataComponents.FOOD);
                if(BuiltInRegistries.ITEM.getKey(candidate.getItem()).getNamespace().equals(Mari.ID))
                    test.assertTrue(source==null||source.effects().stream().noneMatch(e->effects.contains(e.effect().getEffect())),"Safe recipe accepts Mari toxic input: "+holder.id()+" / "+candidate);
            }
        }
        Files.writeString(Path.of("mari_food_component_audit.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report),StandardCharsets.UTF_8);
        test.succeed();
    }

    @GameTest(template="shore",batch="mari_new_cooking",timeoutTicks=150)
    @SuppressWarnings("unchecked")
    public static void allNewDishesUseRealCooking(GameTestHelper test) throws Exception {
        var level=test.getLevel();var pos=test.absolutePos(new BlockPos(3,2,3));
        level.setBlockAndUpdate(pos.below(),Blocks.MAGMA_BLOCK.defaultBlockState());
        var factory=Class.forName("com.fidtest.recipe.CookingRecipeInput").getConstructor(List.class);
        int count=0;
        for(var dish:GeneratedContent.DISHES) {
            var recipe=(Recipe<RecipeInput>)level.getRecipeManager().byKey(Mari.id(dish.id())).orElseThrow().value();
            var stacks=new ArrayList<ItemStack>();
            for(var ingredient:recipe.getIngredients()) {test.assertTrue(ingredient.getItems().length>0,"Empty new ingredient "+dish.id());stacks.add(ingredient.getItems()[0].copy());}
            boolean cooking=BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()).toString().equals("fidworkblock:cooking");
            var input=cooking?(RecipeInput)factory.newInstance(stacks):CoastalCuisineGameTests.craftingInput(stacks);
            test.assertTrue(recipe.matches(input,level),"New recipe does not match "+dish.id());
            var output=recipe.assemble(input,level.registryAccess());test.assertTrue(output.is(BuiltInRegistries.ITEM.get(Mari.id(dish.id()))),"New recipe result "+dish.id());
            if(cooking)CoastalCuisineGameTests.verifyAppliance(test,pos,(String)recipe.getClass().getMethod("getAppliance").invoke(recipe),stacks,output,(Integer)recipe.getClass().getMethod("getCookingTime").invoke(recipe));
            count++;
        }
        test.assertTrue(count==14,"Expected fourteen new dishes");test.succeed();
    }

    @GameTest(template="shore",batch="mari_dictionary",timeoutTicks=300)
    public static void allDictionarySpeciesResolve(GameTestHelper test) throws Exception {
        test.assertTrue(ModList.get().isLoaded("biologydictionary"),"Dictionary required in verification instance");
        var level=test.getLevel();var api=Class.forName("io.github.xienaoban.biologydictionary.api.EntityInfoApi");
        var managerClass=Class.forName("io.github.xienaoban.biologydictionary.core.EntitySpawnManager");
        var manager=managerClass.getConstructor(net.minecraft.core.RegistryAccess.class,net.minecraft.server.packs.resources.ResourceManager.class).newInstance(level.registryAccess(),level.getServer().getResourceManager());
        var report=new JsonArray();
        for(var entry:Mari.SPECIES.snapshot().byType().values()) {
            var found=(Optional<?>)api.getMethod("getEntityEntry",EntityType.class).invoke(null,entry.type());
            test.assertTrue(found.isPresent(),"Dictionary does not recognize "+entry.id());
            var biomes=(Set<?>)managerClass.getMethod("getSpawnBiomes",EntityType.class).invoke(manager,entry.type());
            test.assertTrue(!biomes.isEmpty(),"Dictionary habitat missing "+entry.id());
            var row=new JsonObject();row.addProperty("entity",entry.definition().entity().toString());row.addProperty("biomes",biomes.toString());report.add(row);
        }
        test.assertTrue(report.size()==55,"Expected 55 dictionary entities");
        Files.writeString(Path.of("mari_dictionary_audit.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report),StandardCharsets.UTF_8);test.succeed();
    }
}
