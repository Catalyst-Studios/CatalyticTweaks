package com.catalytictweaks.catalytictweaksmod.mixin.mmr.ars;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import com.catalytictweaks.catalytictweaksmod.mmr.ars.CompositeSourceHandler;
import com.hollingsworth.arsnouveau.common.capability.SourceStorage;

import es.degrassi.mmreborn.ars.common.machine.component.SourceComponent;
import es.degrassi.mmreborn.common.machine.MachineComponent;

@Pseudo
@Mixin(value = SourceComponent.class, remap = false)
public abstract class SourceComponentMixin
{
    @Shadow @Final private SourceStorage handler;

    @SuppressWarnings({ "unchecked", "null" })
    @Overwrite(remap = false)
    public <C extends MachineComponent<SourceStorage>> C merge(C c)
    {
        SourceStorage other = c.getContainerProvider();
        CompositeSourceHandler composite = new CompositeSourceHandler(this.handler, other);
        return (C) new SourceComponent(composite, ((MachineComponent<SourceStorage>) (Object) this).getIOType());
    }
}