package com.tutien;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.concurrent.ThreadLocalRandom;

public class CultivationManager {

    public static class Data {
        public int realm;   // 0..19
        public int stage;   // 0..3
        public long exp;
    }

    private final NamespacedKey kRealm, kStage, kExp;

    public CultivationManager(TuTienPlugin plugin) {
        kRealm = new NamespacedKey(plugin, "realm");
        kStage = new NamespacedKey(plugin, "stage");
        kExp = new NamespacedKey(plugin, "exp");
    }

    public Data get(Player p) {
        PersistentDataContainer pdc = p.getPersistentDataContainer();
        Data d = new Data();
        d.realm = pdc.getOrDefault(kRealm, PersistentDataType.INTEGER, 0);
        d.stage = pdc.getOrDefault(kStage, PersistentDataType.INTEGER, 0);
        d.exp = pdc.getOrDefault(kExp, PersistentDataType.LONG, 0L);
        return d;
    }

    public void save(Player p, Data d) {
        PersistentDataContainer pdc = p.getPersistentDataContainer();
        pdc.set(kRealm, PersistentDataType.INTEGER, d.realm);
        pdc.set(kStage, PersistentDataType.INTEGER, d.stage);
        pdc.set(kExp, PersistentDataType.LONG, d.exp);
    }

    /** Tu vi cần để đạt đại viên mãn của tiểu cảnh giới hiện tại. */
    public long expNeeded(int realm, int stage) {
        return 100L * (realm + 1) * (realm + 1) * (stage + 1);
    }

    public String title(Data d) {
        return Realm.of(d.realm).display() + " - " + Realm.STAGES[d.stage];
    }

    public String worldName(Data d) {
        if (d.realm >= Realm.TIEN_GIOI_MIN) return "Tiên Giới";
        if (d.realm >= Realm.THUONG_GIOI_MIN) return "Thượng Giới";
        return "Hạ Giới";
    }

    public double damageMultiplier(Data d) {
        return 1.0 + d.realm * 0.15 + d.stage * 0.03;
    }

    public void applyStats(Player p, boolean heal) {
        Data d = get(p);
        AttributeInstance hp = p.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (hp != null) {
            hp.setBaseValue(20 + d.realm * 4 + d.stage);
            if (heal) p.setHealth(hp.getValue());
        }
        Component name = Component.text("[" + Realm.of(d.realm).display() + "] ", NamedTextColor.GOLD)
                .append(Component.text(p.getName(), NamedTextColor.WHITE));
        p.displayName(name);
        p.playerListName(name);
    }

    public void addExp(Player p, long amount) {
        Data d = get(p);
        long need = expNeeded(d.realm, d.stage);
        if (d.exp >= need) return;
        d.exp = Math.min(need, d.exp + amount);
        save(p, d);
        if (d.exp >= need) {
            p.sendMessage(Component.text("Tu vi đã đầy! Dùng /tutien dotpha để đột phá.", NamedTextColor.AQUA));
        }
    }

    public void breakthrough(Player p) {
        Data d = get(p);
        long need = expNeeded(d.realm, d.stage);
        if (d.exp < need) {
            p.sendMessage(Component.text("Tu vi chưa đủ: " + d.exp + "/" + need, NamedTextColor.RED));
            return;
        }
        if (d.stage < 3) {
            d.stage++;
            d.exp = 0;
            save(p, d);
            applyStats(p, true);
            p.sendMessage(Component.text("Đột phá thành công! Hiện tại: " + title(d), NamedTextColor.GREEN));
            return;
        }
        if (d.realm >= Realm.values().length - 1) {
            p.sendMessage(Component.text("Ngươi đã đứng ở đỉnh cao nhất của đại đạo!", NamedTextColor.LIGHT_PURPLE));
            return;
        }
        // Đột phá đại cảnh giới có tỉ lệ thất bại
        double chance = Math.max(0.3, 0.95 - d.realm * 0.04);
        p.getWorld().strikeLightningEffect(p.getLocation());
        if (ThreadLocalRandom.current().nextDouble() < chance) {
            d.realm++;
            d.stage = 0;
            d.exp = 0;
            save(p, d);
            applyStats(p, true);
            Bukkit.broadcast(Component.text(p.getName() + " đã đột phá lên " + Realm.of(d.realm).display() + "!",
                    NamedTextColor.GOLD));
        } else {
            d.exp = (long) (d.exp * 0.7);
            save(p, d);
            double dmg = Math.min(6.0, p.getHealth() - 1);
            if (dmg > 0) p.damage(dmg);
            p.sendMessage(Component.text("Đột phá thất bại! Tu vi tổn thất 30%. Tỉ lệ thành công là "
                    + (int) (chance * 100) + "%.", NamedTextColor.RED));
        }
    }
}
