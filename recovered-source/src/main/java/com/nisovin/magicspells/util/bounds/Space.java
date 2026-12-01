/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 */
package com.nisovin.magicspells.util.bounds;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;

public interface Space {
    public boolean contains(Location var1);

    public boolean contains(Entity var1);

    public boolean contains(Block var1);
}

