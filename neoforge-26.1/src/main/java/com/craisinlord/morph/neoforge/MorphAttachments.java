package com.craisinlord.morph.neoforge;

import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.common.morph.MorphInfoImpl;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class MorphAttachments
{
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "morph");

    public static final Supplier<AttachmentType<MorphInfo>> MORPH_INFO = ATTACHMENT_TYPES.register("morph_info", () -> AttachmentType.builder(holder -> {
        if (holder instanceof Player player) {
            return (MorphInfo) new MorphInfoImpl(player);
        }
        return null;
    }).serialize(new IAttachmentSerializer<MorphInfo>() {
        @Override
        public MorphInfo read(IAttachmentHolder holder, net.minecraft.world.level.storage.ValueInput input) {
            MorphInfo info = new MorphInfoImpl((Player) holder);
            if (input.read("data", net.minecraft.nbt.CompoundTag.CODEC) instanceof java.util.Optional<net.minecraft.nbt.CompoundTag> data && data.isPresent()) {
                net.minecraft.nbt.CompoundTag tag = data.get();
                info.read(tag);
            }
            return info;
        }

        @Override
        public boolean write(MorphInfo info, net.minecraft.world.level.storage.ValueOutput output) {
            output.storeNullable("data", net.minecraft.nbt.CompoundTag.CODEC, info.write(new net.minecraft.nbt.CompoundTag()));
            return true;
        }
    }).copyOnDeath().build());
}
