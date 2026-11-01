package com.catalytictweaks.catalytictweaksmod.mmr.ars;

import java.util.ArrayList;
import java.util.List;

import com.hollingsworth.arsnouveau.common.capability.SourceStorage;

public class CompositeSourceHandler extends SourceStorage
{
    private final List<SourceStorage> handlers = new ArrayList<>();

    public CompositeSourceHandler(SourceStorage... initialHandlers)
    {
        super(0);
        for(SourceStorage h : initialHandlers) addContent(h);
    }

    public void addContent(SourceStorage handler)
    {
        if(handler instanceof CompositeSourceHandler composite)
            this.handlers.addAll(composite.handlers);
        else
            this.handlers.add(handler);
    }

    public List<SourceStorage> getHandlers()
    {
        return handlers;
    }

    @Override
    public int getSource()
    {
        long total = 0;
        for(SourceStorage h : handlers) total += h.getSource();
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    @Override
    public int getMaxSource()
    {
        long total = 0;
        for(SourceStorage h : handlers) total += h.getMaxSource();
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    @Override
    public int getSourceCapacity()
    {
        return getMaxSource();
    }

    @Override
    public int getMaxExtract()
    {
        long total = 0;
        for(SourceStorage h : handlers) total += h.getMaxExtract();
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    @Override
    public void setSource(int source)
    {
        int remaining = source;
        for(SourceStorage h : handlers)
        {
            int part = Math.min(remaining, h.getMaxSource());
            h.setSource(part);
            remaining -= part;
        }
    }

    @Override
    public int receiveSource(int toReceive, boolean simulate)
    {
        int total = 0, remaining = toReceive;
        for(SourceStorage h : handlers)
        {
            if(remaining <= 0) break;
            int r = h.receiveSource(remaining, simulate);
            total += r;
            remaining -= r;
        }
        return total;
    }

    @Override
    public int extractSource(int toExtract, boolean simulate)
    {
        int total = 0, remaining = toExtract;
        for(SourceStorage h : handlers)
        {
            if(remaining <= 0) break;
            int e = h.extractSource(remaining, simulate);
            total += e;
            remaining -= e;
        }
        return total;
    }
}