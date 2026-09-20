package com.craisinlord.morph.ichunutil.client.tracker.entity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class EntityTracker extends Entity {
    public EntityTracker(EntityType<?> type, Level level) { super(type, level); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(ValueInput valueInput) {}
    @Override protected void addAdditionalSaveData(ValueOutput valueOutput) {}
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) { return false; }
}
