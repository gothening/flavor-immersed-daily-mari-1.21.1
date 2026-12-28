package com.flavor_immersed_daily_mari;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.*;

final class Reefs extends SavedData {
    private static final String HOME="mari_reef_home", END="mari_escape_end", SOURCE="mari_escape_from";
    private static final net.minecraft.resources.ResourceLocation SPEED = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("flavor_immersed_daily_mari","crab_escape");
    private static final ThreadLocal<Mob> JOIN = new ThreadLocal<>();
    private final Map<BlockPos,CompoundTag> caves = new HashMap<>();
    private final Map<Long,Set<BlockPos>> index = new HashMap<>();
    private Set<BlockPos> chunk(BlockPos p) {
        return index.computeIfAbsent(ChunkPos.asLong(p),key->new HashSet<>());
    }
    private final Map<UUID,CompoundTag> pending = new LinkedHashMap<>();
    final Set<BlockPos> breaking = new HashSet<>();

    static Reefs get(ServerLevel l) {
        return l.getDataStorage().computeIfAbsent(new Factory<>(Reefs::new,Reefs::load),"mari_reefs");
    }
    static Reefs load(CompoundTag tag,HolderLookup.Provider provider) {
        var data = new Reefs();
        for (Tag t:tag.getList("caves",Tag.TAG_COMPOUND)) {
            var row=(CompoundTag)t;
            if (row.getBoolean("pending")) data.pending.put(row.getUUID("id"),row);
            else {
                var p=BlockPos.of(row.getLong("pos"));
                data.caves.put(p,row);
                data.chunk(p).add(p);
            }
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider provider) {
        var list=new ListTag();
        caves.values().forEach(t->list.add(t.copy()));
        pending.values().forEach(t->list.add(t.copy()));
        root.put("caves",list);
        return root;
    }

    static boolean resident(Entity e) { return e.getPersistentData().contains(HOME); }
    static boolean authorized(Mob mob) { return JOIN.get()==mob; }
    private static boolean join(ServerLevel l,Mob m) {
        JOIN.set(m);
        try { return l.addFreshEntity(m); }
        finally { JOIN.remove(); }
    }

    static boolean aimed(Player player,Entity target) {
        var eye=player.getEyePosition();
        var end=eye.add(player.getViewVector(1).scale(player.entityInteractionRange()));
        var hit=target.getBoundingBox().clip(eye,end);
        if (hit.isEmpty()) return false;
        var l=player.level();
        var rock=l.clip(new ClipContext(eye,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player));
        double dist=eye.distanceToSqr(hit.get());
        if (rock.getType()!=HitResult.Type.MISS && eye.distanceToSqr(rock.getLocation())<=dist) return false;
        for (var e:l.getEntities(player,new AABB(eye,end).inflate(1),e->e!=target && e.isPickable() && !e.isSpectator())) {
            var box=e.getBoundingBox().inflate(e.getPickRadius());
            if (occludes(box,eye,end,dist)) return false;
        }
        return true;
    }

    static boolean occludes(AABB box,Vec3 eye,Vec3 end,double dist) {
        return box.contains(eye) || box.clip(eye,end).filter(v->eye.distanceToSqr(v)<=dist).isPresent();
    }

    static long day(long ticks) { return Math.floorDiv(ticks,24000L); }
    static boolean chance(int n) { return n<80; }
    static boolean due(CompoundTag row,long today) {
        if (row.contains("last") && today<=row.getLong("last")) return false;
        row.putLong("last",today);
        return true;
    }
    private static void vacant(CompoundTag row,long today) {
        row.remove("id");
        row.remove("species");
        row.remove("hidden");
        due(row,today);
    }

    boolean full(ServerLevel l,BlockPos p,CoastalSpecies.Entry entry,int same,int total,int limit,int groupLimit) {
        var nearby=new ArrayList<>(pending.values());
        for (int x=(p.getX()-32)>>4; x<=((p.getX()+32)>>4); x++)
            for (int z=(p.getZ()-32)>>4; z<=((p.getZ()+32)>>4); z++) {
                var bucket=index.get(ChunkPos.asLong(x,z));
                if (bucket!=null) for (var key:bucket) nearby.add(caves.get(key));
            }
        for (var row:nearby) {
            if (!row.hasUUID("id")) continue;
            var q=BlockPos.of(row.getLong("pos")).subtract(p);
            if (Math.abs(q.getX())>32 || Math.abs(q.getZ())>32 || Math.abs(q.getY())>16) continue;
            if (!row.contains("hidden") && l.getEntity(row.getUUID("id"))!=null) continue;
            if (entry.definition().stationary()==row.getBoolean("static") && ++total>=groupLimit) return true;
            if (row.getString("species").equals(entry.definition().entity().toString()) && ++same>=limit) return true;
        }
        return false;
    }

    private static Vec3 center(BlockPos p) {
        return Vec3.atBottomCenterOf(p).add(0,1.0/16,.24);
    }
    private static boolean fits(ServerLevel l,BlockPos p,Mob mob) {
        if (!CoastalEcology.loaded(l,p.south()) || !ReefBlock.cave(l.getBlockState(p))) return false;
        var box=mob.getDimensions(mob.getPose()).makeBoundingBox(center(p));
        return l.noCollision(mob,box) && l.getEntities(mob,box,Entity::isAlive).isEmpty()
                && l.getBlockState(p.south()).getCollisionShape(l,p.south()).isEmpty();
    }

    private static boolean habitat(ServerLevel l,BlockPos p,CoastalSpecies.Entry entry) {
        var spawn=entry.definition().spawn().orElseThrow();
        int depth=0;
        while (depth<=spawn.maxDepth() && l.getFluidState(p.above(depth)).is(net.minecraft.tags.FluidTags.WATER)) depth++;
        if (depth<spawn.minDepth() || depth>spawn.maxDepth()) return false;
        var climate=ShoreClimate.at(l,p);
        return spawn.habitats().stream().anyMatch(h->CoastalSettings.regionEnabled(h.region())
                && (climate.ocean().is(h.region().biomes) || climate.coast().is(h.region().biomes))
                && h.biomeFilter().map(id->climate.ocean().is(CoastalEcology.biomeTag(id))
                        || climate.coast().is(CoastalEcology.biomeTag(id))).orElse(true)
                && h.substrates().stream().anyMatch(id->l.getBlockState(p.below()).is(CoastalEcology.blockTag(id))
                        || id.equals(Mari.id("crab_substrate")) || id.equals(Mari.id("substrate/reef"))));
    }

    private static void pin(Mob mob,BlockPos p) {
        mob.setNoAi(true);
        mob.setDeltaMovement(Vec3.ZERO);
        mob.setPos(center(p));
        mob.setYRot(0);
        mob.setYHeadRot(0);
        mob.setYBodyRot(0);
    }
    private static void detach(Mob m) {
        var tag=m.getPersistentData();
        if (!tag.contains(HOME)) return;
        tag.remove(HOME);
        m.setNoAi(tag.getBoolean("mari_old_ai"));
        tag.remove("mari_old_ai");
    }

    private boolean occupy(ServerLevel l,BlockPos p,CompoundTag row,Mob m,CoastalSpecies.Entry entry,boolean fresh) {
        if (row.hasUUID("id") || !fits(l,p,m) || m.isPassenger() || m.isVehicle() || m.isLeashed()) return false;
        row.putUUID("id",m.getUUID());
        row.putString("species",entry.definition().entity().toString());
        row.putBoolean("static",entry.definition().stationary());
        m.getPersistentData().putBoolean("mari_old_ai",m.isNoAi());
        m.getPersistentData().putLong(HOME,p.asLong());
        m.setPersistenceRequired();
        pin(m,p);
        setDirty();
        if (!fresh || join(l,m)) return true;
        vacant(row,day(l.getDayTime()));
        return false;
    }

    void visit(ServerLevel l,BlockPos p) {
        var row=caves.computeIfAbsent(p.immutable(),key->{
            chunk(key).add(key);
            var tag=new CompoundTag();
            tag.putLong("pos",key.asLong());
            return tag;
        });
        long today=day(l.getDayTime());
        if (row.contains("hidden")) {
            // Occupied slots never enter the empty roll, including after failed restoration.
            if (today<=row.getLong("last")) return;
            if (restore(l,p,row,false)) {
                row.remove("blocked");
                row.remove("hidden");
                due(row,today);
                setDirty();
            } else if (!row.contains("blocked")) {
                row.putString("blocked","waiting_for_clear_cave_or_entity_join");
                setDirty();
            }
            return;
        }
        if (row.hasUUID("id")) {
            if (due(row,today)) setDirty();
            return;
        }
        if (!CoastalEcology.loaded(l,p.south())) return;
        boolean initial=!row.contains("last");
        if (!due(row,today)) return;
        setDirty();
        if (!CoastalSettings.RENEW.get() || CoastalSettings.PERIOD.get()==0 || CoastalSettings.MULTIPLIER.get()==0
                || !l.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                || CoastalSpawning.recentlyHarvested(l,p,l.getGameTime()) || CoastalSpawning.closeToPlayer(l,p)
                || (!initial && l.random.nextInt(100) >= CoastalSettings.reefRefillPercent.get())) return;
        int total=0;
        Mob chosen=null;
        CoastalSpecies.Entry winner=null;
        for (var entry:Mari.SPECIES.snapshot().spawning()) {
            var d=entry.definition();
            var spawn=d.spawn().orElseThrow();
            if (d.reefRole().isEmpty() || !spawn.renew() || !habitat(l,p,entry)) continue;
            int weight=(int)Math.round(spawn.weight()*(d.stationary()?CoastalSettings.STATIC_MULTIPLIER:CoastalSettings.ACTIVE_MULTIPLIER).get());
            if (weight<=0 || !CoastalSpawning.capacity(l,entry)
                    || CoastalSpawning.atLocalCap(l,p,entry,CoastalSettings.cap(entry))) continue;
            if (!(entry.type().create(l) instanceof Mob mob) || !fits(l,p,mob)) continue;
            total+=weight;
            if (l.random.nextInt(total)<weight) { winner=entry; chosen=mob; }
        }
        if (chosen!=null && CoastalSettings.allow(winner.definition().entity().getPath(), l.random)
                && occupy(l,p,row,chosen,winner,true) && !winner.definition().stationary())
            CoastalSpawning.currentBudget(l).accepted().merge(winner.type().getCategory(),1,Integer::sum);
    }

    static void leave(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel l) || !(event.getEntity() instanceof Mob mob) || !resident(mob)) return;
        var reason=mob.getRemovalReason();
        if (reason==null || reason==Entity.RemovalReason.UNLOADED_TO_CHUNK || reason==Entity.RemovalReason.UNLOADED_WITH_PLAYER) return;
        var data=get(l);
        var row=data.caves.get(BlockPos.of(mob.getPersistentData().getLong(HOME)));
        if (owns(row,mob) && !row.contains("hidden")) {
            vacant(row,day(l.getDayTime()));
            data.setDirty();
        }
    }
    static boolean owns(CompoundTag row,Mob m) {
        return row!=null && row.hasUUID("id") && m.getUUID().equals(row.getUUID("id"));
    }

    void destroy(ServerLevel l,BlockPos p) {
        var row=caves.remove(p);
        if (row==null) return;
        chunk(p).remove(p);
        setDirty();
        if (!row.hasUUID("id")) return;
        var id=row.getUUID("id");
        if (row.contains("hidden")) {
            row.putBoolean("pending",true);
            pending.put(id,row);
        } else if (l.getEntity(id) instanceof Mob m) {
            detach(m);
            if (!l.noCollision(m)) {
                var saved=new CompoundTag();
                if (m.save(saved)) {
                    row.put("hidden",saved);
                    row.putBoolean("pending",true);
                    pending.put(id,row);
                    m.discard();
                }
            }
        }
    }

    private boolean restore(ServerLevel l,BlockPos p,CompoundTag row,boolean free) {
        if (l.getEntity(row.getUUID("id"))!=null) return false;
        var saved=row.getCompound("hidden");
        if (!(EntityType.loadEntityRecursive(saved,l,e->e) instanceof Mob m)) return false;
        if (!free) {
            if (!fits(l,p,m)) return false;
            pin(m,p);
        } else {
            detach(m);
            boolean placed=false;
            for (var q:BlockPos.withinManhattan(p,3,2,3)) {
                if (!CoastalEcology.loaded(l,q)) continue;
                m.setPos(Vec3.atBottomCenterOf(q));
                if (l.noCollision(m) && l.getEntities(m,m.getBoundingBox()).isEmpty()) { placed=true; break; }
            }
            if (!placed) return false;
        }
        return join(l,m);
    }
    static void retry(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel l) || l.getGameTime()%20!=0) return;
        var data=get(l);
        for (var row:List.copyOf(data.pending.values())) {
            var p=BlockPos.of(row.getLong("pos"));
            if (!CoastalEcology.loaded(l,p) || !l.isPositionEntityTicking(p)) continue;
            if (data.restore(l,p,row,true)) {
                data.pending.remove(row.getUUID("id"));
                data.setDirty();
            }
        }
    }

    static void hurt(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel l)
                || event.getNewDamage()<=0 || !m.isAlive()) return;
        var entry=Mari.SPECIES.snapshot().byType().get(m.getType());
        if (entry==null) return;
        var role=entry.definition().reefRole();
        if (!role.equals("lobster") && !role.equals("crab")) return;
        var tag=m.getPersistentData();
        if (resident(m)) {
            var data=get(l);
            var row=data.caves.get(BlockPos.of(tag.getLong(HOME)));
            if (owns(row,m)) {
                if (role.equals("lobster")) {
                    var saved=new CompoundTag();
                    if (!m.save(saved)) return;
                    row.put("hidden",saved);
                    due(row,day(l.getDayTime()));
                    data.setDirty();
                    m.discard();
                    return;
                }
                vacant(row,day(l.getDayTime()));
                data.setDirty();
            }
            detach(m);
        }
        tag.putLong(END,escapeUntil(l.getGameTime()));
        var src=event.getSource().getSourcePosition();
        tag.putLong(SOURCE,BlockPos.containing(src==null?m.position():src).asLong());
        if (role.equals("crab")) boost(m,true);
    }

    static long escapeUntil(long now) { return now+100; }

    private static void boost(Mob m,boolean enable) {
        var speed=m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed==null) return;
        if (!enable) speed.removeModifier(SPEED);
        else if (!speed.hasModifier(SPEED)) speed.addTransientModifier(new AttributeModifier(
                SPEED, CoastalSettings.crabEscapeSpeed.get() - 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel l) || !m.isAlive()) return;
        if (!Mari.SPECIES.snapshot().byType().containsKey(m.getType())) return;
        var tag=m.getPersistentData();
        if (resident(m)) {
            var p=BlockPos.of(tag.getLong(HOME));
            var row=get(l).caves.get(p);
            if (!owns(row,m)) detach(m);
            else if (row.contains("hidden")) m.discard();
            else if (CoastalEcology.loaded(l,p)) {
                if (!ReefBlock.cave(l.getBlockState(p))) get(l).destroy(l,p);
                else if (l.noCollision(m,m.getDimensions(m.getPose()).makeBoundingBox(center(p)))) pin(m,p);
            }
            return;
        }
        if (!tag.contains(END)) return;
        long left=tag.getLong(END)-l.getGameTime();
        if (left<=0) {
            boost(m,false);
            m.getNavigation().stop();
            tag.remove(END);
            tag.remove(SOURCE);
            return;
        }
        var entry=Mari.SPECIES.snapshot().byType().get(m.getType());
        if (entry==null) return;
        boolean crab=entry.definition().reefRole().equals("crab");
        if (crab) boost(m,true);
        if ((left!=100 && left%10!=9) || !(m instanceof PathfinderMob path)) return;
        if (!crab && get(l).seek(l,path,entry)) return;
        var from=Vec3.atCenterOf(BlockPos.of(tag.getLong(SOURCE)));
        Vec3 away=null;
        for (int attempt=0; attempt<4; attempt++) {
            var candidate=DefaultRandomPos.getPosAway(path,7,2,from);
            if (candidate==null || candidate.distanceToSqr(from)<=m.position().distanceToSqr(from)) continue;
            away=candidate;
            var site=CoastalEcology.inspect(l,BlockPos.containing(candidate));
            var spawn=entry.definition().spawn().orElseThrow();
            if (site!=null && site.depth()>=spawn.minDepth() && site.depth()<=spawn.maxDepth()
                    && spawn.habitats().stream().anyMatch(site::accepts)) break;
        }
        if (away!=null) m.getNavigation().moveTo(away.x,away.y,away.z,1);
    }

    private boolean seek(ServerLevel l,PathfinderMob m,CoastalSpecies.Entry entry) {
        for (var q:BlockPos.withinManhattan(m.blockPosition(),5,2,5)) {
            var row=caves.get(q);
            if (row==null || row.hasUUID("id") || !CoastalEcology.loaded(l,q) || !fits(l,q,m) || !habitat(l,q,entry)) continue;
            var p=q.immutable();
            var to=center(p).subtract(m.position());
            if (to.lengthSqr()<1.44 && m.getZ()>p.getZ()+.7
                    && l.noCollision(m,m.getBoundingBox().expandTowards(to))) {
                if (occupy(l,p,row,m,entry,false)) {
                    m.getPersistentData().remove(END);
                    return true;
                }
            } else if (m.getNavigation().moveTo(p.getX()+.5,p.getY(),p.getZ()+1.35,1)) return true;
        }
        return false;
    }
}