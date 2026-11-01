package com.catalytictweaks.catalytictweaksmod.mmr.mek;

import java.util.ArrayList;
import java.util.List;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;

public class CompositeChemicalTank extends BasicChemicalTank
{
    private final List<BasicChemicalTank> handlers = new ArrayList<>();

    public CompositeChemicalTank(BasicChemicalTank... initial)
    {
        super(Long.MAX_VALUE, (c, a) -> true, (c, a) -> true,
                ConstantPredicates.alwaysTrue(), ChemicalAttributeValidator.ALWAYS_ALLOW, null, null);
        for(BasicChemicalTank t : initial) addContent(t);
    }

    public void addContent(BasicChemicalTank tank)
    {
        if(tank instanceof CompositeChemicalTank composite) handlers.addAll(composite.handlers);
        else handlers.add(tank);
    }

    public List<BasicChemicalTank> getHandlers() { return handlers; }

    @Override
    public int getChemicalTanks() { return 1; }

    @Override
    public long getCapacity()
    {
        long total = 0;
        for(BasicChemicalTank h : handlers) total += h.getCapacity();
        return total;
    }

    @Override
    public long getStored()
    {
        long total = 0;
        for(BasicChemicalTank h : handlers) total += h.getStored();
        return total;
    }

    @Override
    public long getNeeded() { return getCapacity() - getStored(); }

    @Override
    public boolean isEmpty()
    {
        for(BasicChemicalTank h : handlers) if(!h.isEmpty()) return false;
        return true;
    }

    @Override
    public boolean isValid(ChemicalStack stack)
    {
        for(BasicChemicalTank h : handlers) if(h.isValid(stack)) return true;
        return false;
    }

    @Override
    public ChemicalStack getStack()
    {
        for(BasicChemicalTank h : handlers)
        {
            if(!h.isEmpty()) return h.getStack().copyWithAmount(getStored());
        }
        return ChemicalStack.EMPTY;
    }

    @Override
    public ChemicalStack insert(ChemicalStack stack, Action action, AutomationType auto)
    {
        ChemicalStack remaining = stack;
        for(int pass = 0; pass < 2 && !remaining.isEmpty(); pass++)
        {
            for(BasicChemicalTank h : handlers)
            {
                if(remaining.isEmpty()) break;
                if((pass == 0) == h.isEmpty()) continue;
                remaining = h.insert(remaining, action, auto);
            }
        }
        return remaining;
    }

    @Override
    public ChemicalStack insertChemical(ChemicalStack stack, Action action)
    {
        ChemicalStack remaining = stack;
        for(int pass = 0; pass < 2 && !remaining.isEmpty(); pass++)
        {
            for(BasicChemicalTank h : handlers)
            {
                if(remaining.isEmpty()) break;
                if((pass == 0) == h.isEmpty()) continue;
                remaining = h.insertChemical(remaining, action);
            }
        }
        return remaining;
    }

    @Override
    public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action)
    {
        return insertChemical(stack, action);
    }

    @Override
    public ChemicalStack extract(long amount, Action action, AutomationType auto)
    {
        ChemicalStack result = ChemicalStack.EMPTY;
        long remaining = amount;
        for(BasicChemicalTank h : handlers)
        {
            if(remaining <= 0) break;
            ChemicalStack e = h.extract(remaining, action, auto);
            if(e.isEmpty()) continue;
            if(result.isEmpty()) result = e;
            else if(result.is(e.getChemical())) result = result.copyWithAmount(result.getAmount() + e.getAmount());
            else continue;
            remaining -= e.getAmount();
        }
        return result;
    }

    @Override
    public ChemicalStack extractChemical(long amount, Action action)
    {
        ChemicalStack result = ChemicalStack.EMPTY;
        long remaining = amount;
        for(BasicChemicalTank h : handlers)
        {
            if(remaining <= 0) break;
            ChemicalStack e = h.extractChemical(remaining, action);
            if(e.isEmpty()) continue;
            if(result.isEmpty()) result = e;
            else if(result.is(e.getChemical())) result = result.copyWithAmount(result.getAmount() + e.getAmount());
            else continue;
            remaining -= e.getAmount();
        }
        return result;
    }

    @Override
    public ChemicalStack extractChemical(ChemicalStack stack, Action action)
    {
        ChemicalStack result = ChemicalStack.EMPTY;
        long remaining = stack.getAmount();
        for(BasicChemicalTank h : handlers)
        {
            if(remaining <= 0) break;
            ChemicalStack e = h.extractChemical(stack.copyWithAmount(remaining), action);
            if(e.isEmpty()) continue;
            result = result.isEmpty() ? e : result.copyWithAmount(result.getAmount() + e.getAmount());
            remaining -= e.getAmount();
        }
        return result;
    }

    @Override
    public ChemicalStack extractChemical(int tank, long amount, Action action)
    {
        return extractChemical(amount, action);
    }

    @Override
    public long growStack(long amount, Action action)
    {
        long remaining = amount;
        for(BasicChemicalTank h : handlers)
        {
            if(remaining <= 0) break;
            remaining = h.growStack(remaining, action);
        }
        return remaining;
    }
}