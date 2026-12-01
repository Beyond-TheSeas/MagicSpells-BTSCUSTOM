/*
 * Decompiled with CFR.
 */
package catt.snoop.magicspell112;

import java.util.Objects;

public class StrengthDamagesModifierType {
    public StrengthDamagesModifierType strengthDamagesModifierType;

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StrengthDamagesModifierType)) {
            return false;
        }
        StrengthDamagesModifierType that = (StrengthDamagesModifierType)o;
        return this.strengthDamagesModifierType.equals(that.strengthDamagesModifierType);
    }

    public int hashCode() {
        return Objects.hash(this.strengthDamagesModifierType);
    }
}

