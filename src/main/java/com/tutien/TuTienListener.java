package com.tutien;

import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class TuTienListener implements Listener {
    private final TuTienPlugin plugin;
    private final CultivationManager mgr;

    public TuTienListener(TuTienPlugin plugin) {
        this.plugin = plugin;
        this.mgr = plugin.manager();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        mgr.applyStats(e.getPlayer(), false);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        plugin.getServer().getScheduler().runTask(plugin, () -> mgr.applyStats(e.getPlayer(), true));
    }

    /** Giết quái nhận tu vi = máu tối đa của quái. */
    @EventHandler
    public void onKill(EntityDeathEvent e) {
        Player killer = e.getEntity().getKiller();
        if (killer == null || e.getEntity() instanceof Player) return;
        double hp = e.getEntity() instanceof LivingEntity le && le.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH) != null
                ? le.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue() : 4;
        mgr.addExp(killer, Math.max(1, (long) hp));
    }

    /** Cảnh giới càng cao, sát thương càng lớn. */
    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player p) {
            e.setDamage(e.getDamage() * mgr.damageMultiplier(mgr.get(p)));
        }
    }

    /** Chặn người chưa đủ cảnh giới vào Thượng Giới / Tiên Giới bằng cách khác (portal, tp...). */
    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent e) {
        Player p = e.getPlayer();
        if (p.hasPermission("tutien.admin")) return;
        String w = p.getWorld().getName();
        if (!plugin.canEnter(p, w)) {
            p.teleport(plugin.haGioi().getSpawnLocation());
            p.sendMessage(Component.text("Cảnh giới của ngươi chưa đủ để ở giới này!", NamedTextColor.RED));
        }
    }
}
