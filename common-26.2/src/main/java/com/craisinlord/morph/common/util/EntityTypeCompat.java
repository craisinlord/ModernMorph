package com.craisinlord.morph.common.util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public final class EntityTypeCompat
{
    public static final Identifier PLAYER_ID = Identifier.fromNamespaceAndPath("minecraft", "player");
    public static final Identifier PIG_ID = Identifier.fromNamespaceAndPath("minecraft", "pig");

    private EntityTypeCompat()
    {
    }

    public static boolean isPlayerType(Identifier id)
    {
        return PLAYER_ID.equals(id);
    }

    @Nullable
    public static EntityType<?> get(Identifier id)
    {
        return BuiltInRegistries.ENTITY_TYPE.get(id).map(Holder.Reference::value).orElse(null);
    }

    @Nullable
    public static LivingEntity createFallbackPig(Level level, EntitySpawnReason reason)
    {
        EntityType<?> type = get(PIG_ID);
        if(type == null)
        {
            return null;
        }

        return type.create(level, reason) instanceof LivingEntity living ? living : null;
    }
}
