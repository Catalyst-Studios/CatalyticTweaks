package com.catalytictweaks.catalytictweaksmod.mixin.mmr.ars;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import com.hollingsworth.arsnouveau.api.source.AbstractSourceMachine;
import com.hollingsworth.arsnouveau.api.source.ISourceCap;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.common.capability.SourceStorage;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;

import es.degrassi.mmreborn.common.entity.base.IServerTickEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Pseudo
@SuppressWarnings("null")
@Mixin(targets = "es.degrassi.mmreborn.ars.common.entity.base.SourceHatchEntity", remap = false)
public abstract class SourceHatchEntityMixin implements IServerTickEntity
{
    @Shadow private SourceStorage tank;
    @Shadow private BlockPos toPos;
    @Shadow private BlockPos fromPos;

    @Shadow public abstract SourceStorage getTank();
    @Shadow public abstract void tickInventory();
    @Shadow public abstract void setToPos(BlockPos pos);
    @Shadow public abstract void setFromPos(BlockPos pos);
    @Shadow public abstract int transferSource(ISourceCap from, ISourceCap to);

    @Overwrite(remap = false)
    public int removeSource(int source)
    {
        return this.tank.extractSource(source, false);
    }

    @Overwrite(remap = false)
    public void doRestrictedTick()
    {
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        BlockPos worldPosition = self.getBlockPos();

        IServerTickEntity.super.doRestrictedTick();
        tickInventory();

        if(level == null || level.isClientSide) return;
        if(level.getGameTime() % 20 != 0) return;

        if(fromPos != null && level.isLoaded(fromPos))
        {
            ISourceCap other = resolveCap(level, fromPos);
            if(other == null)
            {
                setFromPos(null);
                sync(self, level);
            }
            else if(transferSource(other, getTank()) > 0)
            {
                ParticleUtil.spawnFollowProjectile(level, fromPos, worldPosition, ParticleColor.defaultParticleColor());
            }
        }

        if(toPos != null && level.isLoaded(toPos))
        {
            ISourceCap other = resolveCap(level, toPos);
            if(other == null)
            {
                setToPos(null);
                sync(self, level);
            }
            else if(transferSource(getTank(), other) > 0)
            {
                ParticleUtil.spawnFollowProjectile(level, worldPosition, toPos, ParticleColor.defaultParticleColor());
            }
        }
    }

    private static void sync(BlockEntity be, Level level)
    {
        be.setChanged();
        BlockState state = be.getBlockState();
        level.sendBlockUpdated(be.getBlockPos(), state, state, 3);
    }

    private static ISourceCap resolveCap(Level level, BlockPos pos)
    {
        ISourceCap cap = level.getCapability(CapabilityRegistry.SOURCE_CAPABILITY, pos, null);
        if(cap != null) return cap;
        BlockEntity be = level.getBlockEntity(pos);
        if(be instanceof AbstractSourceMachine machine) return machine.getSourceStorage();
        return null;
    }
}