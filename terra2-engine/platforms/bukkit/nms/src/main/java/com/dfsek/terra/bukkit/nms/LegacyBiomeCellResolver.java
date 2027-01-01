package com.dfsek.terra.bukkit.nms;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;

/** Keep the Terra pack's 4x4x4 identity grid in Paper 26.4's per-block biome storage.
 * Vanilla's new baked biome jitter would otherwise disagree with the persisted identity grid. */
final class LegacyBiomeCellResolver extends BiomeManager {
    private final NoiseBiomeResolver source;

    LegacyBiomeCellResolver(NoiseBiomeResolver source, long worldSeed) {
        super(source, BiomeManager.obfuscateSeed(worldSeed));
        this.source = source;
    }

    @Override public Holder<Biome> getBiome(int x, int y, int z) {
        return source.getNoiseBiome(x >> 2, y >> 2, z >> 2);
    }

    @Override public PalettedContainer<Holder<Biome>> fillSection(PalettedContainerRO<Holder<Biome>> previous,
                                                                 int minX, int minY, int minZ) {
        // Sample 64 original cells per section, rather than recomputing noise 4096 times.
        var cells = new java.util.ArrayList<Holder<Biome>>(64);
        for(int y = 0; y < 4; y++) for(int z = 0; z < 4; z++) for(int x = 0; x < 4; x++)
            cells.add(source.getNoiseBiome((minX >> 2) + x, (minY >> 2) + y, (minZ >> 2) + z));
        BiomeResolver dense = (x, y, z) -> cells.get((((y & 15) >> 2) * 4 + ((z & 15) >> 2)) * 4 + ((x & 15) >> 2));
        return dense.fillSection(previous, minX, minY, minZ);
    }
}
