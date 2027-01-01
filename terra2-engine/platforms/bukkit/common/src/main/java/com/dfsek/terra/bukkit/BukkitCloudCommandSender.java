package com.dfsek.terra.bukkit;

import java.util.Objects;
import java.util.Optional;
import com.dfsek.terra.api.command.CommandSender;
import com.dfsek.terra.api.entity.Entity;
import com.dfsek.terra.api.entity.Player;
import com.dfsek.terra.bukkit.world.BukkitAdapter;

/** Sender mapping for Cloud's Bukkit backend; permission checks retain the original sender. */
public final class BukkitCloudCommandSender implements CommandSender {
    private final org.bukkit.command.CommandSender sender;

    public BukkitCloudCommandSender(org.bukkit.command.CommandSender sender) {
        this.sender = Objects.requireNonNull(sender);
    }

    @Override public void sendMessage(String message) {
        sender.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', message));
    }

    @Override public Optional<Entity> getEntity() {
        var executor = sender instanceof org.bukkit.command.ProxiedCommandSender proxy ? proxy.getCallee() : sender;
        return executor instanceof org.bukkit.entity.Entity entity ? Optional.of(BukkitAdapter.adapt(entity)) : Optional.empty();
    }

    @Override public Optional<Player> getPlayer() {
        return sender instanceof org.bukkit.entity.Player player ? Optional.of(BukkitAdapter.adapt(player)) : Optional.empty();
    }

    @Override public org.bukkit.command.CommandSender getHandle() { return sender; }
}
