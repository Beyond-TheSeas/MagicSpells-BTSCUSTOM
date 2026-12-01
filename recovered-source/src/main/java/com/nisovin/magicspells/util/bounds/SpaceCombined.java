/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 */
package com.nisovin.magicspells.util.bounds;

import com.nisovin.magicspells.util.bounds.Space;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;

public class SpaceCombined
extends LinkedList<Space>
implements Space {
    public SpaceCombined(Space ... spaces) {
        this((Collection<? extends Space>)Arrays.asList(spaces));
    }

    public SpaceCombined(Collection<? extends Space> spaces) {
        super(spaces);
    }

    @Override
    public boolean contains(Location location) {
        return this.stream().anyMatch(space -> space.contains(location));
    }

    @Override
    public boolean contains(Entity entity) {
        return this.stream().anyMatch(space -> space.contains(entity));
    }

    @Override
    public boolean contains(Block block) {
        return this.stream().anyMatch(space -> space.contains(block));
    }
}

