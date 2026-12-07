package com.tutien;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class TuTienPlugin extends JavaPlugin {
    public static final String THUONG_GIOI = "thuong_gioi";
    public static final String TIEN_GIOI = "tien_gioi";

    private CultivationManager manager;

    @Override
    public void onEnable() {
        manager = new CultivationManager(this);

        // Tạo 2 thế giới: Thượng Giới và Tiên Giới (Hạ Giới = thế giới chính)
        new WorldCreator(THUONG_GIOI).createWorld();
        new WorldCreator(TIEN_GIOI).createWorld();

        TuTienCommand cmd = new TuTienCommand(this);
        getCommand("tutien").setExecutor(cmd);
        getCommand("tutien").setTabCompleter(cmd);
        getServer().getPluginManager().registerEvents(new TuTienListener(this), this);

        // Mỗi giây: người chơi giữ Shift sẽ ngồi thiền hấp thu linh khí
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!p.isSneaking()) continue;
                CultivationManager.Data d = manager.get(p);
                long gain = 2 + d.realm * 2L;
                manager.addExp(p, gain);
                d = manager.get(p);
                p.sendActionBar(Component.text("Thiền định... Tu vi " + d.exp + "/"
                        + manager.expNeeded(d.realm, d.stage), NamedTextColor.AQUA));
            }
        }, 20L, 20L);

        getLogger().info("Tu Tien da bat!");
    }

    public CultivationManager manager() { return manager; }

    public World haGioi() { return Bukkit.getWorlds().get(0); }

    public boolean canEnter(Player p, String worldName) {
        int realm = manager.get(p).realm;
        if (worldName.equals(THUONG_GIOI)) return realm >= Realm.THUONG_GIOI_MIN;
        if (worldName.equals(TIEN_GIOI)) return realm >= Realm.TIEN_GIOI_MIN;
        return true;
    }
}
