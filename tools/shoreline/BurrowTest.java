package com.flavor_immersed_daily_mari;

import java.io.*;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;

public final class BurrowTest {
    private static Burrows roundTrip(Burrows data) throws IOException {
        var bytes = new ByteArrayOutputStream();
        NbtIo.write(data.save(new CompoundTag(), null), new DataOutputStream(bytes));
        var root = NbtIo.read(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));
        return Burrows.load(root, null);
    }

    private static ListTag rows(Burrows data) {
        return data.save(new CompoundTag(), null).getList("occupants", Tag.TAG_COMPOUND);
    }

    private static void reefChecks() throws IOException {
        var eye=new net.minecraft.world.phys.Vec3(.5,.25,3);
        var end=new net.minecraft.world.phys.Vec3(.5,.25,0);
        var target=new net.minecraft.world.phys.AABB(.2,.0625,.44,.8,.44,1.04);
        double hit=eye.distanceToSqr(target.clip(eye,end).orElseThrow());
        assert Reefs.occludes(new net.minecraft.world.phys.AABB(0,0,1.5,1,1,2),eye,end,hit);
        assert !Reefs.occludes(new net.minecraft.world.phys.AABB(0,0,0,1,1,.2),eye,end,hit);
        assert target.clip(eye,eye.add(0,0,-1)).isEmpty();
        assert target.clip(eye,end.add(2,0,0)).isEmpty();
        int[] counts={1,2,2,3,3,3,6,1,4,4,4,6};
        int[] caves={0,0,0,0,0,1,2,1,2,1,2,1};
        var positions=new java.util.HashSet<String>();
        var root=new BlockPos(-17,62,15);
        for (var a:ReefLayout.PARTS) {
            if (a==null) continue;
            var p=root.offset(a.x(),a.y(),a.z());
            assert p.offset(-a.x(),-a.y(),-a.z()).equals(root);
            assert positions.add(a.group()+":"+p.asLong());
            counts[a.group()]--;
            if (!a.cave()) continue;
            caves[a.group()]--;
            for (double[] size:new double[][]{{.61,.379},{.67,.379},{.66,.24},{.50,.30}}) {
                double radius=8*size[0];
                for (int[] b:a.boxes()) assert b[3]<=8-radius || b[0]>=8+radius || b[4]<=1
                        || b[1]>=1+16*size[1] || b[5]<=.74*16-radius || b[2]>=.74*16+radius;
            }
        }
        for (int n:counts) assert n==0;
        for (int n:caves) assert n==0;
        assert Reefs.day(23999)==0 && Reefs.day(24000)==1 && Reefs.day(-1)==-1;
        assert Reefs.escapeUntil(30)==130 && Reefs.escapeUntil(50)==150;
        int chances=0;
        for (int i=0;i<100;i++) if (Reefs.chance(i)) chances++;
        assert chances==80;
        var row=new CompoundTag();
        assert Reefs.due(row,0) && !Reefs.due(row,0) && Reefs.due(row,5) && !Reefs.due(row,4);
        var id=UUID.randomUUID();
        row.putLong("pos",root.asLong());
        row.putUUID("id",id);
        var mob=new CompoundTag();
        mob.putFloat("Health",2.5F);
        row.put("hidden",mob);
        var list=new ListTag();
        list.add(row);
        var data=new CompoundTag();
        data.put("caves",list);
        var bytes=new ByteArrayOutputStream();
        NbtIo.write(Reefs.load(data,null).save(new CompoundTag(),null),new DataOutputStream(bytes));
        var saved=NbtIo.read(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));
        var reloaded=Reefs.load(saved,null);
        reloaded.destroy(null,root);
        reloaded.destroy(null,root);
        var result=reloaded.save(new CompoundTag(),null).getList("caves",Tag.TAG_COMPOUND);
        assert result.size()==1;
        var release=result.getCompound(0);
        assert release.getBoolean("pending") && release.getUUID("id").equals(id);
        assert release.getCompound("hidden").getFloat("Health")==2.5F && !Reefs.due(release,5);
        System.out.println("PASS: 12 layouts, 10 caves x 4 boxes, day high water, 80%, NBT and single pending release");
    }

    public static void main(String[] args) throws IOException {
        assert TidePhase.at(0,600,true).rising();
        assert !TidePhase.at(12000,600,true).rising();
        assert TidePhase.at(150,600,true).front(12)>TidePhase.at(150,600,true).front(4);
        assert TidePhase.at(12150,600,true).front(4)>TidePhase.at(12150,600,true).front(12);
        assert TidePhase.at(150,600,true).equals(TidePhase.at(48150,600,true));
        assert TidePhase.at(-1,600,true).strength()==0 && TidePhase.at(600,600,true).strength()==0;
        assert TidePhase.at(300,600,false).strength()==0;
        System.out.println("PASS: tide direction, phase, skipped days, rewind, end and disabled");
        reefChecks();
        int successes = 0;
        for (int i = 0; i < 100; i++) if (BurrowRules.initial(i)) successes++;
        assert successes == 5;
        assert !BurrowRules.maySeed(false, false);
        assert BurrowRules.maySeed(false, true);
        assert BurrowRules.maySeed(true, false);
        for (boolean shovel : new boolean[]{true, false}) {
            long due = BurrowRules.retryAt(400, shovel);
            assert due == (shovel ? 600 : 410);
            assert !BurrowRules.ready(due - 1, due);
            assert BurrowRules.ready(due, due);
            var anchor = new BlockPos(-17, 62, 15);
            String species = "flavor_immersed_daily_mari:bamboo_razor_clam";
            var id = UUID.randomUUID();
            var occupant = new CompoundTag();
            occupant.putUUID("UUID", id);
            occupant.putLong("anchor", anchor.asLong());
            occupant.putString("id", species);
            occupant.putFloat("Health", 1.5F);
            assert BurrowRules.collectible(true, shovel, due - 1, due) == shovel;
            assert !BurrowRules.collectible(true, shovel, due, due);
            var initial = new Burrows();
            assert initial.reserve(anchor, occupant);
            assert !initial.reserve(anchor.east(), occupant.copy());
            var other = occupant.copy();
            other.putUUID("UUID", UUID.randomUUID());
            assert !initial.reserve(anchor, other);
            var saved = roundTrip(initial);
            assert rows(saved).size() == 1;
            assert saved.full(anchor.offset(32, 1, 0), species, 0, 0, 1, 18);
            assert !saved.full(anchor.offset(33, 1, 0), species, 0, 0, 1, 18);
            assert saved.full(anchor, "other", 0, 17, 3, 18);
            assert saved.full(anchor, species, 1, 1, 2, 18);
            if (shovel) saved.shovelPos = anchor;
            saved.release(anchor);
            assert !saved.reserve(anchor, occupant.copy());
            saved.shovelPos = null;
            saved.release(anchor);
            var reloaded = roundTrip(saved);
            reloaded.release(anchor);
            var result = rows(reloaded);
            assert result.size() == 1;
            var row = result.getCompound(0);
            assert row.getUUID("UUID").equals(id) && row.getFloat("Health") == 1.5F;
            assert row.getBoolean("released") && row.getBoolean("shovel") == shovel;
            assert reloaded.full(anchor, species, 0, 0, 1, 18);
        }
        System.out.println("PASS: NBT, repeated release, pending, UUID, HP, budgets, placement, rolls and windows");
    }
}
