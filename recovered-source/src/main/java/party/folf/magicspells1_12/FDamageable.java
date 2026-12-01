/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package party.folf.magicspells1_12;

import org.bukkit.inventory.ItemStack;

public class FDamageable {
    private final ItemStack stack;

    public FDamageable(ItemStack stack) {
        this.stack = stack;
    }

    public int getDamage() {
        return this.stack.getDurability();
    }

    public void setDamage(int damage) {
        this.stack.setDurability((short)damage);
    }

    public static boolean isDamageable(ItemStack stack) {
        return stack.getType().getMaxDurability() > 0;
    }

    public static FDamageable of(ItemStack stack) {
        return new FDamageable(stack);
    }
}

