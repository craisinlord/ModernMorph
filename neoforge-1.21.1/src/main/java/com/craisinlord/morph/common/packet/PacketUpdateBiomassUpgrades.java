package com.craisinlord.morph.common.packet;

import com.craisinlord.morph.ichunutil.common.network.AbstractPacket;
import com.craisinlord.morph.api.biomass.BiomassUpgrade;
import com.craisinlord.morph.common.Morph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.Collection;

public class PacketUpdateBiomassUpgrades extends AbstractPacket
{
    public ArrayList<BiomassUpgrade> upgrades;

    public PacketUpdateBiomassUpgrades(){}

    public PacketUpdateBiomassUpgrades(Collection<BiomassUpgrade> upgrades)
    {
        this.upgrades = new ArrayList<>(upgrades);
    }

    @Override
    public void writeTo(FriendlyByteBuf buf)
    {
        buf.writeInt(upgrades.size());

        for(BiomassUpgrade upgrade : upgrades)
        {
            buf.writeNbt(upgrade.write(new CompoundTag()));
        }
    }

    @Override
    public void readFrom(FriendlyByteBuf buf)
    {
        upgrades = new ArrayList<>();

        int count = buf.readInt();
        for(int i = 0; i < count; i++)
        {
            upgrades.add(BiomassUpgrade.createFromNBT(buf.readNbt()));
        }
    }

    @Override
    public void process(net.neoforged.neoforge.network.handling.IPayloadContext context)
    {
        if (context.flow().isClientbound()) {
            context.enqueueWork(() -> com.craisinlord.morph.client.network.ClientPayloadHandler.handlePacketUpdateBiomassUpgrades(this, context));
        }
    }
}
