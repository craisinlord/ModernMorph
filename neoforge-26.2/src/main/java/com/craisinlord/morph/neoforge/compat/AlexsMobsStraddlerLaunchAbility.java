package com.craisinlord.morph.neoforge.compat;

import com.github.alexthe666.alexsmobs.entity.EntityStraddler;
import com.github.alexthe666.alexsmobs.entity.EntityTossedItem;
import com.github.alexthe666.alexsmobs.misc.AMSoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public class AlexsMobsStraddlerLaunchAbility extends BridgeAbility<AlexsMobsStraddlerLaunchAbility>
{
    public Double velocity;

    public AlexsMobsStraddlerLaunchAbility()
    {
        type = "abilityAlexsMobsStraddlerLaunch";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 70;
        if(velocity == null) velocity = 1.35D;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel level))
        {
            return false;
        }
        if(livingInstance instanceof EntityStraddler straddler)
        {
            setNativeAnimation(straddler, "ANIMATION_LAUNCH");
            syncNativeState(player, com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.nativeAnimField("ANIMATION_LAUNCH"));
        }
        Object tossed = new EntityTossedItem(level, player);
        Vec3 origin = player.getEyePosition().add(player.getViewVector(1.0F).scale(1.0D));
        Vec3 direction = player.getViewVector(1.0F).normalize();
        positionEntity(tossed, origin.x, origin.y, origin.z);
        shoot(tossed, direction);
        addFreshEntity(level, tossed);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), AMSoundRegistry.STRADDLER_HURT.get(), SoundSource.PLAYERS, 1.0F, 0.8F);
        return true;
    }

    private void shoot(Object entity, Vec3 direction)
    {
        shootEntity(entity, direction, velocity.floatValue(), 0.0F);
    }

    @Override
    public AlexsMobsStraddlerLaunchAbility copy()
    {
        AlexsMobsStraddlerLaunchAbility ability = new AlexsMobsStraddlerLaunchAbility();
        copyBridgeFieldsTo(ability);
        ability.velocity = this.velocity;
        return ability;
    }
}
