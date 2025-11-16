
package me.test.ultimate;

import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class UltimateStressPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("UltimateStressPlugin Enabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!cmd.getName().equalsIgnoreCase("ustress")) return false;

        if (args.length == 0) {
            sender.sendMessage("§cCommands:");
            sender.sendMessage("§e/ustress mobs <amount>");
            sender.sendMessage("§e/ustress chunks <radius>");
            sender.sendMessage("§e/ustress redstone");
            sender.sendMessage("§e/ustress killall");
            return true;
        }

        if (args[0].equalsIgnoreCase("mobs")) {
            if (args.length != 2) {
                sender.sendMessage("§cUsage: /ustress mobs <amount>");
                return true;
            }
            int amount = Integer.parseInt(args[1]);
            spawnMobs(sender, amount);
            return true;
        }

        if (args[0].equalsIgnoreCase("chunks")) {
            if (args.length != 2) {
                sender.sendMessage("§cUsage: /ustress chunks <radius>");
                return true;
            }
            int radius = Integer.parseInt(args[1]);
            loadChunks(sender, radius);
            return true;
        }

        if (args[0].equalsIgnoreCase("redstone")) {
            spawnRedstoneMachine(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("killall")) {
            int killed = 0;
            for (World w : Bukkit.getWorlds()) {
                killed += w.getEntities().size();
                w.getEntities().forEach(e -> e.remove());
            }
            sender.sendMessage("§aRemoved " + killed + " entities.");
            return true;
        }

        return true;
    }

    private void spawnMobs(CommandSender sender, int amount) {
        Location loc = getLocation(sender);
        World world = loc.getWorld();
        for (int i = 0; i < amount; i++) {
            Zombie z = (Zombie) world.spawnEntity(loc, EntityType.ZOMBIE);
            z.setCustomName("§cStressMob_" + i);
        }
        sender.sendMessage("§aSpawned " + amount + " mobs.");
    }

    private void loadChunks(CommandSender sender, int radius) {
        Location loc = getLocation(sender);
        World world = loc.getWorld();
        int cx = loc.getChunk().getX();
        int cz = loc.getChunk().getZ();

        new BukkitRunnable() {
            int r = -radius;

            @Override
            public void run() {
                if (r > radius) {
                    sender.sendMessage("§aChunks Loaded.");
                    cancel();
                    return;
                }
                for (int x = -radius; x <= radius; x++) {
                    world.getChunkAt(cx + x, cz + r).load(true);
                }
                r++;
            }
        }.runTaskTimer(this, 1, 1);

        sender.sendMessage("§eLoading " + ((radius*2)+1)*((radius*2)+1) + " chunks...");
    }

    private void spawnRedstoneMachine(CommandSender sender) {
        Location loc = getLocation(sender);

        World w = loc.getWorld();
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();

        // Lag machine: pistons + redstone clocks
        w.getBlockAt(x, y, z).setType(Material.REDSTONE_BLOCK);
        w.getBlockAt(x + 1, y, z).setType(Material.PISTON);
        w.getBlockAt(x + 2, y, z).setType(Material.REDSTONE_TORCH);
        w.getBlockAt(x + 1, y, z + 1).setType(Material.REDSTONE_WIRE);
        w.getBlockAt(x + 1, y, z - 1).setType(Material.REDSTONE_WIRE);

        sender.sendMessage("§cRedstone Stress Machine spawned!");
    }

    private Location getLocation(CommandSender sender) {
        if (sender instanceof Player) return ((Player) sender).getLocation();
        return Bukkit.getWorlds().get(0).getSpawnLocation();
    }
}
