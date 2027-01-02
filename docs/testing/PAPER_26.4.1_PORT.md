# Paper 26.4.1 native adapter

Target: Paper 26.4.1 build 94 (beta), Java 25, Terra2 7.5.0-BETA. The 7.4.1 release remains for Paper 26.3.

| Surface | 26.4.1 adaptation |
| --- | --- |
| Terrain | Write Terra terrain/materials directly through CraftChunkData and prime worldgen heightmaps; the 26.4 vanilla material builder otherwise reduces custom Bukkit materials to stone. Preserve Paper feature/structure/light/save stages. buildTerrain no longer receives BiomeManager; NoiseColumn moves to levelgen and uses indexed solid/fluid cells. getFirstFreeHeight retains Terra palette predicates and the existing top-down query. |
| Biomes | BiomeSource returns NoiseBiomeResolver. ServerLevel caches a BiomeManager. LegacyBiomeCellResolver keeps original 4x4x4 pack cells coherent in the new per-block storage and in unloaded reads, without vanilla baked jitter. It samples only 64 source cells per section and expands them to 4096 stored values; failed binding still rolls back. |
| Structures | createStructures returns a CompletableFuture; record starts after completion. Structure.generate drops the reference count argument and may return null; preserve references explicitly. Placement state receives paperConfig(). |
| Registry graph | RegistryOps accepts HolderGetter.Provider directly; retain the private provider for forward references and per-pack scope. |
| Density | RandomState receives an explicit VerticalAnchor.Context. Aether density parity is still checked across seeds and gradients. |
| Templates | StructureTemplate.load is static and returns the loaded template; retain the return value in production and in the legacy data-fixer roundtrip test. |
| Loot | LootItemFunction delegates validation through Validatable; do not call removed getReferencedContextParams. Retain the original modifier and per-world fresh-loot interception. |
| Particles | Decode migrated particle SNBT with the native ParticleTypes codec and registry-aware NbtOps. |
| Commands | Cloud 2.0.1 native Brigadier mapper reflects the removed ArgumentTypeInfos class. Use its supported LegacyPaper/Bukkit backend with a Bukkit sender mapper and async completions, without patching the dependency. Permissions map back to the original sender. |

The wrapper and CI both use Gradle 9.7.1. Server downloads remain pinned and checksum-verified. Official Geyser validation targets 2.13.0 build 1359; no fork is compiled. Preview materials use ambientOcclusionExponent(1.0f), with a legacy boolean fallback, and GeometryComponent identifier minecraft:geometry.full_block instead of removed unitCube.

## Dense storage and old records

Sidecars and explicit overlays retain their existing 4x4x4 schema. SetBiomeCommand writes all 64 blocks, records all old values for rollback, and the restorer scans the complete cell, including a damaged corner with a correct anchor. Natural opt-in plains repair checks each individual block and preserves other biomes inside that same cell. This is an explicit legacy-pack compatibility policy for authorized Terra worlds, not a change to vanilla worlds or a new arbitrary per-block sidecar schema.

## Evidence and limits

A temporary diagnostic JAR rebuilt the changed adapter and startup classes against the official Paper server; it is not the release artifact. The HYDRAXIA and AETHER probes and the official Geyser protocol probe passed two boots locally. AETHER covered 2709 density points, 3321 stored biome cells, 31 land / 50 void columns and real vegetation, with no native structure starts. The HYDRAXIA biome probe passed: TERRA2_UNLOADED_RESOLVER_OK and TERRA2_BIOME_COMPAT_OK recovery=true, 1368 blocks compared. This checks custom/projection identities, unloaded reads, independent recovery and restart, rather than a visual client session.

The release must come from the full source CI, not the diagnostic JAR. Its status, source, artifact and digest belong in the release notes after validation. Retain generation authorization, protected worlds and the default-disabled plains repair. Native datapacks converted for an older DataVersion must be reconverted from their original source before use on 26.4.1.

## External FAWE diagnostic

Official FAWE 2.16.1 and 2.16.3 both fail startup on this pinned Paper build: NoSuchFieldError Registries.CONFIGURED_FEATURE. These upstream binaries are preserved unchanged. The Geyser baseline excludes them; TERRA2_TEST_FAWE=1 opts into the separate strict selection compatibility check. A baseline pass must not be reported as FAWE/player-selection approval. Geyser 2.13.0 may also log its own removed-Brigadier-mapper warning; that is distinct from the Terra command backend.

## Final full-source CI evidence

[Run 53157035136](https://github.com/mrserluiz/Terra2.0/actions/runs/53157035136) passed all five jobs on source `3d63ff5bb1495ce68083b3066ff7d793129158d0`. The official Geyser job alone was retried after an external download interruption; no binary was changed. Release artifact 18409191111 contains the full 14,023,288-byte engine JAR, SHA256 `7db0717959700abbd736449886ce41819e5c248c5fcae58c5100a9b336e61957`. This is the release binary, not the local diagnostic JAR. Dense biome generation/edit/corner recovery markers passed across restart. No production deployment or real Bedrock rendering session was performed.
