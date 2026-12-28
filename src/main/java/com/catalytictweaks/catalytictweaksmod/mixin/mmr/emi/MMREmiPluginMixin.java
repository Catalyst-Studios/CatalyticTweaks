package com.catalytictweaks.catalytictweaksmod.mixin.mmr.emi;

import dev.emi.emi.api.EmiRegistry;
import es.degrassi.mmreborn.common.integration.emi.MMREmiPlugin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;

import com.catalytictweaks.catalytictweaksmod.mmr.recipes_viewers.MMREmiHelper;

@Pseudo
@Mixin(value = MMREmiPlugin.class, remap = false)
public class MMREmiPluginMixin
{
    @Overwrite
    public void register(EmiRegistry registry)
    {
        MMREmiHelper.registerEmi(registry);
    }
}
