package com.catalytictweaks.catalytictweaksmod.mmr.ars;

import java.lang.reflect.Method;

import com.hollingsworth.arsnouveau.common.capability.SourceStorage;

import net.minecraft.world.level.block.entity.BlockEntity;

public final class SourceHatchAccess
{
    public static final String HATCH_CLASS = "es.degrassi.mmreborn.ars.common.entity.base.SourceHatchEntity";

    private static Class<?> hatchClass;
    private static Method getTank;
    private static boolean failed;

    private SourceHatchAccess() {}

    private static synchronized boolean init(Object sample)
    {
        if(hatchClass != null) return true;
        if(failed) return false;
        try
        {
            Class<?> c = sample.getClass();
            while(c != null && !c.getName().equals(HATCH_CLASS)) c = c.getSuperclass();
            if(c == null) return false;
            hatchClass = c;
            getTank = c.getMethod("getTank");
            return true;
        }
        catch(Throwable t)
        {
            failed = true;
            return false;
        }
    }

    public static boolean isHatch(Object be)
    {
        return be != null && init(be) && hatchClass.isInstance(be);
    }

    public static SourceStorage getTank(BlockEntity be)
    {
        if(!isHatch(be)) return null;
        try
        {
            return (SourceStorage) getTank.invoke(be);
        }
        catch(Throwable t)
        {
            return null;
        }
    }
}