package com.catalytictweaks.catalytictweaksmod.mixin.mmr.ars;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;

import com.catalytictweaks.catalytictweaksmod.mmr.ars.SourceHatchAccess;
import com.hollingsworth.arsnouveau.api.item.IWandable;
import com.hollingsworth.arsnouveau.common.capability.SourceStorage;
import com.hollingsworth.arsnouveau.common.items.DominionWand;
import com.hollingsworth.arsnouveau.common.items.data.DominionWandData;
import com.hollingsworth.arsnouveau.common.util.PortUtil;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;

import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@Pseudo
@SuppressWarnings("null")
@Mixin(targets = "es.degrassi.mmreborn.ars.ModularMachineryRebornArs", remap = false)
public abstract class ModularMachineryRebornArsMixin
{

    @Overwrite(remap = false)
    private void handleWandClick(final PlayerInteractEvent.RightClickBlock event)
    {
        Direction side = event.getFace();
        if(!(event.getEntity() instanceof ServerPlayer player) || player.isShiftKeyDown()) return;

        ItemStack stack = player.getItemInHand(event.getHand());
        if(!(stack.getItem() instanceof DominionWand wand)) return;

        BlockEntity be = player.level().getBlockEntity(event.getPos());
        if(!SourceHatchAccess.isHatch(be) || !(be instanceof IWandable tile)) return;

        DominionWandData data = stack.getOrDefault(DataComponentRegistry.DOMINION_WAND.get(), new DominionWandData());

        if(!data.hasStoredData())
        {
            data = data.storePos(new GlobalPos(event.getLevel().dimension(), event.getPos().immutable()));
            if(data.strict()) data = data.setFace(event.getFace());
            stack.set(DataComponentRegistry.DOMINION_WAND.get(), data);
            PortUtil.sendMessage(player, Component.translatable("ars_nouveau.dominion_wand.position_set"));
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
            return;
        }

        GlobalPos clicked = new GlobalPos(player.level().dimension(), event.getPos().immutable());
        LivingEntity storedEntity = (LivingEntity) player.level().getEntity(data.storedEntityId());

        if(data.storedPos().isPresent())
        {
            GlobalPos stored = data.storedPos().get();
            if(player.level().getBlockEntity(stored.pos()) instanceof IWandable wandable)
                wandable.onFirstConnection(clicked, side, storedEntity, player);
            tile.onLastConnection(stored, side, storedEntity, player);
        }

        SourceStorage tank = SourceHatchAccess.getTank(be);
        if(tank != null) tank.onContentsChanged();

        if(data.storedEntityId() != -1 && player.level().getEntity(data.storedEntityId()) instanceof IWandable wandable)
            wandable.onFirstConnection(clicked, null, null, player);

        wand.clear(stack, player);
        event.setCancellationResult(InteractionResult.CONSUME);
        event.setCanceled(true);
    }
}