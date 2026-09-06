package com.craisinlord.morph.common.packet;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.api.MorphApi;
import com.craisinlord.morph.api.mob.trait.Trait;
import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.api.mob.trait.ability.Ability;
import com.craisinlord.morph.common.morph.MorphHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import com.craisinlord.morph.platform.PacketContext;

public class PacketAbility extends AbstractPacket
{
    public boolean isDown;
    public int slot;

    public PacketAbility() {}

    public PacketAbility(boolean isDown, int slot)
    {
        this.isDown = isDown;
        this.slot = slot;
    }

    @Override
    public void writeTo(FriendlyByteBuf buf)
    {
        buf.writeBoolean(isDown);
        buf.writeVarInt(slot);
    }

    @Override
    public void readFrom(FriendlyByteBuf buf)
    {
        isDown = buf.readBoolean();
        slot = buf.readVarInt();
    }

    @Override
    public void process(PacketContext context)
    {
        context.enqueueWork(() -> {
            if(context.player() instanceof ServerPlayer)
            {
                ServerPlayer player = (ServerPlayer)context.player();
                MorphInfo info = MorphHandler.INSTANCE.getMorphInfo(player);
                if(info != null && info.isMorphed() && info.nextState != null)
                {
                    for(Trait<?> trait : info.nextState.traits)
                    {
                        if(trait.isAbility())
                        {
                            Ability<?> ability = (Ability<?>)trait;
                            int abilitySlot = ability.slot == null ? 1 : ability.slot;
                            if(abilitySlot == slot && ability.isActive() && MorphApi.getApiImpl().canUseAbility(player, ability))
                            {
                                ability.onAction(isDown);
                            }
                        }
                    }
                }
            }
        });
    }
}
