package com.catalytictweaks.catalytictweaksmod.mmr;

import es.degrassi.mmreborn.common.crafting.MachineRecipe;
import net.minecraft.resources.ResourceLocation;

public class MMRRecipeHelper
{
    public static boolean isRecipeValidForMachine(MachineRecipe recipe, ResourceLocation machineId)
    {
        if (recipe.isHidden())
        {
            return false;
        }

        if (recipe.getOwningMachine() != null)
        {
            ResourceLocation owner = recipe.getOwningMachine().getRegistryName();
            return owner.equals(machineId) || owner.getPath().equals(machineId.getPath());
        }

        if (recipe.getOwningMachineIdentifier() != null)
        {
            ResourceLocation recipeMachineId = recipe.getOwningMachineIdentifier();
            if (recipeMachineId.equals(machineId))
            {
                return true;
            }
            return recipeMachineId.getPath().equals(machineId.getPath());
        }

        return false;
    }
}