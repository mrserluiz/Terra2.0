package com.dfsek.terra.bukkit.compatibility;

import com.dfsek.terra.bukkit.TerraBukkitPlugin;
import com.dfsek.terra.bukkit.generator.BukkitChunkGeneratorWrapper;
import org.bukkit.*;
import org.bukkit.persistence.PersistentDataType;
import org.terra2.api.biome.BiomeIdentity;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

/** Disk IO stays off the world thread; only this thread inspects or changes live chunks. */
final class BiomeRecovery implements AutoCloseable {
    private static final BiomeIdentity MISSING = new BiomeIdentity("__UNSET__", "terra2:unset", "minecraft:plains");
    private final TerraBukkitPlugin plugin;
    private final Path root;
    private final ExecutorService disk = new ThreadPoolExecutor(1,1,0,TimeUnit.SECONDS,new ArrayBlockingQueue<>(256), job -> {
        var thread = new Thread(job, "Terra2-biome-recovery"); thread.setDaemon(true); return thread;
    });
    private long nextWarning;
    record Copies(byte[] natural, byte[] edits, boolean naturalReadable, boolean editsReadable) {}
    BiomeRecovery(TerraBukkitPlugin plugin) {
        this.plugin=plugin;
        root=plugin.getDataFolder().toPath().resolve("biome-recovery");
    }
    private Path base(Chunk chunk) {
        int x=chunk.getX(),z=chunk.getZ();
        return root.resolve(chunk.getWorld().getUID().toString()).resolve((x>>5)+"."+(z>>5)).resolve(x+"."+z);
    }
    private static Path file(Path base,String suffix) {return base.resolveSibling(base.getFileName()+suffix+".gz");}
    CompletableFuture<Copies> read(Chunk chunk) {
        Path base=base(chunk);
        return CompletableFuture.supplyAsync(() -> {
            byte[] n=null,e=null;boolean nr=true,er=true;
            try {n=BiomeRecoveryFiles.read(file(base,".natural"));}catch(IOException | IllegalArgumentException invalid){nr=false;}
            try {e=BiomeRecoveryFiles.read(file(base,".edits"));}catch(IOException | IllegalArgumentException invalid){er=false;}
            return new Copies(n,e,nr,er);
        },disk);
    }
    private void write(Path file,byte[] bytes) {
        disk.execute(() -> {
            try{BiomeRecoveryFiles.write(file,bytes);}
            catch(IOException failure){warn(failure);}
        });
    }
    synchronized void warn(Exception failure) {
        long now=System.nanoTime();
        if(nextWarning==0 || now-nextWarning>=0) {
            nextWarning=now+TimeUnit.SECONDS.toNanos(60);
            plugin.getLogger().warning("Terra2 biome recovery: "+failure.getMessage());
        }
    }
    static BukkitChunkGeneratorWrapper authorized(TerraBukkitPlugin plugin,World world) {
        if(!(world.getGenerator() instanceof BukkitChunkGeneratorWrapper wrapper) || wrapper.biomeCompatibility()==null)return null;
        try{plugin.assertGenerationAuthorized(world.getName(),"PACKS");}
        catch(IllegalArgumentException | IllegalStateException refused){return null;}
        return wrapper;
    }
    private static BiomeIdentityChunk validate(Chunk chunk,BukkitChunkGeneratorWrapper wrapper,byte[] bytes,boolean natural) throws IOException {
        if(bytes==null)return null;
        var world=chunk.getWorld();var policy=wrapper.biomeCompatibility();var data=BiomeIdentityChunk.decode(bytes);
        BiomeEditOverrides.validate(data,world.getUID(),world.getSeed(),chunk.getX(),chunk.getZ(),world.getMinHeight(),
            world.getMaxHeight()-world.getMinHeight(),wrapper.getPack().getID(),policy.fingerprint,policy.identities());
        if(natural && !data.fingerprint.equals(policy.fingerprint))throw new IOException("Natural biome fingerprint changed");
        return data;
    }
    private static BiomeIdentityChunk validOrNull(Chunk chunk,BukkitChunkGeneratorWrapper wrapper,byte[] bytes,boolean natural) {
        try{return validate(chunk,wrapper,bytes,natural);}
        catch(IOException | IllegalArgumentException invalid){return null;}
    }
    void saveEdits(Chunk chunk,byte[] bytes) {write(file(base(chunk),".edits"),bytes);}
    void reconcile(Chunk chunk,BukkitChunkGeneratorWrapper wrapper,Copies copies) throws IOException {
        if(!copies.naturalReadable() || !copies.editsReadable())warn(new IOException("Unreadable external biome copy; leaving it intact"));
        var pdc=chunk.getPersistentDataContainer();
        var edits=pdc.get(BiomeEditOverrides.KEY,PersistentDataType.BYTE_ARRAY);
        if(validOrNull(chunk,wrapper,edits,false)!=null) {
            if(copies.editsReadable() && !Arrays.equals(edits,copies.edits()))saveEdits(chunk,edits);
        } else if(validOrNull(chunk,wrapper,copies.edits(),false)!=null) {
            pdc.set(BiomeEditOverrides.KEY,PersistentDataType.BYTE_ARRAY,copies.edits());
        }
        var policy=wrapper.biomeCompatibility();
        if(policy.vanilla) {
            var identity=pdc.get(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY);
            if(validOrNull(chunk,wrapper,identity,true)!=null) {
                if(copies.naturalReadable() && copies.natural()==null)write(file(base(chunk),".natural"),identity);
            } else if(validOrNull(chunk,wrapper,copies.natural(),true)!=null) {
                pdc.set(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY,copies.natural());
            }
            return;
        }
        var world=chunk.getWorld();
        var snapshot=chunk.getChunkSnapshot(false,true,false);
        if(copies.natural()==null) {
            if(copies.naturalReadable()) {
                var original=capture(chunk,wrapper,snapshot);
                if(original!=null)write(file(base(chunk),".natural"),original.encode());
            }
            return;
        }
        if(!plugin.repairNaturalBiomeFallback())return;
        var original=validate(chunk,wrapper,copies.natural(),true);
        var targets=new HashMap<BiomeIdentity,org.bukkit.block.Biome>();
        for(var id:original.palette())if(!BiomeEditOverrides.isUnset(id)) {
            var target=Registry.BIOME.get(NamespacedKey.fromString(id.registeredId()));
            if(target==null)throw new IOException("Unregistered recovery biome: "+id.registeredId());
            targets.put(id,target);
        }
        boolean changed=false;
        int bx=chunk.getX()<<4,bz=chunk.getZ()<<4;
        for(int y=original.minY;y<original.minY+original.height;y+=4)for(int z=0;z<16;z+=4)for(int x=0;x<16;x+=4) {
            var id=original.at(bx+x,y,bz+z).orElseThrow();
            var actual=snapshot.getBiome(x,y,z).getKey().toString();
            if(targets.containsKey(id) && actual.equals("minecraft:plains")) {
                world.setBiome(bx+x,y,bz+z,targets.get(id));changed=true;
            }
        }
        if(changed)plugin.visualRefresh().request(world,chunk.getX(),chunk.getZ());
    }
    private static BiomeIdentityChunk capture(Chunk chunk,BukkitChunkGeneratorWrapper wrapper,ChunkSnapshot snapshot) {
        var world=chunk.getWorld();int min=world.getMinHeight(),height=world.getMaxHeight()-min;
        if(height<=0 || height>4096 || (height&3)!=0)return null;
        var ids=new HashMap<String,BiomeIdentity>();
        for(var id:wrapper.biomeCompatibility().identities())ids.put(id.registeredId(),id);
        var palette=new LinkedHashMap<BiomeIdentity,Integer>();palette.put(MISSING,0);
        var cells=new int[height*4];int i=0;
        for(int y=min;y<min+height;y+=4)for(int z=0;z<16;z+=4)for(int x=0;x<16;x+=4) {
            var id=ids.getOrDefault(snapshot.getBiome(x,y,z).getKey().toString(),MISSING);
            cells[i++]=palette.computeIfAbsent(id,unused -> palette.size());
        }
        return palette.size()==1?null:new BiomeIdentityChunk(world.getUID(),world.getSeed(),chunk.getX(),chunk.getZ(),min,height,
            wrapper.getPack().getID(),wrapper.biomeCompatibility().fingerprint,new ArrayList<>(palette.keySet()),cells);
    }
    @Override public void close() {
        disk.shutdown();
        try{if(!disk.awaitTermination(3,TimeUnit.SECONDS))disk.shutdownNow();}
        catch(InterruptedException interrupted){disk.shutdownNow();Thread.currentThread().interrupt();}
    }
}
