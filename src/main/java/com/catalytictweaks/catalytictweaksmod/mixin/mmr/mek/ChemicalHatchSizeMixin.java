package com.catalytictweaks.catalytictweaksmod.mixin.mmr.mek;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import es.degrassi.mmreborn.common.entity.MachineControllerEntity;
import es.degrassi.mmreborn.mekanism.common.block.prop.ChemicalHatchSize;
import es.degrassi.mmreborn.mekanism.common.entity.base.ChemicalTankEntity;
import es.degrassi.mmreborn.mekanism.common.network.server.component.SUpdateChemicalComponentPacket;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

@Pseudo
@SuppressWarnings("null")
@Mixin(value = ChemicalHatchSize.class, remap = false)
public abstract class ChemicalHatchSizeMixin
{
    @Shadow private long size;

    @Overwrite(remap = false)
    public BasicChemicalTank buildTank(ChemicalTankEntity tileEntity, boolean canFill, boolean canDrain)
    {
        return (BasicChemicalTank) BasicChemicalTank.createModern(
                this.size,
                (chemical, automationType) -> true,
                (chemical, automationType) -> true,
                ConstantPredicates.alwaysTrue(),
                ChemicalAttributeValidator.ALWAYS_ALLOW,
                () -> {
                    if(tileEntity.getLevel() instanceof ServerLevel l)
                    {
                        PacketDistributor.sendToPlayersTrackingChunk(l, new ChunkPos(tileEntity.getBlockPos()),
                                new SUpdateChemicalComponentPacket(tileEntity.getTank().getStack(), tileEntity.getBlockPos()),
                                new CustomPacketPayload[0]);
                        tileEntity.getControllerPosSet().forEach(pos ->
                        {
                            BlockEntity be = tileEntity.getLevel().getBlockEntity(pos);
                            if(be instanceof MachineControllerEntity controller)
                            {
                                controller.getProcessor().setMachineInventoryChanged();
                            }
                        });
                    }
                });
    }
}