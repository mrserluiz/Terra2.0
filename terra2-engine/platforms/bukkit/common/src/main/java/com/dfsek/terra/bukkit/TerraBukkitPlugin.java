/*
 * This file is part of Terra.
 *
 * Terra is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Terra is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Terra.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.dfsek.terra.bukkit;

import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import org.bukkit.Bukkit;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.paper.LegacyPaperCommandManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.dfsek.terra.api.command.CommandSender;
import com.dfsek.terra.api.config.ConfigPack;
import com.dfsek.terra.api.event.events.platform.CommandRegistrationEvent;
import com.dfsek.terra.api.event.events.platform.PlatformInitializationEvent;
import com.dfsek.terra.bukkit.generator.BukkitChunkGeneratorWrapper;
import com.dfsek.terra.bukkit.listeners.CommonListener;
import com.dfsek.terra.bukkit.util.PaperUtil;
import com.dfsek.terra.bukkit.util.VersionUtil;
import com.dfsek.terra.bukkit.world.BukkitAdapter;


public class TerraBukkitPlugin extends JavaPlugin {
    private static final Logger logger = LoggerFactory.getLogger(TerraBukkitPlugin.class);
    private final Map<String, com.dfsek.terra.api.world.chunk.generation.ChunkGenerator> generatorMap = new HashMap<>();
    private final Map<String, String> generatorPacks = new HashMap<>();
    private com.dfsek.terra.bukkit.util.ServerStallMonitor stallMonitor;
    private com.dfsek.terra.bukkit.util.ConsoleCapture consoleCapture;
    private io.papermc.paper.threadedregions.scheduler.ScheduledTask heartbeatTask;
    private PlatformImpl platform;
    private org.terra2.adapter.vanilla.paper.DatapackRuntime datapacks;
    private org.terra2.pack.TerraPackStore terraPacks;
    private final java.util.concurrent.atomic.AtomicBoolean editingWorld = new java.util.concurrent.atomic.AtomicBoolean();
    private final java.util.concurrent.atomic.AtomicBoolean converting = new java.util.concurrent.atomic.AtomicBoolean();
    private final Map<String, java.util.List<org.bukkit.generator.BlockPopulator>> extraPopulators = new HashMap<>();
    private final Map<String, String> compositionVersions = new HashMap<>();
    private org.terra2.core.GenerationManager<com.dfsek.terra.api.block.state.BlockState, com.dfsek.terra.api.world.biome.Biome> core;
    private volatile YamlConfiguration generationSettings;
    private final java.util.Map<String, com.dfsek.terra.bukkit.compatibility.BiomeCompatibility> biomePolicies = new java.util.concurrent.ConcurrentHashMap<>();
    private final com.dfsek.terra.bukkit.compatibility.PersistedBiomeService biomeService = new com.dfsek.terra.bukkit.compatibility.PersistedBiomeService();
    public org.terra2.api.biome.WorldBiomeService biomeService() { return biomeService; }
    private String primaryWorldName;
    private org.terra2.adapter.vanilla.paper.WorldLootManager lootManager;
    private com.dfsek.terra.bukkit.util.TerraWorldClimateService climateService;
    public YamlConfiguration generationSettings() { return generationSettings; }
    public org.terra2.pack.TerraPackStore terraPackStore() { return terraPacks; }
    public PlatformImpl platform() { return platform; }
    public org.terra2.adapter.vanilla.paper.WorldLootManager lootManager() { return lootManager; }
    private com.dfsek.terra.bukkit.util.DiscoveryCommands discovery;
    private io.papermc.paper.threadedregions.scheduler.ScheduledTask structureIndexTask;
    private AsyncScheduler asyncScheduler = this.getServer().getAsyncScheduler();

    private GlobalRegionScheduler globalRegionScheduler = this.getServer().getGlobalRegionScheduler();

    @Override
    public void onEnable() {
        com.dfsek.terra.bukkit.util.GenerationReport.initialize(getDataFolder().toPath(),
            "Plugin: " + getDescription().getVersion() + "; Server: " + Bukkit.getVersion()
                + "; Java: " + System.getProperty("java.version"));
        File settingsFile = new File(getDataFolder(), "terra2-settings.yml");
        if(!settingsFile.exists()) saveResource("terra2-settings.yml", false);
        try {
            generationSettings = com.dfsek.terra.bukkit.util.GenerationSettings.load(settingsFile);
        } catch(java.io.IOException | org.bukkit.configuration.InvalidConfigurationException e) {
            logger.error("Invalid Terra2 settings; disabling plugin", e);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        java.util.Properties serverProperties = new java.util.Properties();
        try(var input = java.nio.file.Files.newInputStream(java.nio.file.Path.of("server.properties"))) {
            serverProperties.load(input);
            primaryWorldName = serverProperties.getProperty("level-name", "world");
        } catch(java.io.IOException e) {
            logger.error("Cannot identify the primary world; disabling Terra2.", e);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        core = new org.terra2.core.GenerationManager<>(java.util.Set.of(primaryWorldName, primaryWorldName + "_nether", primaryWorldName + "_the_end"));
        try {
            for(String resource : java.util.List.of("datapacks/terra2-flat-demo/pack.mcmeta",
                    "datapacks/terra2-flat-demo/data/terra2_demo/dimension/flat.json")) {
                if(!new File(getDataFolder(), resource).exists()) saveResource(resource, false);
            }
            terraPacks = new org.terra2.pack.TerraPackStore(getDataFolder().toPath());
            for(String resource : java.util.List.of("conversion/input/flat-demo/pack.mcmeta",
                    "conversion/input/flat-demo/data/terra2_demo/dimension/flat.json",
                    "conversion/input/scatter-demo/pack.mcmeta",
                    "conversion/input/scatter-demo/data/terra2_demo/worldgen/configured_feature/debris.json",
                    "conversion/input/scatter-demo/data/terra2_demo/worldgen/placed_feature/debris.json"))
                if(!new File(getDataFolder(), resource).exists()) saveResource(resource, false);
            datapacks = new org.terra2.adapter.vanilla.paper.DatapackRuntime(getDataFolder().toPath().resolve("datapacks"),
                java.util.Set.of(primaryWorldName, primaryWorldName + "_nether", primaryWorldName + "_the_end"));
        } catch(java.io.IOException error) {
            logger.error("Cannot initialize private datapack directory", error);
            Bukkit.getPluginManager().disablePlugin(this); return;
        }
        if(!doVersionCheck()) {
            return;
        }

        try { com.dfsek.terra.bukkit.util.StructureIndex.configure(getDataFolder().toPath().resolve("structure-index")); }
        catch(java.io.IOException error) { logger.error("Cannot initialize structure index", error); Bukkit.getPluginManager().disablePlugin(this); return; }
        discovery = new com.dfsek.terra.bukkit.util.DiscoveryCommands(this);
        structureIndexTask = asyncScheduler.runAtFixedRate(this, task -> {
            try { com.dfsek.terra.bukkit.util.StructureIndex.flush(); }
            catch(java.io.IOException error) { logger.error("Cannot save structure index", error); }
        }, 5, 5, TimeUnit.SECONDS);
        platform = NMSInitializer.init(this);
        if(platform != null && platform.nativePackBackend() != null) terraPacks.nativeBackend(platform.nativePackBackend());
        com.dfsek.terra.bukkit.util.GenerationReport.packDiagnostics(this::packResolutionDiagnostics);
        Bukkit.getPluginManager().registerEvents(new org.bukkit.event.Listener() {
            @org.bukkit.event.EventHandler(priority = org.bukkit.event.EventPriority.LOWEST)
            public void bindWorld(org.bukkit.event.world.WorldInitEvent event) {
                var uuid = event.getWorld().getUID(); long seed = event.getWorld().getSeed();
                if(event.getWorld().getGenerator() instanceof BukkitChunkGeneratorWrapper
                    || event.getWorld().getGenerator() instanceof org.terra2.adapter.vanilla.paper.FlatChunkGenerator) {
                    asyncScheduler.runNow(TerraBukkitPlugin.this, task -> {
                        try { com.dfsek.terra.bukkit.util.StructureIndex.load(uuid, seed); }
                        catch(java.io.IOException error) { logger.error("Cannot read structure index for {}", uuid, error); }
                    });
                }
                if(event.getWorld().getGenerator() instanceof org.terra2.adapter.vanilla.paper.FlatChunkGenerator flat) {
                    try {
                        assertGenerationAuthorized(event.getWorld().getName(), generationSettings.isString("worlds." + event.getWorld().getName() + ".datapack") ? "DATAPACK" : "PACKS");
                        flat.bind(event.getWorld());
                        logger.info("Terra2 datapack core bound {} to {} using {}", event.getWorld().getName(),
                            event.getWorld().getKey(), flat.selection());
                    } catch(Exception error) {
                        com.dfsek.terra.bukkit.util.GenerationReport.failure("datapack-world-init", event.getWorld().getName(), flat.selection(), error);
                        throw new IllegalStateException("Datapack world initialization refused", error);
                    }
                }
                if(event.getWorld().getGenerator() instanceof BukkitChunkGeneratorWrapper)
                    bindCoreDimension(event.getWorld());
            }
        }, this);
        if(platform == null) {
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        platform.getEventManager().callEvent(new PlatformInitializationEvent());

        try {
            lootManager = new org.terra2.adapter.vanilla.paper.WorldLootManager(this,
                org.terra2.core.LootOriginKeyStore.load(getDataFolder().toPath().resolve("loot/origin.key")));
            Bukkit.getPluginManager().registerEvents(lootManager, this);
            platform.initializeLootManager(lootManager);
            if(generationSettings.getBoolean("generation.enabled")) {
                for(String world : generationSettings.getConfigurationSection("worlds").getKeys(false)) {
                    if(generationSettings.isString("worlds." + world + ".datapack")) continue;
                    try {
                        assertGenerationAuthorized(world, "PACKS");
                        platform.prepareNativePacks(world, composition(generationSettings, world).packs());
                    } catch(Exception refused) {
                        com.dfsek.terra.bukkit.util.GenerationReport.failure("native-startup-preflight", world,
                            com.dfsek.terra.bukkit.util.GenerationSettings.packSelection(generationSettings, world), refused);
                    }
                }
            }
            Bukkit.getPluginManager().registerEvents(new org.bukkit.event.Listener() {
                @org.bukkit.event.EventHandler(priority = org.bukkit.event.EventPriority.MONITOR)
                public void bindLoot(org.bukkit.event.world.WorldInitEvent event) {
                    if(event.getWorld().getGenerator() instanceof BukkitChunkGeneratorWrapper)
                        lootManager.bind(event.getWorld(), platform.nativeLootTables(event.getWorld().getName()));
                }
            }, this);
        } catch(Exception error) {
            logger.error("Cannot initialize persistent loot manager", error);
            Bukkit.getPluginManager().disablePlugin(this); return;
        }

        try {
            CommandManager<CommandSender> commandManager = createCommandManager();

            platform.getEventManager().callEvent(new CommandRegistrationEvent(commandManager));

        } catch(Exception e) { // This should never happen.
            logger.error("""
                         TERRA HAS BEEN DISABLED
                         
                         Errors occurred while registering commands.
                         Please report this to Terra.
                         """.strip(), e);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        Bukkit.getPluginManager().registerEvents(new CommonListener(platform), this); // Register master event listener
        PaperUtil.checkPaper(this);
        stallMonitor = new com.dfsek.terra.bukkit.util.ServerStallMonitor();
        heartbeatTask = globalRegionScheduler.runAtFixedRate(this, task -> stallMonitor.heartbeat(), 1, 20);
        consoleCapture = new com.dfsek.terra.bukkit.util.ConsoleCapture(getDataFolder().toPath().resolve("reports"),
            java.nio.file.Path.of("logs", "latest.log"), "Plugin: " + getDescription().getVersion() + "; Server: " + Bukkit.getVersion());
        Bukkit.getPluginManager().registerEvents(new org.bukkit.event.Listener() {
            @org.bukkit.event.EventHandler(priority = org.bukkit.event.EventPriority.MONITOR, ignoreCancelled = true)
            public void playerCommand(org.bukkit.event.player.PlayerCommandPreprocessEvent event) {
                captureMultiverseCommand(event.getMessage(), event.getPlayer().getName());
            }
            @org.bukkit.event.EventHandler(priority = org.bukkit.event.EventPriority.MONITOR, ignoreCancelled = true)
            public void serverCommand(org.bukkit.event.server.ServerCommandEvent event) {
                captureMultiverseCommand(event.getCommand(), event.getSender().getName());
            }
            @org.bukkit.event.EventHandler(priority = org.bukkit.event.EventPriority.MONITOR, ignoreCancelled = true)
            public void remoteCommand(org.bukkit.event.server.RemoteServerCommandEvent event) {
                captureMultiverseCommand(event.getCommand(), event.getSender().getName());
            }
        }, this);
        logger.info("Terra2 diagnostics enabled; reports directory: {}", getDataFolder().toPath().resolve("reports"));
        try {
            Bukkit.getServicesManager().register(org.terra2.api.biome.WorldBiomeService.class, biomeService, this, org.bukkit.plugin.ServicePriority.Normal);
            climateService = new com.dfsek.terra.bukkit.util.TerraWorldClimateService();
            climateService.apply(com.dfsek.terra.bukkit.util.TerraWorldClimateService.prepare(generationSettings, primaryWorldName));
            Bukkit.getServicesManager().register(org.terra2.api.climate.WorldClimateService.class, climateService, this,
                org.bukkit.plugin.ServicePriority.Normal);
        } catch(IllegalArgumentException invalidClimate) {
            logger.error("Invalid Terra2 climate configuration; disabling plugin", invalidClimate);
            Bukkit.getPluginManager().disablePlugin(this);
        }
        if(isEnabled()) {
            visualRefresh = new com.dfsek.terra.bukkit.util.ChunkVisualRefresh(this);
            biomeEditRestorer = new com.dfsek.terra.bukkit.compatibility.BiomeEditRestorer(this);
            Bukkit.getPluginManager().registerEvents(biomeEditRestorer,this);
            for(var loadedWorld:Bukkit.getWorlds())for(var loadedChunk:loadedWorld.getLoadedChunks())biomeEditRestorer.enqueue(loadedChunk);
            setBiomeCommand = new com.dfsek.terra.bukkit.util.SetBiomeCommand(this);
            bedrockPreview = new com.dfsek.terra.bukkit.bedrock.BedrockPreviewBridge(this);
            bedrockPreview.initialize();
            var configuredWorlds=generationSettings.getConfigurationSection("worlds");
            com.dfsek.terra.bukkit.util.StartupBanner.print(this,generationSettings.getBoolean("generation.enabled"),
                configuredWorlds==null?0:configuredWorlds.getKeys(false).size());
        }
    }

    private com.dfsek.terra.bukkit.util.ChunkVisualRefresh visualRefresh;
    private com.dfsek.terra.bukkit.compatibility.BiomeEditRestorer biomeEditRestorer;
    public com.dfsek.terra.bukkit.compatibility.BiomeEditRestorer biomeEditRestorer(){return biomeEditRestorer;}
    private com.dfsek.terra.bukkit.util.SetBiomeCommand setBiomeCommand;
    public com.dfsek.terra.bukkit.util.ChunkVisualRefresh visualRefresh(){return visualRefresh;}
    private com.dfsek.terra.bukkit.bedrock.BedrockPreviewBridge bedrockPreview;
    public com.dfsek.terra.bukkit.bedrock.BedrockPreviewBridge bedrockPreview() { return bedrockPreview; }

    @Override
    public void onDisable() {
        if(biomeEditRestorer!=null)biomeEditRestorer.close();
        if(visualRefresh!=null)visualRefresh.close();
        if(bedrockPreview != null) bedrockPreview.close();
        Bukkit.getServicesManager().unregisterAll(this);
        if(structureIndexTask != null) structureIndexTask.cancel();
        try { com.dfsek.terra.bukkit.util.StructureIndex.flush(); }
        catch(java.io.IOException error) { logger.error("Cannot save structure index on shutdown", error); }
        if(heartbeatTask != null) heartbeatTask.cancel();
        if(stallMonitor != null) stallMonitor.close();
        if(consoleCapture != null) consoleCapture.close();
    }

    @NotNull
    private CommandManager<CommandSender> createCommandManager() throws Exception {
        // Cloud 2.0.1's native Brigadier mapper reflects ArgumentTypeInfos, removed in 26.4.
        // Its supported Bukkit registration backend keeps parsing, permissions and tab completion
        // without binding to Minecraft's private argument-type registry.
        LegacyPaperCommandManager<CommandSender> commandManager = new LegacyPaperCommandManager<>(this,
            ExecutionCoordinator.asyncCoordinator(), SenderMapper.create(BukkitCloudCommandSender::new, sender -> ((BukkitCloudCommandSender) sender).getHandle()));
        commandManager.registerAsynchronousCompletions();
        return commandManager;
    }

    public PlatformImpl getPlatform() {
        return platform;
    }

    @SuppressWarnings({ "deprecation", "AccessOfSystemProperties" })
    private boolean doVersionCheck() {
        logger.info("Running on Minecraft version {} with server implementation {}.", VersionUtil.getMinecraftVersionInfo(),
            Bukkit.getServer().getName());

        if(!VersionUtil.getSpigotVersionInfo().isSpigot())
            logger.error("YOU ARE RUNNING A CRAFTBUKKIT OR BUKKIT SERVER. PLEASE UPGRADE TO PAPER.");

        if(!VersionUtil.getSpigotVersionInfo().isPaper())
            logger.error("YOU ARE RUNNING A SPIGOT SERVER. PLEASE UPGRADE TO PAPER.");

        if(VersionUtil.getSpigotVersionInfo().isMohist()) {
            if(System.getProperty("IKnowMohistCausesLotsOfIssuesButIWillUseItAnyways") == null) {
                Runnable runnable = () -> { // scary big block of text
                    logger.error("""
                                 .----------------------------------------------------------------------------------.
                                 |                                                                                  |
                                 |                                ⚠ !! Warning !! ⚠                                 |
                                 |                                                                                  |
                                 |                         You are currently using Mohist.                          |
                                 |                                                                                  |
                                 |                                Do not use Mohist.                                |
                                 |                                                                                  |
                                 |   The concept of combining the rigid Bukkit platform, which assumes a 100%       |
                                 |   Vanilla server, with the flexible Forge platform, which allows changing        |
                                 |   core components of the game, simply does not work. These platforms are         |
                                 |   incompatible at a conceptual level, the only way to combine them would         |
                                 |   be to make incompatible changes to both. As a result, Mohist's Bukkit          |
                                 |   API implementation is not compliant. This will cause many plugins to           |
                                 |   break. Rather than fix their platform, Mohist has chosen to distribute         |
                                 |   unofficial builds of plugins they deem to be "fixed". These builds are not     |
                                 |   "fixed", they are simply hacked together to work with Mohist's half-baked      |
                                 |   Bukkit implementation. To distribute these as "fixed" versions implies that:   |
                                 |       - These builds are endorsed by the original developers. (They are not)     |
                                 |       - The issue is on the plugin's end, not Mohist's. (It is not. The issue    |
                                 |       is that Mohist chooses to not create a compliant Bukkit implementation)    |
                                 |   Please, do not use Mohist. It causes issues with most plugins, and rather      |
                                 |   than fixing their platform, Mohist has chosen to distribute unofficial         |
                                 |   hacked-together builds of plugins, calling them "fixed". If you want           |
                                 |   to use a server API with Forge mods, look at the Sponge project, an            |
                                 |   API that is designed to be implementation-agnostic, with first-party           |
                                 |   support for the Forge mod loader. You are bound to encounter issues if         |
                                 |   you use Terra with Mohist. We will provide NO SUPPORT for servers running      |
                                 |   Mohist. If you wish to proceed anyways, you can add the JVM System Property    |
                                 |   "IKnowMohistCausesLotsOfIssuesButIWillUseItAnyways" to enable the plugin. No   |
                                 |   support will be provided for servers running Mohist.                           |
                                 |                                                                                  |
                                 |                   Because of this **TERRA HAS BEEN DISABLED**.                   |
                                 |                    Do not come ask us why it is not working.                     |
                                 |                                                                                  |
                                 |----------------------------------------------------------------------------------|
                                 """.strip());
                };
                runnable.run();
                asyncScheduler.runDelayed(this, task -> runnable.run(), 200L, TimeUnit.SECONDS);
                // Bukkit.shutdown(); // we're not *that* evil
                Bukkit.getPluginManager().disablePlugin(this);
                return false;
            } else {
                logger.warn("""
                            You are using Mohist, so we will not give you any support for issues that may arise.
                            Since you enabled the "IKnowMohistCausesLotsOfIssuesButIWillUseItAnyways" flag, we won't disable Terra. But be warned.
                            
                            > I felt a great disturbance in the JVM, as if millions of plugins suddenly cried out in stack traces and were suddenly silenced.
                            > I fear something terrible has happened.
                            > - Astrash
                            """.strip());
            }
        }
        return true;
    }

    public void bindCoreDimension(org.bukkit.World world) {
        if(compositionVersions.containsKey(world.getName())) {
            try {
                new org.terra2.adapter.vanilla.DatapackManifest(world.getName(), world.getKey().toString(), world.getSeed(),
                    core.binding(world.getName()).plan().identity(), generatorPacks.get(world.getName()), "terra-base", world.getMinHeight(), world.getMaxHeight())
                    .verifyOrCreate(world.getWorldFolder().toPath().resolve("terra2-generation.json"));
            } catch(Exception error) {
                com.dfsek.terra.bukkit.util.GenerationReport.failure("terrapack-manifest", world.getName(), generatorPacks.get(world.getName()), error);
                throw new IllegalStateException("TerraPack composition manifest refused", error);
            }
        }
        core.bindDimension(world.getName(), world.getKey().toString());
        logger.info("Terra2 core bound {} to {} using {}", world.getName(), world.getKey(),
            core.binding(world.getName()).plan().identity());
    }

    @Override
    public @Nullable
    synchronized ChunkGenerator getDefaultWorldGenerator(@NotNull String worldName, String id) {
        if(id == null || id.trim().isEmpty()) { return null; }
        try {
        assertGenerationAuthorized(worldName, id);
        if(id.equals("DATAPACK")) {
            if(generatorMap.containsKey(worldName)) throw new IllegalArgumentException("World already has a Terra generator: " + worldName);
            try { return datapacks.prepare(worldName, generationSettings); }
            catch(java.io.IOException error) { throw new IllegalArgumentException("Cannot read datapack for " + worldName, error); }
        }
        if(platform == null) throw new IllegalStateException("Terra2 engine is not initialized");
        Composition composition;
        try { composition = composition(generationSettings, worldName); }
        catch(java.io.IOException error) { throw new IllegalArgumentException("Cannot load TerraPack composition", error); }
        if(composition.legacy() == null) {
            if(generationSettings.contains("worlds."+worldName+".biomes"))
                throw new IllegalArgumentException("Biome projection currently requires a Community Pack terrain base");
            if(generatorMap.containsKey(worldName)) throw new IllegalArgumentException("World already has a Terra generator: " + worldName);
            return datapacks.preparePacks(worldName, composition.selection(), composition.packs());
        }
        if(datapacks.hasWorld(worldName)) throw new IllegalArgumentException("World already has a vanilla/TerraPack generator: " + worldName);
        ConfigPack pack = composition.legacy();
        if(generationSettings.getString("worlds."+worldName+".biomes.mode", "CUSTOM").equals("VANILLA_COMPATIBLE")
                && (!composition.packs().isEmpty() || !platform.usesNativeBiomeProvider()))
            throw new IllegalArgumentException("VANILLA_COMPATIBLE currently requires a native Community Pack terrain base without converted overlays");
        var policy = biomePolicies.computeIfAbsent(worldName, name -> com.dfsek.terra.bukkit.compatibility.BiomeCompatibility.prepare(generationSettings, name, pack));
        policy.validateReload(generationSettings, worldName);
        String selected = composition.selection();
        try { platform.prepareNativePacks(worldName, composition.packs()); }
        catch(java.io.IOException error) { throw new IllegalArgumentException("Cannot restore native pack resources", error); }
        var delegate = generatorMap.computeIfAbsent(worldName, name -> {
            var legacy = pack.getGeneratorProvider().newInstance(pack);
            var plan = org.terra2.adapter.terra.TerraPlanCompiler.compile(pack, legacy);
            if(!composition.packs().isEmpty()) {
                plan = org.terra2.pack.PlanComposition.compose(selected, composition.version(), plan,
                    org.terra2.pack.TerraPackStore.features(composition.packs()), block -> {
                        var data = Bukkit.createBlockData(block);
                        if(!data.getMaterial().isSolid()) throw new IllegalArgumentException("Simple-block feature requires solid block: " + block);
                        return com.dfsek.terra.bukkit.world.block.data.BukkitBlockState.newInstance(data);
                    }, com.dfsek.terra.api.block.state.BlockState::isAir);
                compositionVersions.put(worldName, composition.version());
                extraPopulators.put(worldName, java.util.List.of(new org.terra2.adapter.vanilla.paper.CoreDecorationPopulator<>(
                    core, name, com.dfsek.terra.bukkit.world.block.data.BukkitBlockState::newInstance,
                    state -> (org.bukkit.block.data.BlockData) state.getHandle())));
            }
            core.authorize(new org.terra2.core.WorldTarget(name, null), plan);
            var generator = new org.terra2.adapter.terra.CoreTerraGenerator(core, name, legacy);
            generatorPacks.put(worldName, selected);
            return generator;
        });
        if(!selected.equals(generatorPacks.get(worldName)) || (compositionVersions.containsKey(worldName)
                && !composition.version().equals(compositionVersions.get(worldName))))
            throw new IllegalArgumentException("Cannot replace active TerraPack composition: " + worldName);
        var wrapper = new BukkitChunkGeneratorWrapper(delegate, pack, platform.getWorldHandle().air(), platform.usesNativeBiomeProvider());
        wrapper.setBiomeCompatibility(policy);
        wrapper.setBiomeStorageValidator(info -> {
            if(!worldName.equals(info.getName())) throw new IllegalArgumentException("Generator belongs to " + worldName + ", not " + info.getName());
            assertLegacyGenerationAuthorized(info.getName(), pack.getID());
            platform.validateBiomeStorage(info, policy);
        });
        wrapper.setExtraPopulators(extraPopulators.getOrDefault(worldName, java.util.List.of()));
        return wrapper;
        } catch(RuntimeException | LinkageError e) {
            com.dfsek.terra.bukkit.util.GenerationReport.failure("generator-request", worldName, id, e);
            throw e;
        }
    }

    private String message(String key, Object... values) {
        return com.dfsek.terra.bukkit.util.CommandMessages.text(
            generationSettings == null ? "pt_BR" : generationSettings.getString("language", "pt_BR"), key, values);
    }

    private java.util.List<String> communityPackIds() {
        if(platform == null) return java.util.List.of();
        return platform.getConfigRegistry().entries().stream().map(ConfigPack::getID).distinct().sorted().toList();
    }

    private record WorldUnlock(YamlConfiguration expected, YamlConfiguration next, String world) {}
    private synchronized WorldUnlock prepareWorldUnlock(String world, String selection) throws Exception {
        var current = com.dfsek.terra.bukkit.util.GenerationSettings.load(new File(getDataFolder(), "terra2-settings.yml"));
        if(!current.saveToString().equals(generationSettings.saveToString()))
            throw new IllegalStateException("Settings file changed; run /terra2 reload before editing worlds");
        var loaded = Bukkit.getWorlds().stream().filter(value -> value.getName().equalsIgnoreCase(world)).findFirst().orElse(null);
        if(loaded != null && !loaded.getName().equals(world)) throw new IllegalArgumentException("world-name");
        var next = com.dfsek.terra.bukkit.util.WorldSettingsEditor.select(current, primaryWorldName, world,
            loaded == null ? null : loaded.getKey().toString(), loaded != null, generatorPacks.get(world), selection);
        return new WorldUnlock(generationSettings, next, world);
    }
    private synchronized void applyWorldUnlock(WorldUnlock edit, Composition selected) throws Exception {
        File file = new File(getDataFolder(), "terra2-settings.yml");
        var current = com.dfsek.terra.bukkit.util.GenerationSettings.load(file);
        if(edit.expected() != generationSettings || !current.saveToString().equals(generationSettings.saveToString()))
            throw new IllegalStateException("Settings changed during validation; retry after /terra2 reload");
        // Recheck policy on the server thread in case the world loaded during background validation.
        var loaded = Bukkit.getWorlds().stream().filter(value -> value.getName().equalsIgnoreCase(edit.world())).findFirst().orElse(null);
        com.dfsek.terra.bukkit.util.WorldSettingsEditor.select(current, primaryWorldName, edit.world(),
            loaded == null ? null : loaded.getKey().toString(), loaded != null, generatorPacks.get(edit.world()), selected.selection());
        validateWorldComposition(edit.world(), selected);
        datapacks.validateReload(edit.next());
        var applyLoot = lootManager == null ? null : lootManager.prepareReload(edit.next());
        var nextClimate = com.dfsek.terra.bukkit.util.TerraWorldClimateService.prepare(edit.next(), primaryWorldName);
        com.dfsek.terra.bukkit.util.WorldSettingsEditor.persist(file.toPath(), edit.next());
        generationSettings = edit.next();
        if(climateService != null) climateService.apply(nextClimate);
        if(applyLoot != null) applyLoot.run();
    }
    public void unlockGenerationWorld(String world, String selection) throws Exception {
        var edit = prepareWorldUnlock(world, selection);
        applyWorldUnlock(edit, composition(edit.next(), world));
    }
    private void worldUnlockFailure(org.bukkit.command.CommandSender sender, String world, Exception error) {
        String key = switch(java.util.Objects.toString(error.getMessage(), "")) {
            case "protected" -> "unlock-protected";
            case "loaded" -> "unlock-loaded";
            case "world-name" -> "unlock-name";
            default -> "failed";
        };
        sender.sendMessage(message(key, key.equals("failed") ? error.getMessage() : world));
        logger.warn("World authorization command refused for {}", world, error);
    }

    @Override
    public java.util.List<String> onTabComplete(org.bukkit.command.CommandSender sender, org.bukkit.command.Command command,
                                              String alias, String[] args) {
        boolean allowed = sender.hasPermission(command.getName().equalsIgnoreCase("terra2reportlog")
            ? "terra2.diagnostics.capture" : "terra2.settings.reload");
        if(!allowed || generationSettings == null || platform == null) return java.util.List.of();
        if(command.getName().equalsIgnoreCase("terra2") && args.length==2 && args[0].equalsIgnoreCase("setbiome") && setBiomeCommand!=null)return setBiomeCommand.complete(sender,args[1]);
        if(command.getName().equalsIgnoreCase("terra2") && discovery != null && args.length > 1
            && java.util.Set.of("biome", "structures", "locate").contains(args[0].toLowerCase(java.util.Locale.ROOT)))
            return discovery.complete(sender, args);
        var worlds = new java.util.TreeSet<String>();
        worlds.addAll(generationSettings.getConfigurationSection("worlds").getKeys(false));
        Bukkit.getWorlds().forEach(world -> worlds.add(world.getName()));
        worlds.removeIf(world -> {
            var loaded = Bukkit.getWorld(world);
            return com.dfsek.terra.bukkit.util.WorldSettingsEditor.blocked(generationSettings, primaryWorldName, world,
                loaded == null ? null : loaded.getKey().toString());
        });
        try {
            java.util.List<String> sources;
            var input = getDataFolder().toPath().resolve("conversion/input");
            try(var paths = java.nio.file.Files.list(input)) {
                sources = paths.filter(path -> !java.nio.file.Files.isSymbolicLink(path))
                    .filter(path -> java.nio.file.Files.isDirectory(path) || path.getFileName().toString().endsWith(".zip"))
                    .map(path -> path.getFileName().toString()).toList();
            }
            return com.dfsek.terra.bukkit.util.CommandCompletion.suggest(command.getName(), args, true, worlds,
                communityPackIds(), terraPacks.list(), datapacks.list(), sources);
        } catch(java.io.IOException error) {
            return com.dfsek.terra.bukkit.util.CommandCompletion.suggest(command.getName(), args, true, worlds,
                communityPackIds(), java.util.List.of(), java.util.List.of(), java.util.List.of());
        }
    }

    @Override
    public boolean onCommand(org.bukkit.command.CommandSender sender, org.bukkit.command.Command command,
                             String label, String[] args) {
        if(command.getName().equalsIgnoreCase("terra2") && args.length == 2 && args[0].equalsIgnoreCase("loot") && args[1].equalsIgnoreCase("status")) {
            if(!sender.hasPermission("terra2.settings.reload")) { sender.sendMessage(message("permission", "terra2.settings.reload")); return true; }
            sender.sendMessage(lootManager == null ? "Loot indisponível" : lootManager.status()); return true;
        }
        if(command.getName().equalsIgnoreCase("terra2reportlog")) {
            if(!sender.hasPermission("terra2.diagnostics.capture")) {
                sender.sendMessage(message("permission", "terra2.diagnostics.capture")); return true;
            }
            String action = args.length == 0 ? "start" : args[0].toLowerCase(java.util.Locale.ROOT);
            if(args.length > 1 || !java.util.Set.of("start", "stop", "status").contains(action)) {
                sender.sendMessage("Uso: /terra2reportlog [start|stop|status]"); return true;
            }
            if(consoleCapture == null) { sender.sendMessage("Captura indisponível: Terra2 ainda não inicializado."); return true; }
            try {
                switch(action) {
                    case "start" -> sender.sendMessage("Terra2: captura iniciada: " + consoleCapture.start("/terra2reportlog", sender.getName()));
                    case "stop" -> sender.sendMessage("Terra2: captura encerrada: " + consoleCapture.stop("Comando manual"));
                    case "status" -> sender.sendMessage("Terra2: " + consoleCapture.status());
                }
            } catch(java.io.IOException error) {
                sender.sendMessage("Terra2: falha ao salvar captura. Consulte o console."); logger.error("Could not start/stop console capture", error);
            }
            return true;
        }
        if(!command.getName().equalsIgnoreCase("terra2")) return false;
        if(!sender.hasPermission("terra2.settings.reload")) {
            sender.sendMessage(message("permission", "terra2.settings.reload"));
            return true;
        }
        if(setBiomeCommand!=null && setBiomeCommand.handle(sender,args))return true;
        if(discovery != null && discovery.handle(sender, args)) return true;
        if(com.dfsek.terra.bukkit.bedrock.BedrockCommands.handle(this, sender, args)) return true;
        if(args.length == 0 || (args.length == 1 && args[0].equalsIgnoreCase("help"))) {
            sender.sendMessage(message("help")); return true;
        }
        if(args[0].equalsIgnoreCase("lis") || args[0].equalsIgnoreCase("list")) {
            if(args.length != 2 || !java.util.Set.of("cpack", "tpack", "all").contains(args[1].toLowerCase(java.util.Locale.ROOT))) {
                sender.sendMessage(message("list-usage")); return true;
            }
            try {
                if(!args[1].equalsIgnoreCase("Tpack")) {
                    sender.sendMessage(message("community-list", communityPackIds()));
                    platform.getRawConfigRegistry().discoveredSources().stream()
                        .filter(source -> !source.status().equals("REGISTERED"))
                        .forEach(source -> sender.sendMessage(message("community-source", source.manifestId(), source.status(), source.diagnostic())));
                }
                if(!args[1].equalsIgnoreCase("Cpack")) sender.sendMessage(message("converted-list", terraPacks.list()));
            } catch(Exception error) { sender.sendMessage(message("failed", error.getMessage())); }
            return true;
        }
        if(args[0].equalsIgnoreCase("unlock")) {
            if(args.length != 3) { sender.sendMessage(message("unlock-usage")); return true; }
            if(!editingWorld.compareAndSet(false, true)) { sender.sendMessage(message("unlock-busy")); return true; }
            final WorldUnlock edit;
            try { edit = prepareWorldUnlock(args[1], args[2]); }
            catch(Exception error) { editingWorld.set(false); worldUnlockFailure(sender, args[1], error); return true; }
            sender.sendMessage(message("unlock-start", args[1]));
            asyncScheduler.runNow(this, task -> {
                final Composition selected;
                try { selected = composition(edit.next(), edit.world()); }
                catch(Exception error) {
                    globalRegionScheduler.execute(this, () -> {
                        try { worldUnlockFailure(sender, edit.world(), error); }
                        finally { editingWorld.set(false); }
                    });
                    return;
                }
                globalRegionScheduler.execute(this, () -> {
                    try {
                        applyWorldUnlock(edit, selected);
                        sender.sendMessage(message("unlock-success", edit.world(), selected.selection()));
                        sender.sendMessage(message("unlock-next", edit.world()));
                    } catch(Exception error) { worldUnlockFailure(sender, edit.world(), error); }
                    finally { editingWorld.set(false); }
                });
            });
            return true;
        }
        if(args.length >= 1 && args[0].equalsIgnoreCase("convert")) {
            if(args.length < 3 || args.length > 4) { sender.sendMessage("Uso: /terra2 convert <ID> <fonte.zip;outra.zip> [namespace:dimension]"); return true; }
            String outputId = args[1], inputs = args[2], dimension = args.length == 4 ? args[3] : null;
            try {
                org.terra2.pack.ResourceBundle.fileName(outputId);
                if(platform.getConfigRegistry().getByID(outputId).isPresent()) throw new IllegalArgumentException("ID já pertence a um Community Pack: " + outputId);
            } catch(RuntimeException error) { sender.sendMessage("Conversão recusada: " + error.getMessage()); return true; }
            if(!converting.compareAndSet(false, true)) { sender.sendMessage("Terra2: uma conversão já está em andamento."); return true; }
            sender.sendMessage("Terra2: conversão iniciada em segundo plano. Nenhum mundo será criado ou alterado.");
            asyncScheduler.runNow(this, task -> {
                String response;
                try {
                    var templateMigration = platform.templateMigration();
                    var result = terraPacks.convert(outputId, java.util.Arrays.stream(inputs.split(";", -1)).map(String::trim).toList(), dimension, templateMigration,
                        org.terra2.pack.PackCompiler.Profile.GENERATION_AND_LOOT);
                    response = "TerraPack " + result.id() + ": " + result.status() + "; pendências: " + result.blockers()
                        + "; arquivo: " + result.output() + "; relatório: " + result.report();
                    logger.info(response);
                } catch(Exception error) { response = "Conversão recusada: " + error.getMessage(); logger.warn(response); }
                finally { converting.set(false); }
                String message = response;
                globalRegionScheduler.execute(this, () -> sender.sendMessage(message));
            });
            return true;
        }
        if(args.length >= 1 && args[0].equalsIgnoreCase("packs")) {
            try {
                if(args.length == 2 && args[1].equalsIgnoreCase("list")) {
                    sender.sendMessage(message("community-list", communityPackIds()));
                    sender.sendMessage(message("converted-list", terraPacks.list()));
                    platform.getRawConfigRegistry().discoveredSources().stream().filter(source -> !source.status().equals("REGISTERED"))
                        .forEach(source -> sender.sendMessage(source.diagnostic()));
                }
                else if(args.length == 3 && args[1].equalsIgnoreCase("inspect")) {
                    var info = terraPacks.inspect(args[2]);
                    sender.sendMessage("TerraPack " + args[2] + ": " + info.get("status").getAsString());
                    var compiled = info.getAsJsonObject("compiled");
                    sender.sendMessage("Recursos: " + compiled.get("resourceKinds"));
                    if(info.has("nativeResourceValidation")) {
                        var nativeReport = info.getAsJsonObject("nativeResourceValidation");
                        sender.sendMessage("Grafo nativo decodificado: " + nativeReport.get("decoded")
                            + "; erros: " + nativeReport.getAsJsonArray("errors").size());
                        sender.sendMessage("Este diagnóstico não autoriza a execução de um pack BLOCKED.");
                    }
                    if(info.has("structureMigration")) {
                        var migration = info.getAsJsonObject("structureMigration");
                        sender.sendMessage("Estruturas NBT lidas: " + migration.getAsJsonArray("pieces").size()
                            + "; referências: " + migration.getAsJsonArray("references").size()
                            + "; erros de migração: " + migration.getAsJsonArray("errors").size());
                        sender.sendMessage("Etapas ainda sem execução: " + migration.get("pendingBackends"));
                    }
                    var blockers = compiled.getAsJsonArray("blockers");
                    sender.sendMessage("Pendências (" + blockers.size() + "): " + java.util.stream.StreamSupport.stream(blockers.spliterator(), false).limit(8).toList());
                } else sender.sendMessage("Uso: /terra2 packs list | /terra2 packs inspect <ID>");
            } catch(Exception error) { sender.sendMessage("TerraPack recusado: " + error.getMessage()); }
            return true;
        }
        if(args.length >= 1 && args[0].equalsIgnoreCase("datapack")) {
            try {
                if(args.length == 2 && args[1].equalsIgnoreCase("list")) {
                    sender.sendMessage("Terra2 datapacks: " + datapacks.list());
                } else if((args.length == 3 || args.length == 4) && args[1].equalsIgnoreCase("inspect")) {
                    var reader = datapacks.read(args[2]); var inspection = reader.inspect();
                    sender.sendMessage("Dimensões encontradas: " + inspection.dimensions());
                    sender.sendMessage("Recursos não suportados (" + inspection.unsupported().size() + "): "
                        + inspection.unsupported().stream().sorted().limit(10).toList());
                    if(args.length == 4) {
                        var definition = reader.flat(args[3]);
                        sender.sendMessage("Conversão flat validada: " + definition.dimension() + "; SHA-256: " + definition.fingerprint());
                    } else sender.sendMessage("Para validar a conversão: /terra2 datapack inspect " + args[2] + " <namespace:dimension>");
                } else sender.sendMessage("Uso: /terra2 datapack list | /terra2 datapack inspect <arquivo> [namespace:dimension]");
            } catch(Exception error) {
                sender.sendMessage("Datapack recusado: " + error.getMessage());
                logger.warn("Datapack inspection refused: {}", error.getMessage());
            }
            return true;
        }
        if(args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage(message("help"));
            return true;
        }
        try {
            reloadGenerationSettings();
            var pending = platform.getRawConfigRegistry().discoveredSources().stream()
                .filter(source -> source.status().equals("RESTART_REQUIRED")).map(source -> source.manifestId()).toList();
            if(!pending.isEmpty()) sender.sendMessage(message("restart-packs", pending));
            sender.sendMessage(message("reloaded"));
        } catch(Exception e) {
            sender.sendMessage(message("failed", e.getMessage()));
            logger.error("Could not reload Terra2 generation settings", e);
        }
        return true;
    }

    private void captureMultiverseCommand(String command, String sender) {
        String label = command.stripLeading().split("\\s+", 2)[0].replaceFirst("^/", "").toLowerCase(java.util.Locale.ROOT);
        int namespace = label.lastIndexOf(':');
        if(namespace >= 0) label = label.substring(namespace + 1);
        if(!label.equals("mv") && !label.equals("multiverse")) return;
        if(consoleCapture == null) return;
        try { consoleCapture.start(command, sender); }
        catch(java.io.IOException error) { logger.error("Could not capture Multiverse command", error); }
    }

    private String packResolutionDiagnostics() {
        String converted;
        try { converted = terraPacks.list().toString(); } catch(java.io.IOException error) { converted = error.toString(); }
        return "Searched Community Packs: " + getDataFolder().toPath().resolve("packs")
            + "\nSearched TerraPacks: " + getDataFolder().toPath().resolve("terrapacks")
            + "\nAvailable Community Packs: " + platform.getConfigRegistry().keys()
            + "\nAvailable TerraPacks: " + converted
            + "\n" + platform.getRawConfigRegistry().discoveryDiagnostics();
    }
    private org.terra2.pack.PackResolver<ConfigPack, org.terra2.pack.TerraPack> packResolver() {
        return new org.terra2.pack.PackResolver<>(platform.getConfigRegistry()::getByID,
            platform.getRawConfigRegistry()::assertSourceAvailable, terraPacks::contains, terraPacks::load, this::packResolutionDiagnostics);
    }
    private record Composition(String selection, ConfigPack legacy, java.util.List<org.terra2.pack.TerraPack> packs, String version) {}
    private Composition composition(YamlConfiguration settings, String world) throws java.io.IOException {
        var ids = com.dfsek.terra.bukkit.util.GenerationSettings.packIds(settings, world);
        if(ids.isEmpty()) throw new IllegalArgumentException("No packs selected for " + world);
        ConfigPack legacy = null; var converted = new java.util.ArrayList<org.terra2.pack.TerraPack>();
        for(int index = 0; index < ids.size(); index++) {
            String selected = ids.get(index);
            var resolved = packResolver().resolve(selected);
            logger.info("Requested Pack ID: {}; Resolution Backend: {}", selected, resolved.backend());
            if(resolved.backend() == org.terra2.pack.PackResolver.Backend.COMMUNITY) {
                if(index != 0 || legacy != null) throw new IllegalArgumentException("Only the first pack can be a legacy terrain base: " + selected);
                legacy = resolved.community();
            } else converted.add(resolved.terraPack());
        }
        org.terra2.pack.TerraPackStore.validateComposition(converted, legacy != null);
        if(legacy == null && (converted.isEmpty() || converted.getFirst().terrain() == null))
            throw new IllegalArgumentException("The first TerraPack must provide terrain");
        String version = (legacy == null ? "" : legacy.getVersion() + "+")
            + String.join("+", converted.stream().map(org.terra2.pack.TerraPack::fingerprint).toList());
        return new Composition(String.join(";", ids), legacy, java.util.List.copyOf(converted), version);
    }
    public synchronized void reloadGenerationSettings() throws Exception {
        var next = com.dfsek.terra.bukkit.util.GenerationSettings.load(new File(getDataFolder(), "terra2-settings.yml"));
        var discovery = platform.getRawConfigRegistry().discoverForReload(platform);
        for(var source : discovery) if(source.status().equals("RESTART_REQUIRED"))
            logger.warn("Community Pack discovered: {}; server restart required: {}", source.manifestId(), source.path());
        var applyLoot = validateGenerationSettings(next);
        var nextClimate = com.dfsek.terra.bukkit.util.TerraWorldClimateService.prepare(next, primaryWorldName);
        generationSettings = next;
        if(climateService != null) climateService.apply(nextClimate);
        if(applyLoot != null) applyLoot.run();
    }
    private Runnable validateGenerationSettings(YamlConfiguration next) throws Exception {
        for(var binding : biomePolicies.entrySet()) binding.getValue().validateReload(next, binding.getKey());
        var worlds = next.getConfigurationSection("worlds");
        for(String world : worlds.getKeys(false)) {
            if(next.isString("worlds." + world + ".datapack")) {
                if(generatorMap.containsKey(world)) throw new IllegalArgumentException("Cannot replace active Terra composition: " + world);
                continue;
            }
            var selected = composition(next, world);
            validateWorldComposition(world, selected);
        }
        datapacks.validateReload(next);
        return lootManager == null ? null : lootManager.prepareReload(next);
    }
    private void validateWorldComposition(String world, Composition selected) {
        if(generatorMap.containsKey(world) && (!selected.selection().equals(generatorPacks.get(world)) ||
            (compositionVersions.containsKey(world) && !selected.version().equals(compositionVersions.get(world)))))
            throw new IllegalArgumentException("Cannot replace active TerraPack composition: " + world);
        if(datapacks.hasWorld(world)) datapacks.validatePackReload(world, selected.selection(), selected.packs());
    }
    public void assertLegacyGenerationAuthorized(String worldName, String baseId) {
        var ids = com.dfsek.terra.bukkit.util.GenerationSettings.packIds(generationSettings, worldName);
        if(ids.isEmpty() || !platform.getConfigRegistry().getByID(ids.getFirst()).orElseThrow().getID().equals(baseId))
            throw new IllegalArgumentException("Unauthorized terrain base: " + worldName);
        assertGenerationAuthorized(worldName, "PACKS");
    }

    public boolean repairNaturalBiomeFallback() {
        return generationSettings.getBoolean("biome-recovery.repair-plains-fallback", false);
    }

    public void assertGenerationAuthorized(String worldName, String id) {
        YamlConfiguration settings = generationSettings;
        if(settings == null || !settings.getBoolean("generation.enabled", false)) {
            throw new IllegalStateException("Terra2 generation is disabled; refusing generator request for " + worldName);
        }
        String authorizedPack = settings.isString("worlds." + worldName + ".datapack") ? "DATAPACK"
            : com.dfsek.terra.bukkit.util.GenerationSettings.packSelection(settings, worldName);
        boolean configuredPacks = !settings.isString("worlds." + worldName + ".datapack") && !authorizedPack.isEmpty();
        if(!(id.equals("PACKS") && configuredPacks) && !id.equals(authorizedPack)) {
            throw new IllegalArgumentException("World/pack pair is not authorized: " + worldName + "/" + id);
        }
        if(settings.getStringList("generation.protected-worlds").stream()
                .anyMatch(name -> name.equalsIgnoreCase(worldName))) {
            throw new IllegalArgumentException("Terra2 refuses generation in protected world " + worldName);
        }
        if(primaryWorldName == null || worldName.equalsIgnoreCase(primaryWorldName)
                || worldName.equalsIgnoreCase(primaryWorldName + "_nether")
                || worldName.equalsIgnoreCase(primaryWorldName + "_the_end")) {
            throw new IllegalArgumentException("Terra2 refuses generation in the primary world or its vanilla dimensions");
        }
        org.bukkit.World loaded = Bukkit.getWorld(worldName);
        if(loaded != null && java.util.Set.of("minecraft:overworld", "minecraft:the_nether", "minecraft:the_end")
                .contains(loaded.getKey().toString())) {
            throw new IllegalArgumentException("Terra2 refuses generation in vanilla dimension " + loaded.getKey());
        }
    }

    public AsyncScheduler getAsyncScheduler() {
        return asyncScheduler;
    }

    public GlobalRegionScheduler getGlobalRegionScheduler() {
        return globalRegionScheduler;
    }
}
