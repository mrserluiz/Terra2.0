package com.dfsek.terra.bukkit.compatibility;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.zip.*;

/** Independent compressed copy; the enclosed chunk payload includes its own CRC. */
final class BiomeRecoveryFiles {
    private BiomeRecoveryFiles() {}

    static byte[] read(Path file) throws IOException {
        try(var in = new GZIPInputStream(Files.newInputStream(file))) {
            byte[] data = in.readNBytes(BiomeIdentityChunk.MAX_BYTES + 1);
            BiomeIdentityChunk.decode(data);
            return data;
        } catch(NoSuchFileException missing) {
            return null;
        }
    }

    static void write(Path file, byte[] data) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), ".biome-", ".tmp");
        try {
            try(var out = new GZIPOutputStream(Files.newOutputStream(temp))) { out.write(data); }
            try(var channel = FileChannel.open(temp, StandardOpenOption.WRITE)) { channel.force(true); }
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temp); }
    }
}
