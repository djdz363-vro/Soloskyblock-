package com.soloskyblock.combat;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

/** Passes details of one hit between listeners. Server main thread only. */
public final class Combat {
    private static boolean magic;
    private static EntityDamageEvent critEvent;
    private static EntityDamageEvent cappedEvent;
    private static double uncapped;

    private Combat() {
    }

    /** Ability damage: no melee scaling and no crit. */
    public static void magicDamage(LivingEntity target, Player source, double amount) {
        magic = true;
        try {
            target.setNoDamageTicks(0); // do not lose the hit right after a melee swing
            target.damage(amount, source);
        } finally {
            magic = false;
        }
    }

    public static boolean isMagic() {
        return magic;
    }

    public static void markCrit(EntityDamageEvent event) {
        critEvent = event;
    }

    public static boolean isCrit(EntityDamageEvent event) {
        return event == critEvent;
    }

    /** The dummy softens huge hits; remember the real number for the display. */
    public static void rememberUncapped(EntityDamageEvent event, double damage) {
        cappedEvent = event;
        uncapped = damage;
    }

    public static double shownDamage(EntityDamageEvent event) {
        return event == cappedEvent ? uncapped : event.getFinalDamage();
    }
}
