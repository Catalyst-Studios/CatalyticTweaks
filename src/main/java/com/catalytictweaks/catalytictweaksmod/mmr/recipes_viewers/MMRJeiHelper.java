package com.catalytictweaks.catalytictweaksmod.mmr.recipes_viewers;

import es.degrassi.mmreborn.ModularMachineryReborn;
import es.degrassi.mmreborn.common.crafting.MachineRecipe;
import es.degrassi.mmreborn.common.integration.jei.MMRJeiPlugin;
import es.degrassi.mmreborn.common.integration.jei.category.MMRRecipeCategory;
import es.degrassi.mmreborn.common.machine.DynamicMachine;
import es.degrassi.mmreborn.common.registration.RecipeRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.catalytictweaks.catalytictweaksmod.mmr.MMRRecipeHelper;

@SuppressWarnings("null")
public class MMRJeiHelper
{
    public static void registerJei(IRecipeRegistration registration)
    {
        if (Minecraft.getInstance().level == null)
            return;

        RecipeManager manager = Minecraft.getInstance().level.getRecipeManager();
        List<RecipeHolder<MachineRecipe>> recipes = manager.getAllRecipesFor(RecipeRegistration.RECIPE_TYPE.get());

        for (Map.Entry<ResourceLocation, DynamicMachine> entry : ModularMachineryReborn.MACHINES.entrySet())
        {
            ResourceLocation machineId = entry.getKey();
            DynamicMachine machine = entry.getValue();

            if (machine == null || machine == DynamicMachine.DUMMY)
                continue;

            List<MachineRecipe> matchedRecipes = new ArrayList<>();

            for (RecipeHolder<MachineRecipe> holder : recipes)
            {
                MachineRecipe recipe = holder.value();
                if (MMRRecipeHelper.isRecipeValidForMachine(recipe, machineId))
                {
                    matchedRecipes.add(recipe);
                }
            }

            matchedRecipes.sort(Comparator.comparingInt(MachineRecipe::getConfiguredPriority).reversed());

            if (!matchedRecipes.isEmpty())
            {
                MMRRecipeCategory category = MMRJeiPlugin.getCategory(machine);
                if (category != null)
                {
                    registration.addRecipes(category.getRecipeType(), matchedRecipes);
                }
            }
        }
    }
}