package com.flavor_immersed_daily_mari;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Mari.ID)
@PrefixGameTestTemplate(false)
public class ShellPhysicsGameTests {
    @GameTest(template = "shore")
    public static void eggDropAndSupportRemoval(GameTestHelper test) {
        settle(test, false, false);
    }

    @GameTest(template = "shore")
    public static void legacyWaterAndDryLand(GameTestHelper test) {
        settle(test, true, false);
    }

    @GameTest(template = "shore")
    public static void stairContact(GameTestHelper test) {
        settle(test, false, true);
    }

    private static void settle(GameTestHelper test, boolean wet, boolean stairs) {
        var base = new BlockPos(2, 2, 2);
        test.setBlock(base.below(), Blocks.STONE);
        test.setBlock(base, stairs ? Blocks.STONE_STAIRS : Blocks.STONE_SLAB);
        for (int y = 1; y <= 4; y++) test.setBlock(base.above(y), wet ? Blocks.WATER : Blocks.AIR);
        var level = test.getLevel();
        var shells = Mari.SHELLFISH.stream().map(entry -> {
            var reason = wet ? MobSpawnType.NATURAL : MobSpawnType.SPAWN_EGG;
            var shell = entry.type().get().create(level, null, test.absolutePos(base.above(3)), reason, false, false);
            if (wet) {
                shell.natural();
                var tag = shell.saveWithoutId(new CompoundTag());
                tag.remove("MariShellPhysics");
                tag.putBoolean("NoGravity", true);
                shell.load(tag);
            }
            test.assertTrue(level.addFreshEntity(shell), entry.path());
            return shell;
        }).toList();
        double floor = test.absolutePos(base).getY();
        test.runAfterDelay(25, () -> {
            for (var shell : shells) check(test, shell, floor + (stairs ? 1 : 0.5));
            for (int y = 4; y >= 0; y--) test.setBlock(base.above(y), Blocks.AIR);
        });
        test.runAfterDelay(45, () -> {
            for (var shell : shells) check(test, shell, floor);
            test.succeed();
        });
    }

    private static void check(GameTestHelper test, CoastalShellfish shell, double y) {
        test.assertTrue(shell.isAlive() && shell.onGround() && Math.abs(shell.getBoundingBox().minY - y) < 0.001,
                "Expected contact at " + y + " for " + shell);
    }
}
