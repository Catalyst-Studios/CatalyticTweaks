package com.catalytictweaks.catalytictweaksmod.mixin.mmr.mek;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import com.catalytictweaks.catalytictweaksmod.mmr.mek.CompositeChemicalTank;

import es.degrassi.mmreborn.common.machine.IOType;
import es.degrassi.mmreborn.common.machine.MachineComponent;
import es.degrassi.mmreborn.mekanism.common.machine.component.ChemicalComponent;
import mekanism.api.chemical.BasicChemicalTank;

@Pseudo
@SuppressWarnings("null")
@Mixin(value = ChemicalComponent.class, remap = false)
public abstract class ChemicalComponentMixin
{
    @Shadow @Final private BasicChemicalTank handler;

    @SuppressWarnings("unchecked")
    @Overwrite(remap = false)
    public <C extends MachineComponent<BasicChemicalTank>> boolean canMerge(C c)
    {
        BasicChemicalTank other = c.getContainerProvider();
        IOType io = ((MachineComponent<BasicChemicalTank>) (Object) this).getIOType();
        if(io.isInput())
        {
            return handler.isEmpty() || other.isEmpty() || handler.getStack().is(other.getStack().getChemical());
        }
        return handler.isEmpty() || other.isEmpty() || handler.getStack().is(other.getStack().getChemical());
    }

    @SuppressWarnings("unchecked")
    @Overwrite(remap = false)
    public <C extends MachineComponent<BasicChemicalTank>> C merge(C c)
    {
        CompositeChemicalTank composite = new CompositeChemicalTank(this.handler, c.getContainerProvider());
        return (C) new ChemicalComponent(composite, ((MachineComponent<BasicChemicalTank>) (Object) this).getIOType());
    }
}