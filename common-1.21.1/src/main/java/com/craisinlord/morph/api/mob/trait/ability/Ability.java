package com.craisinlord.morph.api.mob.trait.ability;

import com.craisinlord.morph.Morph;
import com.craisinlord.morph.api.MorphApi;
import com.craisinlord.morph.api.mob.trait.Trait;
import com.craisinlord.morph.common.packet.PacketTriggerAnimation;
import net.minecraft.server.level.ServerPlayer;

public abstract class Ability<T extends Ability> extends Trait<T>
{
    public Double useCost;

    public Integer slot;

    @Override
    public void addHooks()
    {
        if(slot == null)
        {
            slot = 1;
        }
        super.addHooks();
    }

    @Override
    public void doTick(float strength)
    {
        if(MorphApi.getApiImpl().canUseAbility(player, this))
        {
            this.tick(strength);
        }
    }

    @Override
    public void doTransitionalTick(T prevTrait, float transitionProgress)
    {
        if(MorphApi.getApiImpl().canUseAbility(player, this))
        {
            this.transitionalTick(prevTrait, transitionProgress);
        }
    }

    public boolean isActive()//As in, is the ability an actively used ability rather than something passive that happens all the time.
    {
        return false;
    }

    public void onAction(boolean isDown)
    {
    }

    protected void triggerAnimation(String controllerName, String animName)
    {
        if(player instanceof ServerPlayer serverPlayer)
        {
            Morph.channel.sendToPlayersTrackingEntityAndSelf(new PacketTriggerAnimation(serverPlayer.getId(), controllerName, animName), serverPlayer);
        }
    }

    @Override
    public boolean isAbility()
    {
        return true;
    }
}
