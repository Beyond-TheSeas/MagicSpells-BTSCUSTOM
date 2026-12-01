/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.EventPriority
 */
package com.nisovin.magicspells.util.managers;

import catt.snoop.magicspell112.spells.BlockBreakListener;
import catt.snoop.magicspell112.spells.BlockPlaceListener;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spells.passive.BuffListener;
import com.nisovin.magicspells.spells.passive.CraftListener;
import com.nisovin.magicspells.spells.passive.DeathListener;
import com.nisovin.magicspells.spells.passive.DropItemListener;
import com.nisovin.magicspells.spells.passive.EnterBedListener;
import com.nisovin.magicspells.spells.passive.FatalDamageListener;
import com.nisovin.magicspells.spells.passive.GameModeChangeListener;
import com.nisovin.magicspells.spells.passive.GiveDamageListener;
import com.nisovin.magicspells.spells.passive.HitArrowListener;
import com.nisovin.magicspells.spells.passive.HotbarDeselectListener;
import com.nisovin.magicspells.spells.passive.HotbarSelectListener;
import com.nisovin.magicspells.spells.passive.InventoryActionListener;
import com.nisovin.magicspells.spells.passive.InventoryClickListener;
import com.nisovin.magicspells.spells.passive.JoinListener;
import com.nisovin.magicspells.spells.passive.JumpListener;
import com.nisovin.magicspells.spells.passive.KillListener;
import com.nisovin.magicspells.spells.passive.LeaveBedListener;
import com.nisovin.magicspells.spells.passive.LeftClickBlockCoordListener;
import com.nisovin.magicspells.spells.passive.LeftClickBlockTypeListener;
import com.nisovin.magicspells.spells.passive.MagicSpellsLoadedListener;
import com.nisovin.magicspells.spells.passive.MissArrowListener;
import com.nisovin.magicspells.spells.passive.OffhandSwapListener;
import com.nisovin.magicspells.spells.passive.PickupItemListener;
import com.nisovin.magicspells.spells.passive.QuitListener;
import com.nisovin.magicspells.spells.passive.ResourcePackListener;
import com.nisovin.magicspells.spells.passive.RespawnListener;
import com.nisovin.magicspells.spells.passive.RightClickBlockCoordListener;
import com.nisovin.magicspells.spells.passive.RightClickBlockTypeListener;
import com.nisovin.magicspells.spells.passive.RightClickEntityListener;
import com.nisovin.magicspells.spells.passive.RightClickItemListener;
import com.nisovin.magicspells.spells.passive.SheepShearListener;
import com.nisovin.magicspells.spells.passive.ShootListener;
import com.nisovin.magicspells.spells.passive.SignBookListener;
import com.nisovin.magicspells.spells.passive.SpellCastListener;
import com.nisovin.magicspells.spells.passive.SpellCastedListener;
import com.nisovin.magicspells.spells.passive.SpellSelectListener;
import com.nisovin.magicspells.spells.passive.SpellTargetListener;
import com.nisovin.magicspells.spells.passive.SpellTargetedListener;
import com.nisovin.magicspells.spells.passive.StartFlyListener;
import com.nisovin.magicspells.spells.passive.StartGlideListener;
import com.nisovin.magicspells.spells.passive.StartSneakListener;
import com.nisovin.magicspells.spells.passive.StartSprintListener;
import com.nisovin.magicspells.spells.passive.StopFlyListener;
import com.nisovin.magicspells.spells.passive.StopGlideListener;
import com.nisovin.magicspells.spells.passive.StopSneakListener;
import com.nisovin.magicspells.spells.passive.StopSprintListener;
import com.nisovin.magicspells.spells.passive.TakeDamageListener;
import com.nisovin.magicspells.spells.passive.TeleportListener;
import com.nisovin.magicspells.spells.passive.TicksListener;
import com.nisovin.magicspells.spells.passive.WorldChangeListener;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.event.EventPriority;

public class PassiveManager {
    private static final Map<String, EventPriority> eventPriorities = new HashMap<String, EventPriority>();
    private static final Map<String, Class<? extends PassiveListener>> listeners = new HashMap<String, Class<? extends PassiveListener>>();

    public PassiveManager() {
        this.initialize();
    }

    public void addListener(String name, Class<? extends PassiveListener> listener) {
        listeners.put(name.toLowerCase(), listener);
    }

    public void addListener(Class<? extends PassiveListener> listener, String name) {
        listeners.put(name.toLowerCase(), listener);
    }

    public Map<String, EventPriority> getEventPriorities() {
        return eventPriorities;
    }

    public Map<String, Class<? extends PassiveListener>> getListeners() {
        return listeners;
    }

    public PassiveListener getListenerByName(String name) {
        Class<? extends PassiveListener> clazz = listeners.get(name.toLowerCase());
        if (clazz == null) {
            return null;
        }
        try {
            return clazz.newInstance();
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
            return null;
        }
    }

    public EventPriority getEventPriorityFromName(String name) {
        if (name == null) {
            throw new NullPointerException("name");
        }
        for (String str : eventPriorities.keySet()) {
            if (!name.contains(str)) continue;
            return eventPriorities.get(str);
        }
        return null;
    }

    public String getEventPriorityName(EventPriority priority) {
        for (String name : eventPriorities.keySet()) {
            if (!eventPriorities.get(name).equals((Object)priority)) continue;
            return name;
        }
        return null;
    }

    private void initialize() {
        for (EventPriority priority : EventPriority.values()) {
            eventPriorities.put("_" + priority.name().toLowerCase() + "priority", priority);
        }
        this.addListener("blockbreak", BlockBreakListener.class);
        this.addListener("blockplace", BlockPlaceListener.class);
        this.addListener("buff", BuffListener.class);
        this.addListener("craft", CraftListener.class);
        this.addListener("death", DeathListener.class);
        this.addListener("dropitem", DropItemListener.class);
        this.addListener("enterbed", EnterBedListener.class);
        this.addListener("fataldamage", FatalDamageListener.class);
        this.addListener("gamemodechange", GameModeChangeListener.class);
        this.addListener("givedamage", GiveDamageListener.class);
        this.addListener("hitarrow", HitArrowListener.class);
        this.addListener("hotbardeselect", HotbarDeselectListener.class);
        this.addListener("hotbarselect", HotbarSelectListener.class);
        this.addListener("inventoryaction", InventoryActionListener.class);
        this.addListener("inventoryclick", InventoryClickListener.class);
        this.addListener("join", JoinListener.class);
        this.addListener("jump", JumpListener.class);
        this.addListener("kill", KillListener.class);
        this.addListener("leavebed", LeaveBedListener.class);
        this.addListener("leftclickblockcoord", LeftClickBlockCoordListener.class);
        this.addListener("leftclickblocktype", LeftClickBlockTypeListener.class);
        this.addListener("leftclickitem", LeftClickBlockTypeListener.class);
        this.addListener("magicspellsloaded", MagicSpellsLoadedListener.class);
        this.addListener("missarrow", MissArrowListener.class);
        this.addListener("offhandswap", OffhandSwapListener.class);
        this.addListener("pickupitem", PickupItemListener.class);
        this.addListener("quit", QuitListener.class);
        this.addListener("resourcepack", ResourcePackListener.class);
        this.addListener("respawn", RespawnListener.class);
        this.addListener("rightclickblockcoord", RightClickBlockCoordListener.class);
        this.addListener("rightclickblocktype", RightClickBlockTypeListener.class);
        this.addListener("rightclickentity", RightClickEntityListener.class);
        this.addListener("rightclickitem", RightClickItemListener.class);
        this.addListener("sheepshear", SheepShearListener.class);
        this.addListener("shoot", ShootListener.class);
        this.addListener("signbook", SignBookListener.class);
        this.addListener("spellcasted", SpellCastedListener.class);
        this.addListener("spellcast", SpellCastListener.class);
        this.addListener("spellselect", SpellSelectListener.class);
        this.addListener("spelltargeted", SpellTargetedListener.class);
        this.addListener("spelltarget", SpellTargetListener.class);
        this.addListener("startfly", StartFlyListener.class);
        this.addListener("startglide", StartGlideListener.class);
        this.addListener("startsneak", StartSneakListener.class);
        this.addListener("startsprint", StartSprintListener.class);
        this.addListener("stopfly", StopFlyListener.class);
        this.addListener("stopglide", StopGlideListener.class);
        this.addListener("stopsneak", StopSneakListener.class);
        this.addListener("stopsprint", StopSprintListener.class);
        this.addListener("takedamage", TakeDamageListener.class);
        this.addListener("teleport", TeleportListener.class);
        this.addListener("ticks", TicksListener.class);
        this.addListener("worldchange", WorldChangeListener.class);
    }
}

