package com.craisinlord.morph.api.mob.trait.ability;

import com.craisinlord.morph.api.MorphApi;
import com.craisinlord.morph.api.mob.trait.Trait;

public abstract class Ability<T extends Ability> extends Trait<T>
{
    public Double useCost;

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

    @Override
    public boolean isAbility()
    {
        return true;
    }
}
