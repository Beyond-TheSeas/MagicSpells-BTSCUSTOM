/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.contracts;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.contracts.ConditionalEffect;
import com.nisovin.magicspells.shaded.kotlin.contracts.Effect;
import com.nisovin.magicspells.shaded.kotlin.contracts.ExperimentalContracts;
import com.nisovin.magicspells.shaded.kotlin.internal.ContractsDsl;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\bg\u0018\u00002\u00020\u0001J\u0011\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7\u0004\u00a8\u0006\u0006"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/contracts/SimpleEffect;", "Lcom/nisovin/magicspells/shaded/kotlin/contracts/Effect;", "implies", "Lcom/nisovin/magicspells/shaded/kotlin/contracts/ConditionalEffect;", "booleanExpression", "", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
@ContractsDsl
@ExperimentalContracts
@SinceKotlin(version="1.3")
public interface SimpleEffect
extends Effect {
    @ContractsDsl
    @ExperimentalContracts
    @NotNull
    public ConditionalEffect implies(boolean var1);
}

