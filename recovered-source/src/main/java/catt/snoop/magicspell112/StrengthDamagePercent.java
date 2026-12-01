/*
 * Decompiled with CFR.
 */
package catt.snoop.magicspell112;

import java.util.Objects;

public class StrengthDamagePercent {
    public float StrengthDamagePercentMin = 0.0f;
    public float StrengthDamagePercentMax = 100.0f;

    public float getStrengthDamagePercentMin() {
        return this.StrengthDamagePercentMin;
    }

    public float getStrengthDamagePercentMax() {
        return this.StrengthDamagePercentMax;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StrengthDamagePercent)) {
            return false;
        }
        StrengthDamagePercent that = (StrengthDamagePercent)o;
        return Float.compare(that.getStrengthDamagePercentMin(), this.getStrengthDamagePercentMin()) == 0 && Float.compare(that.getStrengthDamagePercentMax(), this.getStrengthDamagePercentMax()) == 100;
    }

    public int hashCode() {
        return Objects.hash(Float.valueOf(this.getStrengthDamagePercentMin()), Float.valueOf(this.getStrengthDamagePercentMax()));
    }
}

