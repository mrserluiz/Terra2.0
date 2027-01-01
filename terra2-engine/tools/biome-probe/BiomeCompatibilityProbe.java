import java.nio.file.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.persistence.PersistentDataType;
import com.dfsek.terra.bukkit.TerraBukkitPlugin;
import com.dfsek.terra.bukkit.compatibility.*;
import org.terra2.api.biome.*;

/** Disposable real-Paper validation; never included in the production JAR. */
public final class BiomeCompatibilityProbe extends JavaPlugin {
    public void onEnable(){Bukkit.getScheduler().runTaskLater(this,this::check,20L);}
    void require(boolean valid,String why){if(!valid)throw new IllegalStateException(why);}
    void check(){
        try {
            var world=new WorldCreator("terra2_biome_compat").seed(42).generator("Terra2:HYDRAXIA").createWorld();
            var control=new WorldCreator("terra2_biome_control").seed(42).generator("Terra2:HYDRAXIA").createWorld();
            require(world!=null&&control!=null,"Both fixture worlds created");
            for(var target:List.of(world,control)) {
                var wrapper=(com.dfsek.terra.bukkit.generator.BukkitChunkGeneratorWrapper)target.getGenerator();
                var policy=wrapper.biomeCompatibility();
                var biome=wrapper.getPack().getBiomeProvider().getBiome(1600000,64,1600000,target.getSeed());
                var original=policy.identity(biome);
                String expected=policy.vanilla?original.vanillaReference():original.registeredId();
                require(!target.isChunkLoaded(100000,100000),"Unloaded resolver fixture stays unloaded");
                require(target.getBiome(1600000,64,1600000).getKey().toString().equals(expected),"Unloaded resolver follows bound generator");
                require(!target.isChunkLoaded(100000,100000),"Biome resolver did not load a chunk");
            }
            getLogger().info("TERRA2_UNLOADED_RESOLVER_OK custom=true vanillaProjection=true noChunkLoad=true");
            java.util.concurrent.CompletableFuture.allOf(world.getChunkAtAsync(0,0,true),control.getChunkAtAsync(0,0,true),world.getChunkAtAsync(-1,-2,true))
                .orTimeout(240,java.util.concurrent.TimeUnit.SECONDS).whenComplete((unused,error)->
                    Bukkit.getScheduler().runTask(this,()->{
                        if(error!=null){getLogger().log(java.util.logging.Level.SEVERE,"TERRA2_BIOME_COMPAT_FAILED",error);Bukkit.shutdown();}
                        else inspect();
                    }));
        }catch(Throwable failed){getLogger().log(java.util.logging.Level.SEVERE,"TERRA2_BIOME_COMPAT_FAILED",failed);Bukkit.shutdown();}
    }
    void inspect(){
        try {
            var terra=(TerraBukkitPlugin)Bukkit.getPluginManager().getPlugin("Terra2");
            require(terra!=null&&terra.isEnabled(),"Terra2 enabled");
            var bedrockEntries = terra.platform().bedrockBiomeAppearances();
            require(!bedrockEntries.isEmpty(), "Real registry biome appearance export");
            require(bedrockEntries.keySet().stream().allMatch(id -> id.startsWith("terra:")), "No vanilla overrides in export");
            var sakura = bedrockEntries.get("terra:hydraxia/hydraxia/sakura_woodlands");
            require(sakura != null && sakura.getAsJsonObject("effects").has("water_color"), "HYDRAXIA Sakura colors exported");
            var bedrockPath = terra.getDataFolder().toPath().resolve("bedrock/terra2-biomes.json");
            com.dfsek.terra.bukkit.bedrock.BedrockMappings.write(bedrockPath, com.dfsek.terra.bukkit.bedrock.BedrockMappings.document(bedrockEntries));
            require(!com.dfsek.terra.bukkit.bedrock.BedrockCommands.supportsBiomes(null), "Geyser remains optional");
            getLogger().info("TERRA2_BEDROCK_EXPORT_OK biomes=" + bedrockEntries.size() + " sakura=" + sakura);
            var palettePath = terra.getDataFolder().toPath().resolve("bedrock/terra2-palette.mcpack");
            byte[] previousPalette = Files.exists(palettePath) ? Files.readAllBytes(palettePath) : null;
            require(com.dfsek.terra.bukkit.bedrock.BedrockCommands.handle(terra, Bukkit.getConsoleSender(), new String[]{"bedrock", "pack"}), "Generic palette command handled");
            require(Files.isRegularFile(palettePath), "Generic pack generated on real Paper");
            byte[] originalPalette = Files.readAllBytes(palettePath);
            require(previousPalette == null || java.util.Arrays.equals(previousPalette, originalPalette), "Palette survives restart without cache identity changes");
            com.dfsek.terra.bukkit.bedrock.BedrockVisualPack.write(palettePath, com.dfsek.terra.bukkit.bedrock.BedrockVisualPack.fromBiomes(bedrockEntries));
            require(java.util.Arrays.equals(originalPalette, Files.readAllBytes(palettePath)), "Palette stable across repeated generation");
            require(Bukkit.getWorld("world").getBiome(0,64,0).getKey().getNamespace().equals("minecraft"), "Palette does not rewrite primary biome");
            getLogger().info("TERRA2_GENERIC_PALETTE_OK colors=" + com.dfsek.terra.bukkit.bedrock.BedrockVisualPack.index(com.dfsek.terra.bukkit.bedrock.BedrockVisualPack.fromBiomes(bedrockEntries)).get("exact_color_count"));
            var api=Bukkit.getServicesManager().load(WorldBiomeService.class);
            require(api!=null&&api.apiVersion()==1,"Persisted identity service registered");
            require(api.at(Bukkit.getWorld("world"),0,64,0).isEmpty(),"Primary world untouched");
            var world=new WorldCreator("terra2_biome_compat").seed(42).generator("Terra2:HYDRAXIA").createWorld();
            var control=new WorldCreator("terra2_biome_control").seed(42).generator("Terra2:HYDRAXIA").createWorld();
            require(world!=null&&control!=null,"Both fixture worlds created");
            require(world.getSeed()==42&&control.getSeed()==42,"Identical fixture seeds");
            world.getChunkAt(0,0).addPluginChunkTicket(this);
            control.getChunkAt(0,0).addPluginChunkTicket(this);
            terra.biomeEditRestorer().enqueue(world.getChunkAt(0,0));
            terra.biomeEditRestorer().enqueue(control.getChunkAt(0,0));
            boolean wrongWorldRefused=false;
            try {world.getGenerator().getDefaultBiomeProvider(Bukkit.getWorld("world"));}
            catch(IllegalArgumentException expected){wrongWorldRefused=true;}
            require(wrongWorldRefused,"World generator cannot be reused on the primary world");
            var identity=api.at(world,0,64,0).orElseThrow(()->new IllegalStateException("Missing identity at surface"));
            require(identity.registeredId().startsWith("terra:"),"Original registry identity retained");
            require(world.getBiome(0,64,0).getKey().toString().equals(identity.vanillaReference()),"Unmodified Bukkit consumer sees the vanilla equivalent");
            require(control.getBiome(0,64,0).getKey().toString().startsWith("terra:"),"Default custom mode unchanged");
            require(api.at(control,0,64,0).isEmpty(),"No metadata retrofit on default mode");
            for(int y=world.getMinHeight();y<world.getMaxHeight();y+=4) {
                var item=api.at(world,0,y,0).orElseThrow();
                require(world.getBiome(0,y,0).getKey().toString().equals(item.vanillaReference()),"Vertical vanilla reference at "+y);
            }
            for(var targetWorld:List.of(world,control)) {
                var wrapper=(com.dfsek.terra.bukkit.generator.BukkitChunkGeneratorWrapper)targetWorld.getGenerator();
                var snapshot=targetWorld.getChunkAt(0,0).getChunkSnapshot(false,true,false);
                for(int x=0;x<16;x+=4)for(int z=0;z<16;z+=4) {
                    var id=wrapper.biomeCompatibility().identity(wrapper.getPack().getBiomeProvider().getBiome(x,64,z,targetWorld.getSeed()));
                    var expected=Registry.BIOME.get(NamespacedKey.fromString(wrapper.biomeCompatibility().vanilla?id.vanillaReference():id.registeredId()));
                    require(BiomeCells.matches(snapshot,x,64,z,expected),"All 64 stored block biomes match their original Terra cell");
                }
            }
            // Negative coordinates and vertical bounds, independent of the current Bukkit biome.
            world.getChunkAt(-1,-2);
            require(api.at(world,-16,-64,-32).isPresent(),"Negative chunk coordinates preserved");
            require(api.at(world,0,world.getMaxHeight(),0).isEmpty(),"Height bounds");
            require(api.at(world,16*100000,64,16*100000).isEmpty(),"Unloaded lookup returns empty without generation");
            require(!world.isChunkLoaded(100000,100000),"Lookup did not load a chunk");
            int compared=0;
            for(int x=0;x<16;x+=3) for(int z=0;z<16;z+=3) for(int y=-60;y<200;y+=7) {
                require(world.getBlockAt(x,y,z).getBlockData().getAsString().equals(control.getBlockAt(x,y,z).getBlockData().getAsString()),"Terrain/decorations changed at "+x+","+y+","+z+" actual="+world.getBlockAt(x,y,z).getBlockData().getAsString()+" control="+control.getBlockAt(x,y,z).getBlockData().getAsString());
                compared++;
            }
            var editWrapper=(com.dfsek.terra.bukkit.generator.BukkitChunkGeneratorWrapper)control.getGenerator();
            String naturalId=editWrapper.getPack().getBiomeProvider().getBiome(8,68,8,control.getSeed()).getID();
            String editId=editWrapper.getPack().getBiomeProvider().stream().filter(b->!b.getID().equals(naturalId)).findFirst().orElseThrow().getID();
            var editor=new com.dfsek.terra.bukkit.util.SetBiomeCommand(terra);
            require(editor.apply(control,editId,8,68,8,11,71,11)==1,"One explicit 4x4x4 cell edited");
            var edited=api.at(control,8,68,8).orElseThrow();
            var editBiome=Registry.BIOME.get(NamespacedKey.fromString(edited.registeredId()));
            require(BiomeCells.matches(control.getChunkAt(0,0).getChunkSnapshot(false,true,false),8,68,8,editBiome),"Setbiome updates all 64 stored blocks");
            control.setBiome(11,71,11,org.bukkit.block.Biome.DESERT);
            require(terra.biomeEditRestorer().restore(control.getChunkAt(0,0))==1,"A corrupt corner is restored even when the cell anchor is intact");
            require(BiomeCells.matches(control.getChunkAt(0,0).getChunkSnapshot(false,true,false),8,68,8,editBiome),"All 64 edited blocks restored");
            getLogger().info("TERRA2_DENSE_BIOME_CELLS_OK generation=true edit=true cornerRecovery=true");
            var chunk=world.getChunkAt(0,0); var pdc=chunk.getPersistentDataContainer();
            byte[] bytes=pdc.get(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY);
            require(bytes!=null,"Identity is in the same chunk persistent data");
            var decoded=BiomeIdentityChunk.decode(bytes);
            require(decoded.world.equals(world.getUID())&&decoded.seed==world.getSeed(),"World and seed recorded");
            var foreign=new BiomeIdentityChunk(UUID.randomUUID(),world.getSeed(),0,0,decoded.minY,decoded.height,decoded.pack,decoded.fingerprint,List.of(identity),new int[decoded.height*4]);
            pdc.set(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY,foreign.encode());
            require(api.at(world,0,64,0).isEmpty(),"Foreign UUID is not accepted or reconstructed");
            var wrongHeight=new BiomeIdentityChunk(world.getUID(),world.getSeed(),0,0,decoded.minY+4,decoded.height,decoded.pack,decoded.fingerprint,List.of(identity),new int[decoded.height*4]);
            pdc.set(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY,wrongHeight.encode());
            require(api.at(world,0,64,0).isEmpty(),"Wrong dimension height range is not accepted");
            pdc.set(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY,bytes);
            String before=world.getBiome(0,64,0).getKey().toString();
            world.setBiome(0,64,0,org.bukkit.block.Biome.DESERT);
            require(api.at(world,0,64,0).orElseThrow().equals(identity),"Engine identity unaffected by external biome mutation");
            world.setBiome(0,64,0,Registry.BIOME.get(NamespacedKey.fromString(before)));
            byte[] corrupted=bytes.clone();corrupted[30]^=1;
            pdc.set(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY,corrupted);
            require(api.at(world,0,64,0).isEmpty(),"Corruption fails closed without reconstruction");
            pdc.set(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY,bytes);
            Path settings=terra.getDataFolder().toPath().resolve("terra2-settings.yml");String original=Files.readString(settings);
            try {
                Files.writeString(settings,original.replace("mode: VANILLA_COMPATIBLE","mode: CUSTOM"));
                boolean refused=false;try{terra.reloadGenerationSettings();}catch(Exception expected){refused=true;}
                require(refused&&api.at(world,0,64,0).isPresent(),"Mode reload rejected with active state preserved");
            }finally{Files.writeString(settings,original);}
            Path state=getDataFolder().toPath().resolve("identity.txt");Files.createDirectories(state.getParent());
            String value=identity.toString()+"\n"+HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
            if(Files.exists(state))require(Files.readString(state).equals(value),"Exact persisted identity survives restart");
            else Files.writeString(state,value);
            verifyRecovery(terra, world, control, identity, compared, 200);
        }catch(Throwable failed){getLogger().log(java.util.logging.Level.SEVERE,"TERRA2_BIOME_COMPAT_FAILED",failed);Bukkit.shutdown();}
    }

    void verifyRecovery(TerraBukkitPlugin terra, World world, World control, BiomeIdentity identity, int compared, int remaining) {
        try {
            var root=terra.getDataFolder().toPath().resolve("biome-recovery");
            var file=root.resolve(world.getUID().toString()).resolve("0.0/0.0.natural.gz");
            var controlFile=root.resolve(control.getUID().toString()).resolve("0.0/0.0.natural.gz");
            if(!Files.isRegularFile(file)||!Files.isRegularFile(controlFile)) {
                require(remaining>0,"Recovery copies written: projected="+Files.exists(file)+" custom="+Files.exists(controlFile));
                Bukkit.getScheduler().runTaskLater(this,()->verifyRecovery(terra,world,control,identity,compared,remaining-1),1);
                return;
            }
            var chunk=world.getChunkAt(0,0);
            var pdc=chunk.getPersistentDataContainer();
            var expected=control.getBiome(0,64,0);
            String block=control.getBlockAt(0,64,0).getBlockData().getAsString();
            var other=control.getBiome(4,64,0);
            byte[] old=pdc.get(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY);
            pdc.remove(PersistedBiomeService.KEY);
            control.setBiome(0,64,0,org.bukkit.block.Biome.PLAINS);
            control.setBiome(4,64,0,org.bukkit.block.Biome.DESERT);
            control.setBiome(3,67,3,org.bukkit.block.Biome.PLAINS);
            control.setBiome(2,66,2,org.bukkit.block.Biome.DESERT);
            terra.biomeEditRestorer().enqueue(chunk);
            terra.biomeEditRestorer().enqueue(control.getChunkAt(0,0));
            awaitRecovery(world,control,identity,compared,expected,other,block,old,200);
        }catch(Throwable failed){getLogger().log(java.util.logging.Level.SEVERE,"TERRA2_BIOME_COMPAT_FAILED",failed);Bukkit.shutdown();}
    }
    void awaitRecovery(World world, World control, BiomeIdentity identity, int compared, org.bukkit.block.Biome expected,
                       org.bukkit.block.Biome other, String block, byte[] old, int remaining) {
        try {
            var pdc=world.getChunkAt(0,0).getPersistentDataContainer();
            if(!Arrays.equals(old,pdc.get(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY))||!control.getBiome(0,64,0).equals(expected)) {
                require(remaining>0,"Natural custom colors and projected metadata restored");
                Bukkit.getScheduler().runTaskLater(this,()->awaitRecovery(world,control,identity,compared,expected,other,block,old,remaining-1),1);
                return;
            }
            require(control.getBiome(4,64,0).equals(org.bukkit.block.Biome.DESERT),"Unrelated biome left intact");
            require(control.getBiome(3,67,3).equals(expected),"Natural repair covers a non-anchor block");
            require(control.getBiome(2,66,2).equals(org.bukkit.block.Biome.DESERT),"Natural repair preserves an unrelated block inside the same cell");
            control.setBiome(2,66,2,expected);
            require(control.getBlockAt(0,64,0).getBlockData().getAsString().equals(block),"Blocks unchanged");
            // Put the isolated fixture back so the next boot can run the same checks.
            control.setBiome(4,64,0,other);
            world.save();control.save();
            getLogger().info("TERRA2_BIOME_COMPAT_OK recovery=true reference="+identity.vanillaReference()+" original="+identity.registeredId()+" comparedBlocks="+compared);
        }catch(Throwable failed){getLogger().log(java.util.logging.Level.SEVERE,"TERRA2_BIOME_COMPAT_FAILED",failed);}
        finally{if(remaining<=0 || control.getBiome(0,64,0).equals(expected) && java.util.Arrays.equals(old,world.getChunkAt(0,0).getPersistentDataContainer().get(PersistedBiomeService.KEY,PersistentDataType.BYTE_ARRAY)))Bukkit.shutdown();}
    }
}
