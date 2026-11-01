package com.catalytictweaks.catalytictweaksmod.emi;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.widget.Bounds;
import es.degrassi.mmreborn.client.screen.widget.tabs.AutoTabWidget;
import es.degrassi.mmreborn.client.screen.widget.tabs.ITabGroupScreen;
import es.degrassi.mmreborn.client.screen.widget.tabs.TabGroupWidget;
import es.degrassi.mmreborn.client.screen.widget.tabs.TabWidget;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.ModFileScanData;

@EmiEntrypoint
public class CatalyticEmiPlugin implements EmiPlugin
{
    private static final String BASE = "es.degrassi.mmreborn.client.screen.BaseScreen";
    private static final int OPEN_WIDTH = 58;
    private static final int OPEN_HEIGHT = 64;

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void register(EmiRegistry registry)
    {
        Set<String> names = findScreens();

        for(String name : names)
        {
            try
            {
                Class<?> cls = Class.forName(name, false, CatalyticEmiPlugin.class.getClassLoader());
                if(!ITabGroupScreen.class.isAssignableFrom(cls)) continue;
                registry.addExclusionArea((Class) cls, (screen, consumer) -> addAreas((Screen) screen, (Consumer<Bounds>) consumer));
            }
            catch(Throwable t)
            {
            }
        }
    }

    private static Set<String> findScreens()
    {
        Map<String, Set<String>> children = new HashMap<>();
        for(ModFileScanData data : ModList.get().getAllScanData())
        {
            for(ModFileScanData.ClassData cd : data.getClasses())
            {
                if(cd.parent() == null) continue;
                children.computeIfAbsent(cd.parent().getClassName(), k -> new HashSet<>())
                        .add(cd.clazz().getClassName());
            }
        }

        Set<String> result = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(BASE);
        while(!queue.isEmpty())
        {
            for(String sub : children.getOrDefault(queue.poll(), Set.of()))
                if(result.add(sub)) queue.add(sub);
        }
        return result;
    }

    private static void addAreas(Screen screen, Consumer<Bounds> consumer)
    {
        if(!(screen instanceof ITabGroupScreen tabScreen)) return;
        TabGroupWidget group = tabScreen.getTabs();
        if(group == null) return;

        for(TabWidget tab : group.getTabs())
        {
            if(!tab.visible) continue;
            if(tab instanceof AutoTabWidget)
                consumer.accept(new Bounds(tab.getX() - 2, tab.getY(), OPEN_WIDTH + 4, OPEN_HEIGHT));
            else
                consumer.accept(new Bounds(tab.getX(), tab.getY(), tab.getWidth(), tab.getHeight()));
        }
    }
}