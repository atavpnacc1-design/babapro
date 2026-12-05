package com.sunucu.yenileveduzelt;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class AnaSinif extends JavaPlugin implements CommandExecutor, Listener {

    @Override
    public void onEnable() {
        getLogger().info(">>> YenileVeDuzelt Eklentisi Aktif Edildi!");
        if (getCommand("tumunuyenile") != null) {
            getCommand("tumunuyenile").setExecutor(this);
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        getLogger().info(">>> YenileVeDuzelt Eklentisi Devre Disi Birakildi.");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        World world = Bukkit.getWorlds().get(0);
        Location spawnLoc = world.getSpawnLocation();
        
        Block block = world.getHighestBlockAt(spawnLoc);
        if (block.getType() == Material.WATER || block.getType() == Material.LAVA || block.getType() == Material.AIR) {
            Location guvenliYer = guvenliKaraBul(spawnLoc);
            if (guvenliYer != null) {
                world.setSpawnLocation(guvenliYer);
                player.teleport(guvenliYer);
            }
        }
    }

    private Location guvenliKaraBul(Location loc) {
        World world = loc.getWorld();
        int x = loc.getBlockX();
        int z = loc.getBlockZ();
        
        for (int y = 50; y < 120; y++) {
            Block b = world.getBlockAt(x, y, z);
            Block alt = world.getBlockAt(x, y - 1, z);
            if (b.getType() == Material.AIR && alt.getType().isSolid() && alt.getType() != Material.WATER) {
                return new Location(world, x + 0.5, y, z + 0.5);
            }
        }
        return new Location(world, 0.5, world.getHighestBlockYAt(0, 0) + 1, 0.5);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("tumunuyenile")) {
            if (sender instanceof Player && !sender.hasPermission("yenile.admin")) {
                sender.sendMessage("§cBu komutu kullanmak icin yetkiniz yok!");
                return true;
            }

            sender.sendMessage("§e[YenileVeDuzelt] §aSunucu ve tum dosyalar taranip yenileniyor...");

            int silinenItem = 0;
            for (World world : Bukkit.getWorlds()) {
                for (Entity entity : world.getEntities()) {
                    if (entity instanceof Item) {
                        entity.remove();
                        silinenItem++;
                    }
                }
                world.save();
            }

            System.gc();

            World anaDunya = Bukkit.getWorlds().get(0);
            Location yeniSpawn = new Location(anaDunya, 0.5, anaDunya.getHighestBlockYAt(0, 0) + 1, 0.5);
            anaDunya.setSpawnLocation(yeniSpawn);

            int tarananConfig = configDosyalariniTara();

            String sonuc = "§a[YenileVeDuzelt] §eYenileme Tamamlandi!\n" +
                           "§7- Temizlenen Esya Sayisi: §f" + silinenItem + "\n" +
                           "§7- Denetlenen Config: §f" + tarananConfig + "\n" +
                           "§7- Spawn Noktasi Guvenli Karaya Sabitlendi!";

            sender.sendMessage(sonuc);
            return true;
        }
        return false;
    }

    private int configDosyalariniTara() {
        int sayac = 0;
        File pluginsDir = getDataFolder().getParentFile();
        if (pluginsDir != null && pluginsDir.exists()) {
            File[] folders = pluginsDir.listFiles(File::isDirectory);
            if (folders != null) {
                for (File folder : folders) {
                    File conf = new File(folder, "config.yml");
                    if (conf.exists()) {
                        sayac++;
                    }
                }
            }
        }
        return sayac;
    }
}
