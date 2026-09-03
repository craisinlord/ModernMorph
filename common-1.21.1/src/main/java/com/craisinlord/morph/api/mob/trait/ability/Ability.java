package com.craisinlord.morph.api.mob.trait.ability;

import com.craisinlord.morph.Morph;
import com.craisinlord.morph.api.MorphApi;
import com.craisinlord.morph.api.mob.trait.Trait;
import com.craisinlord.morph.common.packet.PacketTriggerAnimation;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public abstract class Ability<T extends Ability> extends Trait<T>
{
    public Double useCost;

    public Integer slot;

    public Integer cooldown;

    public Boolean holdToUse;

    private transient long cooldownReadyAtGameTime = Long.MIN_VALUE;

    @Override
    public void addHooks()
    {
        if(slot == null)
        {
            slot = 1;
        }
        super.addHooks();
    }

    protected boolean isOnCooldown()
    {
        return cooldown != null && player != null && player.level().getGameTime() < cooldownReadyAtGameTime;
    }

    protected void startCooldown()
    {
        if(cooldown != null && player != null)
        {
            cooldownReadyAtGameTime = player.level().getGameTime() + cooldown;
        }
    }

    protected void sendCooldownMessage()
    {
        if(player instanceof ServerPlayer serverPlayer)
        {
            serverPlayer.displayClientMessage(Component.translatable("morph.ability.cooldown").withStyle(ChatFormatting.RED), true);
        }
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
