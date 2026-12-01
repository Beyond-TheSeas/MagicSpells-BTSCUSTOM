/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 */
package party.folf.magicspells1_12;

import java.util.Objects;
import org.bukkit.Material;

public class CustomMaterial {
    private Material material;
    private byte data = 0;

    public CustomMaterial(Material material) {
        this.material = material;
    }

    public CustomMaterial(Material material, byte data) {
        this.material = material;
        this.data = data;
    }

    public Material getMaterial() {
        return this.material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public byte getData() {
        return this.data;
    }

    public void setData(byte data) {
        this.data = data;
    }

    public boolean equals(Object obj) {
        return obj instanceof CustomMaterial && ((CustomMaterial)obj).material == this.material && ((CustomMaterial)obj).data == this.data;
    }

    public int hashCode() {
        return Objects.hash(this.material, this.data);
    }
}

