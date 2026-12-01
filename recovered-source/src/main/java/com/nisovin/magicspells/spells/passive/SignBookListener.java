/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerEditBookEvent
 *  org.bukkit.inventory.meta.BookMeta
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.inventory.meta.BookMeta;

public class SignBookListener
extends PassiveListener {
    private final List<String> text = new ArrayList<String>();

    @Override
    public void initialize(String var) {
        if (var == null || var.isEmpty()) {
            return;
        }
        String[] split = var.split(",");
        this.text.addAll(Arrays.asList(split));
    }

    @EventHandler
    @OverridePriority
    public void onBookEdit(PlayerEditBookEvent event) {
        Player player = event.getPlayer();
        BookMeta meta = event.getNewBookMeta();
        if (!meta.hasAuthor()) {
            return;
        }
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (this.text.isEmpty()) {
            this.passiveSpell.activate((LivingEntity)player);
            return;
        }
        for (int i = 1; i <= meta.getPageCount(); ++i) {
            if (!this.text.contains(meta.getPage(i))) continue;
            this.passiveSpell.activate((LivingEntity)player);
            return;
        }
    }
}

