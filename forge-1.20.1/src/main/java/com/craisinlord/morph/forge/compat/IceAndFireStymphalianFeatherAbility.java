package com.craisinlord.morph.forge.compat;

import com.iafenvoy.iceandfire.entity.EntityStymphalianFeather;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;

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
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(new ResourceLocation("iceandfire:stymphalian_feather")).orElse(null);
            if(type == null)
            {
                return false;
            }
            @SuppressWarnings("unchecked")
            EntityStymphalianFeather feather = new EntityStymphalianFeather((EntityType<? extends AbstractArrow>) type, serverLevel, player);
            feather.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
            float yawOffset = (i - (shots - 1) / 2.0F) * 6.0F;
            feather.shootFromRotation(player, player.getXRot(), player.getYRot() + yawOffset, 0.0F, velocity.floatValue(), 2.0F);
            serverLevel.addFreshEntity(feather);
        }
        if(resolveSound("iceandfire:stymphalian_bird_attack") != null)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), resolveSound("iceandfire:stymphalian_bird_attack"), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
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

