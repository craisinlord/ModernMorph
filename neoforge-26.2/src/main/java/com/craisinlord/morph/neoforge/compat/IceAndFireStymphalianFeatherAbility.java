package com.craisinlord.morph.neoforge.compat;

import com.iafenvoy.iceandfire.registry.IafSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class IceAndFireStymphalianFeatherAbility extends BridgeAbility<IceAndFireStymphalianFeatherAbility>
{
    public Integer count;
    public Double velocity;

    public IceAndFireStymphalianFeatherAbility()
    {
        type = "abilityIceAndFireStymphalianFeathers";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 35;
        if(count == null) count = 5;
        if(velocity == null) velocity = 1.6D;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }
        int shots = Math.max(1, count);
        for(int i = 0; i < shots; i++)
        {
            Entity feather = createEntity("iceandfire:stymphalian_feather", serverLevel, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
            if(feather == null)
            {
                continue;
            }
            positionEntity(feather, player.getX(), player.getEyeY() - 0.1D, player.getZ());
            setEntityOwner(feather, player);
            float yawOffset = (i - (shots - 1) / 2.0F) * 6.0F;
            Vec3 direction = Vec3.directionFromRotation(player.getXRot(), player.getYRot() + yawOffset);
            shootEntity(feather, direction, velocity.floatValue(), 2.0F);
            addFreshEntity(serverLevel, feather);
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), IafSounds.STYMPHALIAN_BIRD_ATTACK.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public IceAndFireStymphalianFeatherAbility copy()
    {
        IceAndFireStymphalianFeatherAbility ability = new IceAndFireStymphalianFeatherAbility();
        copyBridgeFieldsTo(ability);
        ability.count = this.count;
        ability.velocity = this.velocity;
        return ability;
    }
}
