import java.nio.file.*;
import org.bukkit.*;
import org.bukkit.plugin.java.JavaPlugin;
import com.dfsek.terra.bukkit.TerraBukkitPlugin;
import com.dfsek.terra.bukkit.bedrock.PositionVisualResolver;

/** Uses an official downloaded Geyser. No renderer/client acceptance is simulated. */
public final class OfficialGeyserPreviewProbe extends JavaPlugin {
    public static final class CaptureSession {
        public Object registryCache;
        public Object getRegistryCache(){return registryCache;}
        public Object javaRegistries(){return registryCache;}
        public final java.util.List<Object> packets=new java.util.ArrayList<>();
        public boolean isClosed(){return false;}
        public boolean isSpawned(){return true;}
        public void executeInEventLoop(Runnable task){task.run();}
        public void sendUpstreamPacket(Object packet){packets.add(packet);}
    }
    public static final class RegistryProvider {
        private final Object registry;
        public RegistryProvider(Object registry){this.registry=registry;}
        public Object registry(Object key){return registry;}
    }
    private Object registryKey(com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport transport)throws Exception {
        return transport.type("org.geysermc.geyser.registry.java.JavaRegistries").getField("BIOME").get(null);
    }
    private Object newRegistry(com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport transport,Object key)throws Exception {
        return transport.type("org.geysermc.geyser.registry.java.SimpleJavaRegistry").getConstructors()[0].newInstance(key);
    }
    private Object entry(com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport transport,Object key,int id,String name,int data)throws Exception {
        var registry=newRegistry(transport,key);
        Object resource=com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(transport.type("org.geysermc.geyser.util.MinecraftKey"),"key",name);
        com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(registry,"register",id,resource,data);
        com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(registry,"freeze");
        return ((java.util.Optional<?>)com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(registry,"getById",id)).orElseThrow();
    }
    private java.util.List<?> entries(Object registry)throws Exception {
        var entries=new java.util.ArrayList<Object>();
        com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(registry,"forEachEntry",(java.util.function.Consumer<Object>)entries::add);return entries;
    }
    private void reset(Object registry,java.util.List<?> entries)throws Exception {
        com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(registry,"clear");
        for(Object entry:entries)com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(registry,"register",entry);
        com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(registry,"freeze");
    }
    public void onEnable(){Bukkit.getScheduler().runTaskLater(this,this::check,100L);}
    void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    void check(){
        try {
            var terra=(TerraBukkitPlugin)Bukkit.getPluginManager().getPlugin("Terra2");
            require(terra!=null&&terra.isEnabled(),"Terra2 enabled with official Geyser");
            require(terra.bedrockPreview().status().startsWith("READY_OPT_IN"),terra.bedrockPreview().status());
            int definitions=terra.bedrockPreview().validateProtocol();require(definitions>0,"Real packet runtime IDs validated");
            var colorReport=new org.bukkit.configuration.file.YamlConfiguration();colorReport.load(terra.getDataFolder().toPath().resolve("bedrock/color-report.yml").toFile());
            boolean exactFound=false;
            for(var row:colorReport.getMapList("profiles"))if("terra:hydraxia/hydraxia/autumnal_woodlands".equals(row.get("id"))) {
                var color=(java.util.Map<?,?>)((java.util.Map<?,?>)row.get("colors")).get("foliage");
                require("#400000".equals(color.get("final"))&&"#800000".equals(color.get("base"))&&"BIOME_BASE_COLOR_HSV".equals(color.get("origin")),"Base color plus inherited global brightness reaches compiled report");exactFound=true;
            }
            require(exactFound,"Exact biome color report present");
            var resource=terra.getDataFolder().toPath().resolve("bedrock/terra2-palette.mcpack");
            require(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(resource))).equals(colorReport.getString("pack.sha256")),"Frozen report SHA matches registered pack bytes");
            try(var zip=new java.util.zip.ZipFile(resource.toFile())) {
                String file="biomes/"+com.dfsek.terra.bukkit.bedrock.BedrockClientBiomes.name("terra:hydraxia/hydraxia/autumnal_woodlands").substring(7)+".client_biome.json";
                var document=com.google.gson.JsonParser.parseString(new String(zip.getInputStream(zip.getEntry(file)).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                require("#400000".equals(document.getAsJsonObject("minecraft:client_biome").getAsJsonObject("components").getAsJsonObject("minecraft:foliage_appearance").get("color").getAsString()),"Adjusted base color compiled into actual registered client biome");
            }
            getLogger().info("TERRA2_EXACT_COLOR_OK report=true pack=true restartPhase="+Files.exists(getDataFolder().toPath().resolve("identity.sha256"))+" clientVisualTest=false");
            var transport=new com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport(Bukkit.getPluginManager().getPlugin("Geyser-Spigot").getClass().getClassLoader());
            Object update=terra.bedrockPreview().diagnosticPacket(-16,64,32);
            Object position=com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(update,"getBlockPosition");
            require((int)com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(position,"getX")==-16,"Packet retains requested position");
            var captured=new CaptureSession();var count=new java.util.concurrent.atomic.AtomicInteger();
            transport.submit(captured,java.util.List.of(update),()->true,count::incrementAndGet,error->{throw new AssertionError(error);});
            require(captured.packets.size()==1 && captured.packets.get(0)==update && count.get()==1,"Real protocol packet reaches isolated upstream capture");
            transport.submit(captured,java.util.List.of(update),()->false,count::incrementAndGet,error->{throw new AssertionError(error);});
            require(captured.packets.size()==1,"Stale preview batch is not emitted");
            Object blockRegistry=transport.type("org.geysermc.geyser.registry.BlockRegistries").getField("CUSTOM_BLOCK_STATE_OVERRIDES").get(null);
            require(((java.util.Map<?,?>)com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(blockRegistry,"get")).isEmpty(),"No global Java block override installed");
            var world=new WorldCreator("terra2_bedrock_test").seed(42).generator("Terra2:HYDRAXIA").createWorld();
            require(world!=null,"Authorized world created");world.getChunkAt(0,0);
            var sample=PositionVisualResolver.at(world,0,64,0).orElseThrow();
            require(sample.source().equals("PERSISTED_IDENTITY"),"Visual position uses saved identity, not Bukkit mask");
            require(sample.profile().startsWith("terra:"),"Original visual profile retained");
            require(PositionVisualResolver.at(Bukkit.getWorld("world"),0,64,0).isEmpty(),"Primary world has no Terra preview profile");
            require(PositionVisualResolver.at(world,1600000,64,1600000).isEmpty(),"No unloaded-chunk lookup/generation");
            byte[] identity=world.getChunkAt(0,0).getPersistentDataContainer().get(com.dfsek.terra.bukkit.compatibility.PersistedBiomeService.KEY,org.bukkit.persistence.PersistentDataType.BYTE_ARRAY);
            String checksum=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(identity));
            Path state=getDataFolder().toPath().resolve("identity.sha256");Files.createDirectories(state.getParent());
            if(Files.exists(state))require(Files.readString(state).equals(checksum),"Identity survives preview registration/restart");else Files.writeString(state,checksum);
            var nativeTransport=new com.dfsek.terra.bukkit.bedrock.GeyserNativeBiomeTransport(transport);
            var profile=new org.terra2.api.visual.VisualProfile(sample.profile(),java.util.Map.of("water",0x9B42FF,"grass",0xFFD1EF,"foliage",0xFF99CC));
            Object biomeHolder=transport.type("org.geysermc.geyser.registry.Registries").getField("BIOMES").get(null);
            Object baseline=com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(biomeHolder,"get");
            var baselineDefinitions=new java.util.HashMap<>((java.util.Map<?,?>)com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(baseline,"getDefinitions"));
            var plan=nativeTransport.plan(java.util.Map.of(profile.id(),"minecraft:plains"),java.util.Map.of(profile.id(),profile));
            require(nativeTransport.validateCodecs(plan)>0,"Native biome packet encodes with actual supported official Geyser codecs");
            require(plan.ids().size()==1 && plan.ids().get(profile.id())>=30000,"Custom native biome IDs are allocated separately");
            Object nativeDefinition=plan.definitions().get(com.dfsek.terra.bukkit.bedrock.BedrockClientBiomes.name(profile.id()));
            var water=(java.awt.Color)com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(nativeDefinition,"getMapWaterColor");
            require((water.getRGB()&0xFFFFFF)==0x9B42FF,"Native biome retains exact water RGB");
            Object base=baselineDefinitions.get("minecraft:plains");
            require(water.getAlpha()==((java.awt.Color)com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(base,"getMapWaterColor")).getAlpha(),"Water opacity inherited from vanilla");
            require(baselineDefinitions.equals(com.dfsek.terra.bukkit.bedrock.GeyserPositionTransport.call(baseline,"getDefinitions")),"Global Geyser biome definitions untouched");
            Object key=registryKey(transport);Object registry=newRegistry(transport,key);
            var cache=new RegistryProvider(registry);
            Object vanillaEntry=entry(transport,key,0,"minecraft:plains",1);
            Object terraEntry=entry(transport,key,1,profile.id(),-1);
            reset(registry,java.util.List.of(vanillaEntry,terraEntry));captured.registryCache=cache;
            var change=nativeTransport.install(captured,plan);
            require(nativeTransport.ownedMappings(change)==1,"Native mapping ownership tracked");
            require(captured.packets.get(captured.packets.size()-1)==plan.packet(),"Native definition packet submitted before remapping chunks");
            var changed=(java.util.List<?>)entries(registry);
            require(changed.get(0)==vanillaEntry && changed.get(1)!=terraEntry,"Only native Terra entry changed, vanilla entry preserved");
            require(nativeTransport.restore(change)==1,"Session mapping restored");
            require(((java.util.List<?>)entries(registry)).get(1)==terraEntry,"Original Terra entry restored exactly");
            var secondChange=nativeTransport.install(captured,plan);
            Object foreign=entry(transport,key,1,profile.id(),17);
            reset(registry,java.util.List.of(vanillaEntry,foreign));
            require(!nativeTransport.canReapply(secondChange),"Automatic reapply refuses another integration's changed mapping");
            require(nativeTransport.restore(secondChange)==0,"Restore preserves a later mapping owned by another integration");
            // A respawn/reconnect may replace the registry object, not merely reset its entries.
            Object replacementRegistry=newRegistry(transport,key);
            var replacementCache=new RegistryProvider(replacementRegistry);
            reset(registry,java.util.List.of(vanillaEntry,terraEntry));
            captured.registryCache=cache;var beforeReplacement=nativeTransport.install(captured,plan);
            reset(replacementRegistry,java.util.List.of(vanillaEntry,terraEntry));
            captured.registryCache=replacementCache;
            require(!nativeTransport.isCurrent(captured,beforeReplacement),"Replaced connection registry is detected");
            require(nativeTransport.canReapply(captured,beforeReplacement),"Clean replacement registry is eligible for automatic repair");
            reset(replacementRegistry,java.util.List.of(vanillaEntry,foreign));
            require(!nativeTransport.canReapply(captured,beforeReplacement),"Replacement registry owned by another integration is preserved");
            reset(replacementRegistry,java.util.List.of(vanillaEntry,terraEntry));
            var replacementChange=nativeTransport.install(captured,plan);
            require(nativeTransport.isCurrent(captured,replacementChange) && nativeTransport.ownedMappings(replacementChange)==1,"Replacement connection repaired using official registry API");
            nativeTransport.restore(replacementChange);nativeTransport.restore(beforeReplacement);
            try{terra.bedrockPreview().nativePlan(world);throw new AssertionError("Projected world must refuse native-only prototype");}catch(IllegalArgumentException expected){}
            var nativeWorld=new WorldCreator("terra2_native_biome_test").seed(42).generator("Terra2:HYDRAXIA").createWorld();require(nativeWorld!=null,"Native test world created");
            var complete=terra.bedrockPreview().nativePlan(nativeWorld);require(nativeTransport.validateCodecs(complete)>0,"Complete HYDRAXIA biome packet encodes");var nativeWrapper=(com.dfsek.terra.bukkit.generator.BukkitChunkGeneratorWrapper)nativeWorld.getGenerator();
            long expectedProfiles=nativeWrapper.getPack().getBiomeProvider().stream().map(biome->nativeWrapper.biomeCompatibility().identity(biome).registeredId()).distinct().count();
            require(expectedProfiles>0 && complete.ids().size()==expectedProfiles,"Every world biome resolves to a real Bedrock definition");nativeWorld.save();
            Path nativeIdentity=getDataFolder().toPath().resolve("native-edits.sha256");
            nativeWorld.getChunkAt(0,0);
            if(Files.exists(nativeIdentity)) {
                byte[] saved=nativeWorld.getChunkAt(0,0).getPersistentDataContainer().get(com.dfsek.terra.bukkit.compatibility.BiomeEditOverrides.KEY,org.bukkit.persistence.PersistentDataType.BYTE_ARRAY);
                require(saved!=null,"Edited identities survive server restart");
                String savedHash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(saved));
                require(Files.readString(nativeIdentity).equals(savedHash),"Edit payload remains identical after save/restart");
                var historical=terra.biomeService().at(nativeWorld,0,64,0).orElseThrow();
                require(nativeWorld.getBiome(0,64,0).getKey().toString().equals(historical.registeredId()),"Actual edited biome survives restart alongside its identity");
                require(terra.bedrockPreview().remembers(nativeWorld),"Native-world activation survives restart");
            }
            String target=nativeWrapper.getPack().getBiomeProvider().stream().findFirst().orElseThrow().getID();
            var editor=new com.dfsek.terra.bukkit.util.SetBiomeCommand(terra);
            var fawe=Bukkit.getPluginManager().getPlugin("FastAsyncWorldEdit");
            if(fawe!=null) {
                require(fawe.isEnabled(),"Official FAWE 2.16.3 loads alongside Terra2");
                var faweLoader=fawe.getClass().getClassLoader();
                var adapter=Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter",false,faweLoader);
                Object adaptedWorld=adapter.getMethod("adapt",org.bukkit.World.class).invoke(null,nativeWorld);
                var vec=Class.forName("com.sk89q.worldedit.math.BlockVector3",false,faweLoader);
                Object low=vec.getMethod("at",int.class,int.class,int.class).invoke(null,-8,64,-4),high=vec.getMethod("at",int.class,int.class,int.class).invoke(null,3,67,3);
                var regionType=Class.forName("com.sk89q.worldedit.regions.CuboidRegion",false,faweLoader);
                Object selection=regionType.getConstructor(Class.forName("com.sk89q.worldedit.world.World",false,faweLoader),vec,vec).newInstance(adaptedWorld,low,high);
                var bounds=com.dfsek.terra.bukkit.util.SetBiomeCommand.selectionBounds(selection,faweLoader);
                require(bounds.minX()==-8 && bounds.minY()==64 && bounds.minZ()==-4 && bounds.maxX()==3 && bounds.maxY()==67 && bounds.maxZ()==3,"Real FAWE cuboid selection adapter retains coordinates and vertical range");
                getLogger().info("TERRA2_FAWE_SELECTION_OK version="+fawe.getDescription().getVersion()+" realPlayerSession=false voxelSniperTest=false");
            } else getLogger().info("TERRA2_FAWE_NOT_TESTED optional stock FAWE check excluded from Geyser baseline; Paper 26.4.1-compatible WorldEdit/FAWE required for player selections");
            var blockBefore=nativeWorld.getBlockAt(0,64,0).getBlockData().getAsString();
            require(editor.apply(nativeWorld,target,0,64,0,3,67,3)==1,"A single actual Paper biome cell edited");
            var edited=terra.biomeService().at(nativeWorld,0,64,0).orElseThrow();require(edited.terraId().equals(target),"Own reader resolves saved edits in CUSTOM worlds");
            require(nativeWorld.getBiome(0,64,0).getKey().toString().equals(edited.registeredId()),"Actual Paper biome and own identity agree");
            require(com.dfsek.terra.bukkit.compatibility.BiomeCells.matches(nativeWorld.getChunkAt(0,0).getChunkSnapshot(false,true,false),0,64,0,Registry.BIOME.get(NamespacedKey.fromString(edited.registeredId()))),"Every edited block keeps the custom biome for Java and Bedrock");
            require(PositionVisualResolver.at(nativeWorld,0,64,0).orElseThrow().source().equals("PERSISTED_EDIT"),"Bedrock visual resolver follows edited identity");
            require(nativeWorld.getBlockAt(0,64,0).getBlockData().getAsString().equals(blockBefore),"Biome edits do not regenerate blocks");
            String untouched=nativeWorld.getBiome(4,64,0).getKey().toString();
            nativeWorld.setBiome(0,64,0,org.bukkit.block.Biome.DESERT);
            require(terra.biomeEditRestorer().restore(nativeWorld.getChunkAt(0,0))==1,"Saved edit restores actual Paper biome without provider sampling");
            require(nativeWorld.getBiome(0,64,0).getKey().toString().equals(edited.registeredId()),"Restored custom biome is real on Java/Paper");
            require(nativeWorld.getBiome(4,64,0).getKey().toString().equals(untouched),"Restoration leaves unedited cells intact");
            require(terra.biomeEditRestorer().restore(nativeWorld.getChunkAt(0,0))==0,"Matching overlay never rewrites a chunk repeatedly");
            nativeWorld.setBiome(4,64,0,org.bukkit.block.Biome.DESERT);
            require(PositionVisualResolver.at(nativeWorld,4,64,0).isEmpty(),"Resolver refuses a false custom prediction for an actual vanilla chunk cell");
            nativeWorld.setBiome(4,64,0,org.bukkit.Registry.BIOME.get(org.bukkit.NamespacedKey.fromString(untouched)));
            require(PositionVisualResolver.at(nativeWorld,4,64,0).orElseThrow().source().equals("ACTUAL_CHUNK"),"Unedited custom biomes read the saved chunk, never the current provider");
            var overlayPdc=nativeWorld.getChunkAt(0,0).getPersistentDataContainer();
            var overlay=com.dfsek.terra.bukkit.compatibility.BiomeIdentityChunk.decode(overlayPdc.get(com.dfsek.terra.bukkit.compatibility.BiomeEditOverrides.KEY,org.bukkit.persistence.PersistentDataType.BYTE_ARRAY));
            // Re-encode the same sparse saved cells with an older fingerprint, as after a pack version update.
            var oldEdits=new java.util.HashMap<Integer,org.terra2.api.biome.BiomeIdentity>();
            oldEdits.put(((64-overlay.minY)>>2)*16,edited);
            byte[] older=com.dfsek.terra.bukkit.compatibility.BiomeEditOverrides.edit(null,nativeWorld.getUID(),42,0,0,overlay.minY,overlay.height,nativeWrapper.getPack().getID(),"older-pack-signature",oldEdits).encode();
            overlayPdc.set(com.dfsek.terra.bukkit.compatibility.BiomeEditOverrides.KEY,org.bukkit.persistence.PersistentDataType.BYTE_ARRAY,older);
            require(terra.biomeService().at(nativeWorld,0,64,0).orElseThrow().equals(edited),"Compatible saved edit survives pack signature change");
            require(nativeWorld.getBlockAt(0,64,0).getBlockData().getAsString().equals(blockBefore),"Restoration does not touch terrain blocks");
            getLogger().info("TERRA2_EDIT_RECOVERY_OK oldFingerprint=true actualChunk=true uneditedCellsPreserved=true");
            try{editor.apply(Bukkit.getWorld("world"),target,0,64,0,3,67,3);throw new AssertionError("Primary world edit must be refused");}catch(IllegalArgumentException expected){}
            try{editor.apply(nativeWorld,target,0,64,0,1023,255,1023);throw new AssertionError("Oversized edit must be refused");}catch(IllegalArgumentException expected){}
            byte[] editedData=nativeWorld.getChunkAt(0,0).getPersistentDataContainer().get(com.dfsek.terra.bukkit.compatibility.BiomeEditOverrides.KEY,org.bukkit.persistence.PersistentDataType.BYTE_ARRAY);
            Files.writeString(nativeIdentity,java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(editedData)));
            terra.bedrockPreview().rememberWorld(nativeWorld);require(terra.bedrockPreview().remembers(nativeWorld),"Rendering world explicitly remembered");
            require(!terra.bedrockPreview().remembers(Bukkit.getWorld("world")),"Rendering main world remains unauthorized");
            String projectedTarget=((com.dfsek.terra.bukkit.generator.BukkitChunkGeneratorWrapper)world.getGenerator()).getPack().getBiomeProvider().stream().findFirst().orElseThrow().getID();
            require(editor.apply(world,projectedTarget,4,64,4,7,67,7)==1,"Projected worlds support identity-preserving biome editing");
            var projectedEdit=terra.biomeService().at(world,4,64,4).orElseThrow();
            require(world.getBiome(4,64,4).getKey().toString().equals(projectedEdit.vanillaReference()),"Projected world writes valid vanilla reference");
            require(PositionVisualResolver.at(world,4,64,4).orElseThrow().source().equals("PERSISTED_EDIT"),"Projected edit resolves original Terra identity");
            require(java.util.Arrays.equals(identity,world.getChunkAt(0,0).getPersistentDataContainer().get(com.dfsek.terra.bukkit.compatibility.PersistedBiomeService.KEY,org.bukkit.persistence.PersistentDataType.BYTE_ARRAY)),"Edits do not rewrite generation identity palette");
            var viewerLocation=new java.util.concurrent.atomic.AtomicReference<>(new Location(nativeWorld,0,64,0));
            org.bukkit.entity.Player viewer=(org.bukkit.entity.Player)java.lang.reflect.Proxy.newProxyInstance(
                org.bukkit.entity.Player.class.getClassLoader(),new Class[]{org.bukkit.entity.Player.class},(proxy,method,args)->switch(method.getName()) {
                    case "getWorld" -> nativeWorld;
                    case "getLocation" -> viewerLocation.get();
                    case "getClientViewDistance" -> 8;
                    default -> throw new UnsupportedOperationException(method.getName());
                });
            int loadedBefore=nativeWorld.getLoadedChunks().length;
            var sent=new java.util.HashSet<Long>();terra.visualRefresh().visible(viewer,sent);
            require(!sent.isEmpty() && sent.size()<=289,"Visible full-column refresh is bounded and covers loaded chunks");
            var sameWindow=new java.util.HashSet<>(sent);terra.visualRefresh().visible(viewer,sent);
            require(sameWindow.equals(sent),"Stationary window is deduplicated");
            viewerLocation.set(new Location(nativeWorld,0,nativeWorld.getMaxHeight()-1,0));terra.visualRefresh().visible(viewer,sent);
            require(sameWindow.equals(sent),"Coverage does not shrink at tall canopy height");
            require(nativeWorld.getLoadedChunks().length==loadedBefore,"Visual refresh never loads new chunks");
            getLogger().info("TERRA2_VISIBLE_REFRESH_OK fullHeight=true bounded=true noChunkLoads=true realClientTest=false");
            nativeWorld.save();nativeWorld.refreshChunk(0,0);
            require(java.util.Arrays.equals(editedData,nativeWorld.getChunkAt(0,0).getPersistentDataContainer().get(com.dfsek.terra.bukkit.compatibility.BiomeEditOverrides.KEY,org.bukkit.persistence.PersistentDataType.BYTE_ARRAY)),"Refresh retains saved identity");
            getLogger().info("TERRA2_EDIT_PERSISTENCE_OK primaryProtected=true nativeActivationStored=true realWorldEditSelectionTest=false realBedrockReconnectTest=false");
            getLogger().info("TERRA2_NATIVE_BIOME_TRANSPORT_OK waterRGB=9B42FF liquid=VANILLA sessionCapture=true clientVisualTest=false");
            world.save();
            getLogger().info("TERRA2_OFFICIAL_GEYSER_PREVIEW_OK definitions="+definitions+" profile="+sample.profile());
        } catch(Throwable error){getLogger().log(java.util.logging.Level.SEVERE,"TERRA2_OFFICIAL_GEYSER_PREVIEW_FAILED",error);}
        finally{Bukkit.shutdown();}
    }
}
