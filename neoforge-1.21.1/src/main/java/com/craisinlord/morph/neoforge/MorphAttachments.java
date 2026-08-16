package com.craisinlord.morph.neoforge;

import com.craisinlord.morph.api.morph.MorphInfo;
import com.craisinlord.morph.common.morph.MorphInfoImpl;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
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
    }).serialize(new IAttachmentSerializer<CompoundTag, MorphInfo>() {
        @Override
        public MorphInfo read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
            MorphInfo info = new MorphInfoImpl((Player) holder);
            info.read(tag);
            return info;
        }

        @Override
        public CompoundTag write(MorphInfo info, HolderLookup.Provider provider) {
            return info.write(new CompoundTag());
        }
    }).copyOnDeath().build());
}
