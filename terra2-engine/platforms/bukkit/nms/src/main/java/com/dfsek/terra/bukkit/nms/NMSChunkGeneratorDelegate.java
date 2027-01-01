package com.dfsek.terra.bukkit.nms;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;

import com.dfsek.terra.api.config.ConfigPack;
import com.dfsek.terra.api.world.biome.generation.BiomeProvider;
import com.dfsek.terra.api.world.info.WorldProperties;
import com.dfsek.terra.bukkit.config.PreLoadCompatibilityOptions;
import com.dfsek.terra.bukkit.world.BukkitWorldProperties;
import com.dfsek.terra.bukkit.world.block.data.BukkitBlockState;


public class NMSChunkGeneratorDelegate extends ChunkGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(NMSChunkGeneratorDelegate.class);
    private static final net.minecraft.world.level.biome.BiomeGenerationSettings NO_VANILLA_FEATURES =
        new net.minecraft.world.level.biome.BiomeGenerationSettings.PlainBuilder().build();
    private final com.dfsek.terra.api.world.chunk.generation.ChunkGenerator delegate;

    private final ChunkGenerator vanilla;
    private final NMSBiomeProvider terraBiomes;
    private final ConfigPack pack;
    private final NativeWorldExecutor nativeExecutor;
    private volatile net.minecraft.world.level.chunk.ChunkGeneratorStructureState nativeState;

    private final long seed;

    public NMSChunkGeneratorDelegate(ChunkGenerator vanilla, ConfigPack pack, NMSBiomeProvider biomeProvider, long seed,
                                     com.dfsek.terra.api.world.chunk.generation.ChunkGenerator generator) {
        this(vanilla, pack, biomeProvider, seed, generator, null);
    }
    public NMSChunkGeneratorDelegate(ChunkGenerator vanilla, ConfigPack pack, NMSBiomeProvider biomeProvider, long seed,
                                     com.dfsek.terra.api.world.chunk.generation.ChunkGenerator generator, NativeWorldExecutor nativeExecutor) {
        super(biomeProvider, holder -> (biomeProvider.vanillaCompatible() || !pack.getContext().get(PreLoadCompatibilityOptions.class).vanillaFeatures()) ? NO_VANILLA_FEATURES : holder.value().getGenerationSettings());
        this.terraBiomes = biomeProvider;
        this.nativeExecutor = nativeExecutor;
        this.delegate = generator;
        this.vanilla = vanilla;
        this.pack = pack;
        this.seed = seed;
    }

    @Override
    protected @NotNull MapCodec<? extends ChunkGenerator> codec() {
        return MapCodec.assumeMapUnsafe(ChunkGenerator.CODEC);
    }

    @Override
    public CompletableFuture<ChunkAccess> createBiomes(net.minecraft.world.level.biome.NoiseBiomeResolver resolver,
                                                        RandomState random, ChunkAccess chunk) {
        // Paper 26.4 stores biome IDs per block. Keep legacy pack identities and sidecars coherent.
        chunk.fillBiomes(new LegacyBiomeCellResolver(resolver, seed));
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(@NotNull WorldGenLevel world, @NotNull ChunkAccess chunk,
                                     @NotNull StructureManager structureAccessor) {
        if(!pack.getContext().get(PreLoadCompatibilityOptions.class).vanillaFeatures()) {
            // Paper's false flag skips native decoration but still executes Bukkit populators.
            // Returning here would also suppress Terra's own vegetation and structure stages.
            super.applyBiomeDecoration(world, chunk, structureAccessor, false);
            return;
        }
        if(nativeExecutor == null && !terraBiomes.vanillaCompatible()) vanilla.applyBiomeDecoration(world, chunk, structureAccessor);
        else { if(nativeExecutor != null) nativeExecutor.verify(world.getLevel()); super.applyBiomeDecoration(world, chunk, structureAccessor); }
    }

    @Override public CompletableFuture<ChunkAccess> createStructures(net.minecraft.core.HolderGetter.Provider registries,
        net.minecraft.world.level.chunk.ChunkGeneratorStructureState original, StructureManager manager,
        ChunkAccess chunk, net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager templates,
        net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
        if(!pack.getContext().get(PreLoadCompatibilityOptions.class).vanillaStructures()) return CompletableFuture.completedFuture(chunk);
        if(nativeExecutor == null) return super.createStructures(registries, original, manager, chunk, templates, dimension)
            .thenApply(generated -> { recordStarts(manager, generated); return generated; });
        var level = manager.level.getMinecraftWorld(); nativeExecutor.verify(level);
        var state = nativeState;
        if(state == null) synchronized(this) {
            state = nativeState;
            if(state == null) nativeState = state = nativeExecutor.placementState(level, this, original.randomState());
        }
        return super.createStructures(registries, state, manager, chunk, templates, dimension)
            .thenApply(generated -> { recordStarts(manager, generated); return generated; });
    }

    private void recordStarts(StructureManager manager, ChunkAccess chunk) {
        var world = manager.level.getMinecraftWorld().getWorld();
        var registry = manager.level.getMinecraftWorld().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
        chunk.getAllStarts().forEach((structure, start) -> {
            if(start.getPieces().isEmpty()) return;
            var resource = registry.getKey(structure); if(resource == null) return;
            String id = resource.toString();
            if(resource.getNamespace().equals("terra2")) {
                String[] parts = resource.getPath().split("/", 3);
                if(parts.length == 3) id = parts[1] + ":" + parts[2];
            }
            var box = start.getBoundingBox();
            com.dfsek.terra.bukkit.util.StructureIndex.record(world.getUID(), world.getSeed(), id,
                box.minX(), box.minY(), box.minZ(), "native");
        });
    }

    @Override
    public void spawnOriginalMobs(@NotNull WorldGenRegion region) {
        vanilla.spawnOriginalMobs(region);
    }

    @Override
    public int getGenDepth() {
        return vanilla.getGenDepth();
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(@NotNull ChunkAccess chunk, @NotNull Blender blender,
            @NotNull RandomState noiseConfig, @NotNull StructureManager structureAccessor,
            @NotNull WorldGenRegion region,
            java.util.Set<net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome>> biomes) {
        // 26.4's vanilla material builder collapses Bukkit noise blocks to SOLID/STONE.
        // Terra already owns density, carving and material palettes: write its terrain once,
        // then let Paper continue its normal structure/feature/light/save stages.
        return CompletableFuture.supplyAsync(() -> {
            var world = region.getLevel().getWorld();
            var data = new org.bukkit.craftbukkit.generator.CraftChunkData(world, chunk);
            var properties = new BukkitWorldProperties(world);
            try {
                delegate.generateChunkData(new com.dfsek.terra.bukkit.generator.BukkitProtoChunk(data), properties,
                    pack.getBiomeProvider(), chunk.getPos().x(), chunk.getPos().z());
            } catch(RuntimeException | LinkageError failed) {
                com.dfsek.terra.bukkit.util.GenerationReport.failure("native terrain " + chunk.getPos(), world.getName(), pack.getID(), failed);
                throw failed;
            } finally {
                data.breakLink();
            }
            var options = pack.getContext().get(PreLoadCompatibilityOptions.class);
            if(options.isBeard()) beard(structureAccessor, chunk, properties, pack.getBiomeProvider(), options);
            net.minecraft.world.level.levelgen.Heightmap.primeHeightmaps(chunk,
                java.util.EnumSet.of(Types.OCEAN_FLOOR_WG, Types.WORLD_SURFACE_WG));
            terraBiomes.persist(chunk);
            return chunk;
        }, io.papermc.paper.FeatureHooks.getWorldgenExecutor());
    }

    private void beard(StructureManager structureAccessor, ChunkAccess chunk, WorldProperties world, BiomeProvider biomeProvider,
                       PreLoadCompatibilityOptions compatibilityOptions) {
        Beardifier structureWeightSampler = Beardifier.forStructuresInChunk(structureAccessor, chunk.getPos());
        double threshold = compatibilityOptions.getBeardThreshold();
        double airThreshold = compatibilityOptions.getAirThreshold();
        int xi = chunk.getPos().x() << 4;
        int zi = chunk.getPos().z() << 4;
        for(int x = 0; x < 16; x++) {
            for(int z = 0; z < 16; z++) {
                int depth = 0;
                for(int y = world.getMaxHeight() - 1; y >= world.getMinHeight(); y--) {
                    double noise = structureWeightSampler.sampleValue(SamplerContext.EMPTY_UNCACHED,x + xi,y,z + zi);
                    if(noise > threshold) {
                        chunk.setBlockState(new BlockPos(x, y, z), ((CraftBlockData) ((BukkitBlockState) delegate
                            .getPalette(x + xi, y, z + zi, world, biomeProvider)
                            .get(depth, x + xi, y, z + zi, world.getSeed())).getHandle()).getState(), 0);
                        depth++;
                    } else if(noise < airThreshold) {
                        chunk.setBlockState(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 0);
                    } else {
                        depth = 0;
                    }
                }
            }
        }
    }

    @Override
    public int getSeaLevel() {
        return vanilla.getSeaLevel();
    }

    @Override
    public int getMinY() {
        return vanilla.getMinY();
    }

    @Override
    public int getFirstFreeHeight(int x, int z, @NotNull Types heightmap, @NotNull LevelHeightAccessor world,
                                  @NotNull RandomState noiseConfig) {
        WorldProperties properties = new NMSWorldProperties(seed, world);
        int y = properties.getMaxHeight();
        BiomeProvider biomeProvider = pack.getBiomeProvider();
        while(y > properties.getMinHeight() && !heightmap.isOpaque().test(
            ((CraftBlockData) delegate.getBlock(properties, x, y - 1, z, biomeProvider).getHandle()).getState())) y--;
        return y;
    }

    @Override
    public @NotNull NoiseColumn getBaseColumn(int x, int z, @NotNull LevelHeightAccessor world, @NotNull RandomState noiseConfig) {
        NoiseColumn column = new NoiseColumn(world.getMinY(), world.getHeight());
        WorldProperties properties = new NMSWorldProperties(seed, world);
        BiomeProvider biomeProvider = pack.getBiomeProvider();
        for(int y = properties.getMaxHeight() - 1; y >= properties.getMinHeight(); y--) {
            BlockState state = ((CraftBlockData) delegate.getBlock(properties, x, y, z, biomeProvider)
                .getHandle()).getState();
            int index = y - properties.getMinHeight();
            if(!state.getFluidState().isEmpty()) column.setFluid(index, state);
            else if(!state.isAir()) column.setSolid(index);
        }
        return column;
    }

    @Override
    public void addDebugScreenInfo(@NotNull java.util.function.BiConsumer<String, String> text, @NotNull RandomState noiseConfig, @NotNull BlockPos pos, @NotNull SamplerContext samplerContext) {

    }
}
