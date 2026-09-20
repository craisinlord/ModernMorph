package com.craisinlord.morph.client.entity;

import com.craisinlord.morph.ichunutil.common.entity.util.EntityHelper;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nonnull;

public class EntityBiomassAbility extends Entity
{
    @Nonnull
    public Player player;

    public int fadeTime;
    public int solidTime;
    public int age;
    public CaptureSupport.ModelPartCapture capture = new CaptureSupport.ModelPartCapture();

    public EntityBiomassAbility(EntityType<?> entityType, Level level)
    {
        super(entityType, level);
        setInvisible(true);
        setInvulnerable(true);
    }

    public EntityBiomassAbility setInfo(@Nonnull Player player, int fadeTime, int solidTime)
    {
        this.player = player;
        this.fadeTime = fadeTime;
        this.solidTime = solidTime;
        syncWithOriginPosition();
        return this;
    }

    @Override
    public void tick()
    {
        super.tick();

        age++;

        if(player == null || !player.isAlive() || !player.level().dimension().equals(this.level().dimension()))
        {
            if(player != null && player.isRemoved())
            {
                discard();
            }
            return;
        }

        if(age > (fadeTime * 2) + solidTime)
        {
            discard();
            return;
        }

        setPos(player.getX(), player.getY() + (player.getDimensions(net.minecraft.world.entity.Pose.STANDING).height() / 2D), player.getZ());
        setRot(player.getYRot(), player.getXRot());
    }

    public AABB getRenderBoundingBox()
    {
        return player.getBoundingBox();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance)
    {
        return player.shouldRenderAtSqrDistance(distance);
    }

    public float getSkinAlpha(float partialTick)
    {
        if(age < fadeTime)
        {
            return EntityHelper.sineifyProgress(Mth.clamp((age + partialTick) / fadeTime, 0F, 1F));
        }
        if(age >= fadeTime + solidTime)
        {
            return EntityHelper.sineifyProgress(1F - Mth.clamp((age - (fadeTime + solidTime) + partialTick) / fadeTime, 0F, 1F));
        }
        return 1F;
    }

    public void syncWithOriginPosition()
    {
        setPos(player.getX(), player.getY(), player.getZ());
        setRot(player.getYRot(), player.getXRot());
        xo = player.xo;
        yo = player.yo;
        zo = player.zo;
        xOld = player.xOld;
        yOld = player.yOld;
        zOld = player.zOld;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput)
    {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput)
    {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity)
    {
        return null;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float amount)
    {
        return false;
    }
}
