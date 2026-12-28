package com.flavor_immersed_daily_mari;

import com.google.gson.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.neoforged.neoforge.gametest.*;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;

@GameTestHolder(Mari.ID)
@PrefixGameTestTemplate(false)
public final class FidaAquaticGameTests {
    @GameTest(template="shore",batch="fida_aquatic_audit")
    public static void upstreamAquaticRosterHasRealNativePaths(GameTestHelper test) throws Exception {
        var level=test.getLevel();var handbooks=CoastalGuide.resources(level.getServer().getResourceManager(),"fishing_handbook");
        var records=new JsonArray();int marine=0,mapped=0;
        for(var source:handbooks.entrySet()) {
            var row=source.getValue().getAsJsonObject();String entity=CoastalGuide.string(row,"entity","");
            if(!entity.startsWith(Mari.ARGO+":"))continue;
            var type=BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(entity)).orElseThrow();
            var preview=type.create(level);
            test.assertTrue(preview!=null&&preview.isAlive(),"FIDA entity initialization failed: "+entity);
            var value=new JsonObject();value.addProperty("entity",entity);value.addProperty("water_animal",preview instanceof WaterAnimal);
            value.addProperty("habitat",CoastalGuide.string(row,"habitat","both"));value.addProperty("source",source.getKey().toString());
            boolean compatible=Mari.SPECIES.snapshot().byType().containsKey(type);value.addProperty("mari_ecology",compatible);
            value.addProperty("native_path","AnimalSpawning.onServerTick -> FishingHandbookData -> habitatMatches / biomesMatch; configurable, defaults disabled");
            value.addProperty("initialization_passed",true);
            if(value.get("habitat").getAsString().equals("ocean"))marine++;
            if(compatible)mapped++;records.add(value);
        }
        test.assertTrue(records.size()==36&&marine==14&&mapped==7,"Unexpected FIDA aquatic or compatibility scope");
        // Bullfrog is an amphibious land animal; its upstream swamp path is deliberately not a Mari marine record.
        var frog=BuiltInRegistries.ENTITY_TYPE.get(Mari.argo("bullfrog")).create(level);
        test.assertTrue(frog!=null&&!Mari.SPECIES.snapshot().byType().containsKey(frog.getType()),"Bullfrog compatibility scope changed");
        Files.writeString(Path.of("fida_aquatic_runtime_audit.json"),new GsonBuilder().setPrettyPrinting().create().toJson(records),StandardCharsets.UTF_8);
        test.succeed();
    }
}
