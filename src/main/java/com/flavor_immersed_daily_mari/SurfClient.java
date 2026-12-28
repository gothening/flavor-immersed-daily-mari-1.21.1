package com.flavor_immersed_daily_mari;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.tags.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid=Mari.ID, value=Dist.CLIENT)
final class SurfClient {
    private static int remaining;
    private static final java.util.List<Breaker> waves=new java.util.ArrayList<>();
    private static ClientLevel world;

    private static void emitWaves(ClientLevel l,int budget) {
        if (waves.isEmpty() || budget<=0) return;
        int duration=CoastalSettings.waveTicks.get();
        int width=CoastalSettings.waveWidth.get();
        int travel=CoastalSettings.waveTravel.get();
        int offset=Math.floorMod(l.getGameTime(),waves.size());
        for (int i=0;i<waves.size() && budget>0;i++) {
            var wave=waves.get((offset+i)%waves.size());
            long age=l.getGameTime()-wave.start();
            if (age<0 || age>=duration) continue;
            double t=(double)age/duration;
            double height=CoastalSettings.waveHeight.get()*.01*Math.sin(Math.PI*t);
            int dx=wave.land().getStepX(),dz=wave.land().getStepZ();
            var p=wave.beach();
            int count=Math.min(width*2,Math.max(1,budget/(waves.size()-i)));
            for (int k=0;k<count;k++) {
                double u=(k+l.random.nextDouble())/count-.5;
                double back=travel*(1-t)+2*u*u+l.random.nextDouble()*.35;
                double x=p.getX()+.5-dx*back-dz*u*width;
                double z=p.getZ()+.5-dz*back+dx*u*width;
                var water=BlockPos.containing(x,p.getY(),z);
                if (l.getChunkSource().getChunkNow(water.getX()>>4,water.getZ()>>4)==null || !l.getFluidState(water).is(FluidTags.WATER)
                        || !l.isEmptyBlock(water.above())) continue;
                double y=p.getY()+.91+height*Math.cos(Math.PI*u);
                double speed=(double)travel/duration;
                l.addParticle(t>.48 && k%3==0?ParticleTypes.CLOUD:ParticleTypes.SPLASH,
                        x,y,z,dx*speed,0,dz*speed);
                remaining--;
                budget--;
            }
        }
    }

    private static boolean take() {
        if (remaining<=0) return false;
        remaining--;
        return true;
    }

    // Local surface only. Do not request a chunk for the sake of a wave.
    private static BlockPos surface(ClientLevel l,int x,int z,int sea) {
        if (l.getChunkSource().getChunkNow(x>>4,z>>4)==null) return null;
        int y=l.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-1;
        if (y<sea-2 || y>sea+3) return null;
        return new BlockPos(x,y,z);
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();
        var l=mc.level;
        if (world!=l) { waves.clear(); world=l; }
        remaining=0;
        if (l==null || mc.player==null || mc.isPaused() || l.dimension()!=Level.OVERWORLD) return;
        int quality=mc.options.particles().get().getId();
        remaining=SurfOptions.LIMIT.get() >> (quality+(SurfOptions.LITE.get()?1:0));
        SurfOptions.bubble=SurfClient::take;
        if (!SurfOptions.ON.get() || (CoastalSettings.SPEC.isLoaded() && !CoastalSettings.waves.get())) { waves.clear(); return; }
        int reserve=Math.min(3,remaining/4);
        int sea=l.getSeaLevel();
        var eye=mc.player.blockPosition();
        int radius=Math.min(SurfOptions.RANGE.get(),mc.options.getEffectiveRenderDistance()*16);
        if (Math.abs(eye.getY()-sea)>radius) { waves.clear(); return; }
        if (l.getGameTime()%10==0) {
            waves.clear();
            Breaker.find(l,eye,Math.min(radius,SurfOptions.LITE.get()?16:48),waves::add);
        }
        emitWaves(l,Math.min(remaining-reserve,(int)Math.round(remaining*.5*SurfOptions.DENSITY.get())));
        var phase=TidePhase.at(l.getDayTime(),SurfOptions.DURATION.get(),SurfOptions.TIDES.get());
        boolean surge=phase.strength()>0;
        double clock=l.getGameTime()*.095;
        int attempts=(int)Math.round(SurfOptions.DENSITY.get()*(SurfOptions.LITE.get()?9:28));
        for (int i=0;i<attempts && remaining>0;i++) {
            int x=eye.getX()+l.random.nextInt(2*radius+1)-radius;
            int z=eye.getZ()+l.random.nextInt(2*radius+1)-radius;
            var p=surface(l,x,z,sea);
            if (p==null || p.distSqr(eye)>radius*radius) continue;
            var biome=l.getBiome(p);
            if (!biome.is(BiomeTags.IS_OCEAN) && !biome.is(ShoalWorldgen.SHOAL)) continue;
            var s=l.getBlockState(p);
            boolean reef=s.getBlock() instanceof ReefBlock;
            if (!reef && !s.getFluidState().is(FluidTags.WATER)
                    && !s.getOptionalValue(SeaweedSand.FILM).orElse(false)) continue;
            Direction land=Direction.EAST;
            int distance=17;
            boolean water=false;
            for (Direction d:Direction.Plane.HORIZONTAL) {
                for (int n=1;n<distance;n=n==1?4:n+4) {
                    int u=x+d.getStepX()*n,v=z+d.getStepZ()*n;
                    var q=surface(l,u,v,sea);
                    if (q==null) break;
                    if (l.getFluidState(q).is(FluidTags.WATER)) water=true;
                    var b=l.getBiome(q);
                    if (!b.is(BiomeTags.IS_OCEAN) && !b.is(ShoalWorldgen.SHOAL)) {
                        distance=n; land=d;
                        for (int k=n-1;k>0 && k>n-4;k--) {
                            var near=surface(l,x+d.getStepX()*k,z+d.getStepZ()*k,sea);
                            if (near==null) break;
                            var here=l.getBiome(near);
                            if (here.is(BiomeTags.IS_OCEAN) || here.is(ShoalWorldgen.SHOAL)) break;
                            distance=k;
                        }
                        break;
                    }
                    if (!surge) break;
                }
            }
            if (reef && !water) continue;
            double dx=land.getStepX(),dz=land.getStepZ();
            double ripple=Math.sin(clock+(x*dx+z*dz)*.89+.5*Math.sin(.3*(z-x)));
            double front=phase.front(distance<17?distance:Math.floorMod(x,17));
            if (!reef && front==0 && ripple<.56) continue;
            double speed=(front>0 && !phase.rising()?-1:1)*(.045+.12*front);
            double y=p.getY()+(reef?s.getShape(l,p).max(Direction.Axis.Y):
                    s.getOptionalValue(SeaweedSand.FILM).orElse(false)?1.065:.91);
            int count=SurfOptions.LITE.get()?1:(reef?4:2)+(int)(front*7);
            for (int k=0;k<count && remaining>reserve && take();k++) {
                double side=(k-(count-1)*.5)*.31;
                double lift=(1+ripple)*.035+front*.28+(reef?l.random.nextDouble()*.36:0);
                l.addParticle(reef || k%3==2?ParticleTypes.SPLASH:ParticleTypes.CLOUD,
                        x+.5+side*dz,y+lift,z+.5-side*dx,dx*speed+side*dz*.02,.01+lift*.12,dz*speed-side*dx*.02);
            }
        }
    }
}
