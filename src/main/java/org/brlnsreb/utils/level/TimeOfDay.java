package org.brlnsreb.utils.level;

import org.powernukkitx.level.Level;

public enum TimeOfDay {
    DAY("Day", 6000),
    SUNRISE("Sunrise", 23000),
    SUNSET("Sunset", 12000),
    NIGHT("Midnight", 20000);

    public final String displayName;
    public final int timeValue;

    private TimeOfDay(String displayName, int timeValue) {
        this.displayName = displayName;
        this.timeValue = timeValue;
    }

    public static TimeOfDay get(String timeName) {
        return switch (timeName.toLowerCase()) {
            case "day"      -> DAY;
            case "sunrise"  -> SUNRISE;
            case "sunset"   -> SUNSET;
            case "night"    -> NIGHT;
            default         -> null;
        };
    }

    public static TimeOfDay setTime(Level level, TimeOfDay time) {
        if (time != null) {
            level.setTime(time.timeValue);
            return time;
        } else {
            level.setTime(DAY.timeValue);
            return DAY;
        }
    }
}
