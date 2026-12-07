package com.example.examplemod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** TNT-shaped creature with a vanilla-length fuse and TNT-strength blast. */
public final class BombTntMob extends Monster {
    private static final EntityDataAccessor<Integer> FUSE = SynchedEntityData.defineId(BombTntMob.class, EntityDataSerializers.INT);

    public BombTntMob(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setNoAi(true);
        setDeltaMovement(0.0, 0.2, 0.0);
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(FUSE, 80);
    }

    public int getFuseTicks() { return entityData.get(FUSE); }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) return;
        int fuse = getFuseTicks() - 1;
        entityData.set(FUSE, fuse);
        if (fuse <= 0) {
            level().playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level().explode(this, getX(), getY(0.5), getZ(), 4.0F, Level.ExplosionInteraction.TNT);
            discard();
        } else if (fuse % 10 == 0) {
            level().playSound(null, blockPosition(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_EXPLOSION)) return false;
        return super.hurt(source, amount);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fuse", getFuseTicks());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Fuse")) entityData.set(FUSE, tag.getInt("Fuse"));
    }
}
