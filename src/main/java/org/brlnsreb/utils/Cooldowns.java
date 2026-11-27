package org.brlnsreb.utils;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.brlnsreb.BrlnsReb;
import org.powernukkitx.Player;

public class Cooldowns {

    private static final Map<UUID, Map<Object, Long>> cooldowns = new ConcurrentHashMap<>();
    private static final Object defaultObj = new Object();

    public static void init() {
        BrlnsReb.getScheduler().scheduleDelayedRepeatingTask(() -> {
            long now = System.currentTimeMillis();
            
            cooldowns.forEach((uuid, timers) -> {
                timers.values().removeIf(expiryTime -> expiryTime <= now);
            });
            
            cooldowns.values().removeIf(Map::isEmpty);
            
        }, 3*60*20, 3*60*20);
    }

    public static void add(Player player, long durationMillis) { add(player.getUUID(), defaultObj, durationMillis); }
    public static void add(UUID uuid, long durationMillis) { add(uuid, defaultObj, durationMillis); }
    public static void add(Player player, Object key, long durationMillis) { add(player.getUUID(), key, durationMillis); }
    public static void add(UUID uuid, Object key, long durationMillis) {
        long expiryTime = System.currentTimeMillis() + durationMillis;
        cooldowns.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>()).put(key, expiryTime);
    }

    public static boolean check(Player player) { return check(player.getUUID(), defaultObj); }
    public static boolean check(UUID uuid) { return check(uuid, defaultObj); }
    public static boolean check(Player player, Object key) { return check(player.getUUID(), key); }
    public static boolean check(UUID uuid, Object key) {
        Map<Object, Long> timers = cooldowns.get(uuid);
        if (timers == null) return false;

        Long expiryTime = timers.get(key);
        if (expiryTime == null) return false;

        if (expiryTime <= System.currentTimeMillis()) {
            timers.remove(key);
            return false;
        }

        return true;
    }

    public static boolean checkOrAdd(Player player, long durationMillis) { return checkOrAdd(player.getUUID(), defaultObj, durationMillis); }
    public static boolean checkOrAdd(UUID uuid, long durationMillis) { return checkOrAdd(uuid, defaultObj, durationMillis); }
    public static boolean checkOrAdd(Player player, Object key, long durationMillis) { return checkOrAdd(player.getUUID(), key, durationMillis); }
    public static boolean checkOrAdd(UUID uuid, Object key, long durationMillis) {
        if (check(uuid, key)) return true;
        add(uuid, key, durationMillis);
        return false;
    }

    public static int getRemainingSeconds(Player player) { return getRemainingSeconds(player, defaultObj); }
    public static int getRemainingSeconds(Player player, Object key) {
        return (int) (getRemainingTime(player.getUUID(), key) * 0.001);
    }

    public static long getRemainingTime(Player player) { return getRemainingTime(player.getUUID(), defaultObj); }
    public static long getRemainingTime(UUID uuid) { return getRemainingTime(uuid, defaultObj); }
    public static long getRemainingTime(Player player, Object key) { return getRemainingTime(player.getUUID(), key); }
    public static long getRemainingTime(UUID uuid, Object key) {
        Map<Object, Long> timers = cooldowns.get(uuid);
        if (timers == null) return 0;

        Long expiryTime = timers.get(key);
        if (expiryTime == null) return 0;

        long remaining = expiryTime - System.currentTimeMillis();
        return remaining >= 0 ? remaining : -1;
    }

    public static void removeCooldown(Player player) { removeCooldown(player.getUUID(), defaultObj); }
    public static void removeCooldown(UUID uuid) { removeCooldown(uuid, defaultObj); }
    public static void removeCooldown(Player player, Object key) { removeCooldown(player.getUUID(), key); }
    public static void removeCooldown(UUID uuid, Object key) {
        Map<Object, Long> timers = cooldowns.get(uuid);
        if (timers != null) {
            timers.remove(key);
        }
    }

    public static Map<Object, Long> getCooldownsOn(Player player) { return getCooldownsOn(player.getUUID()); }
    public static Map<Object, Long> getCooldownsOn(UUID uuid) {
        return cooldowns.get(uuid);
    }

    public static void onServerLeave(Player player) {
        cooldowns.remove(player.getUUID());
    }

    public static long secondsToMs(double seconds) {
        return (long) (1000.0 * seconds);
    }

    public static int msToTicks(long ms) {
        return (int) (ms / 50);
    }
    
}
