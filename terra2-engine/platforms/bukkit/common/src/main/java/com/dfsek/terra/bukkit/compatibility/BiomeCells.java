package com.dfsek.terra.bukkit.compatibility;

import org.bukkit.World;
import org.bukkit.block.Biome;

/** A persisted Terra cell remains 4x4x4; Paper 26.4 requires explicit writes to all 64 blocks. */
public final class BiomeCells {
    private BiomeCells() {}
    public static final class Snapshot {
        private final int x, y, z;
        private final Biome[] biomes;
        private Snapshot(int x, int y, int z, Biome[] biomes) { this.x=x; this.y=y; this.z=z; this.biomes=biomes; }
        public void restore(World world) {
            int i=0;
            for(int dy=0;dy<4;dy++) for(int dz=0;dz<4;dz++) for(int dx=0;dx<4;dx++)
                world.setBiome(x+dx,y+dy,z+dz,biomes[i++]);
        }
    }
    public static Snapshot capture(World world,int x,int y,int z) {
        Biome[] values=new Biome[64];int i=0;
        for(int dy=0;dy<4;dy++) for(int dz=0;dz<4;dz++) for(int dx=0;dx<4;dx++)
            values[i++]=world.getBiome(x+dx,y+dy,z+dz);
        return new Snapshot(x,y,z,values);
    }
    public static void set(World world,int x,int y,int z,Biome target) {
        for(int dy=0;dy<4;dy++) for(int dz=0;dz<4;dz++) for(int dx=0;dx<4;dx++)
            world.setBiome(x+dx,y+dy,z+dz,target);
    }
    public static boolean matches(org.bukkit.ChunkSnapshot snapshot,int x,int y,int z,Biome target) {
        for(int dy=0;dy<4;dy++) for(int dz=0;dz<4;dz++) for(int dx=0;dx<4;dx++)
            if(!snapshot.getBiome((x&15)+dx,y+dy,(z&15)+dz).equals(target))return false;
        return true;
    }
    public static boolean repairPlains(World world,org.bukkit.ChunkSnapshot snapshot,int x,int y,int z,Biome target) {
        boolean changed=false;
        for(int dy=0;dy<4;dy++) for(int dz=0;dz<4;dz++) for(int dx=0;dx<4;dx++) {
            if(snapshot.getBiome((x&15)+dx,y+dy,(z&15)+dz).equals(Biome.PLAINS)) {
                world.setBiome(x+dx,y+dy,z+dz,target);changed=true;
            }
        }
        return changed;
    }
}
