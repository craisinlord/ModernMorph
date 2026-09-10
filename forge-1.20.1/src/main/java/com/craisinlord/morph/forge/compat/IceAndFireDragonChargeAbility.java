package com.craisinlord.morph.forge.compat;

import com.iafenvoy.iceandfire.entity.EntityDragonCharge;
import com.iafenvoy.iceandfire.entity.EntityDragonFireCharge;
import com.iafenvoy.iceandfire.entity.EntityDragonIceCharge;
import com.iafenvoy.iceandfire.entity.EntityDragonLightningCharge;
import com.iafenvoy.iceandfire.entity.EntityHydraBreath;
import com.iafenvoy.iceandfire.entity.EntityPixieCharge;
import com.iafenvoy.iceandfire.entity.EntitySeaSerpentBubbles;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.phys.Vec3;

public class IceAndFireDragonChargeAbility extends BridgeAbility<IceAndFireDragonChargeAbility>
{
    private static final String DRAGON_BASE_CLASS_NAME = "com.iafenvoy.iceandfire.entity.EntityDragonBase";
    private static final int DRAGON_BREATH_TICKS_ACTIVE = 25;
    private static final int DRAGON_BREATH_SOUND_INTERVAL = 5;

    public String element;
    public Double range;
    public Double speed;

    private transient boolean firing;
    private transient int soundCooldown;

    public IceAndFireDragonChargeAbility()
    {
        type = "abilityIceAndFireDragonCharge";
    }

    @Override
    public void addHooks()
    {
        if(element == null) element = "fire";
        if(cooldown == null) cooldown = 45;
        if(holdToUse == null && usesContinuousDragonBreath()) holdToUse = true;
        if(range == null) range = 48.0D;
        if(speed == null) speed = 0.22D;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }

        if(usesContinuousDragonBreath())
        {
            if(!isDragonBreatherInstance())
            {
                return false;
            }

            Vec3 end = player.getEyePosition().add(player.getViewVector(1.0F).scale(range));
            startDragonBreath(player, end);
            return true;
        }

        Vec3 origin = player.getEyePosition().add(player.getViewVector(1.0F).scale(2.0D));
        Vec3 target = player.getEyePosition().add(player.getViewVector(1.0F).scale(range));
        Vec3 accel = target.subtract(origin).normalize().scale(speed);
        Entity charge = switch (element.toLowerCase())
        {
            case "ice" -> createDragonIceCharge(serverLevel, origin, accel);
            case "lightning" -> createDragonLightningCharge(serverLevel, origin, accel);
            case "hydra" -> createHydraBreath(serverLevel, origin, accel);
            case "sea_serpent" -> createSeaSerpentBubbles(serverLevel, origin, accel);
            case "pixie" -> createPixieCharge(serverLevel, origin, accel);
            default -> createDragonFireCharge(serverLevel, origin, accel);
        };
        if(charge == null)
        {
            return false;
        }

        if(charge instanceof Fireball fireball)
        {
            fireball.setOwner(player);
        }
        else if(charge instanceof EntityDragonCharge dragonCharge)
        {
            dragonCharge.setOwner(player);
        }
        charge.setYRot(player.getYRot());
        charge.setXRot(player.getXRot());
        serverLevel.addFreshEntity(charge);
        playBreathSound(player);
        return true;
    }

    @SuppressWarnings("unchecked")
    private EntityDragonFireCharge createDragonFireCharge(ServerLevel level, Vec3 origin, Vec3 accel)
    {
        EntityType<?> type = resolveEntityType("iceandfire:fire_dragon_charge");
        return type == null ? null : new EntityDragonFireCharge((EntityType<? extends Fireball>) type, level, origin.x, origin.y, origin.z, accel.x, accel.y, accel.z);
    }

    @SuppressWarnings("unchecked")
    private EntityDragonIceCharge createDragonIceCharge(ServerLevel level, Vec3 origin, Vec3 accel)
    {
        EntityType<?> type = resolveEntityType("iceandfire:ice_dragon_charge");
        return type == null ? null : new EntityDragonIceCharge((EntityType<? extends Fireball>) type, level, origin.x, origin.y, origin.z, accel.x, accel.y, accel.z);
    }

    @SuppressWarnings("unchecked")
    private EntityDragonLightningCharge createDragonLightningCharge(ServerLevel level, Vec3 origin, Vec3 accel)
    {
        EntityType<?> type = resolveEntityType("iceandfire:lightning_dragon_charge");
        return type == null ? null : new EntityDragonLightningCharge((EntityType<? extends Fireball>) type, level, origin.x, origin.y, origin.z, accel.x, accel.y, accel.z);
    }

    @SuppressWarnings("unchecked")
    private EntityHydraBreath createHydraBreath(ServerLevel level, Vec3 origin, Vec3 accel)
    {
        EntityType<?> type = resolveEntityType("iceandfire:hydra_breath");
        return type == null ? null : new EntityHydraBreath((EntityType<? extends Fireball>) type, level, origin.x, origin.y, origin.z, accel.x, accel.y, accel.z);
    }

    @SuppressWarnings("unchecked")
    private EntitySeaSerpentBubbles createSeaSerpentBubbles(ServerLevel level, Vec3 origin, Vec3 accel)
    {
        EntityType<?> type = resolveEntityType("iceandfire:sea_serpent_bubbles");
        return type == null ? null : new EntitySeaSerpentBubbles((EntityType<? extends Fireball>) type, level, origin.x, origin.y, origin.z, accel.x, accel.y, accel.z);
    }

    @SuppressWarnings("unchecked")
    private EntityPixieCharge createPixieCharge(ServerLevel level, Vec3 origin, Vec3 accel)
    {
        EntityType<?> type = resolveEntityType("iceandfire:pixie_charge");
        return type == null ? null : new EntityPixieCharge((EntityType<? extends Fireball>) type, level, origin.x, origin.y, origin.z, accel.x, accel.y, accel.z);
    }

    private EntityType<?> resolveEntityType(String entityId)
    {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(new ResourceLocation(entityId)).orElse(null);
    }

    private void playBreathSound(ServerPlayer player)
    {
        SoundEvent sound = switch (element.toLowerCase())
        {
            case "ice" -> resolveSound("iceandfire:icedragon_breath");
            case "lightning" -> resolveSound("iceandfire:lightningdragon_breath");
            case "hydra" -> resolveSound("iceandfire:hydra_spit");
            case "sea_serpent" -> resolveSound("iceandfire:sea_serpent_breath");
            case "pixie" -> resolveSound("iceandfire:pixie_wand");
            default -> resolveSound("iceandfire:firedragon_breath");
        };
        if(sound != null)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.6F, 0.9F + player.getRandom().nextFloat() * 0.15F);
        }
    }

    @Override
    public void tick(float strength)
    {
        if(!firing)
        {
            return;
        }

        if(!(player instanceof ServerPlayer serverPlayer) || !isDragonBreatherInstance())
        {
            firing = false;
            return;
        }

        Vec3 end = player.getEyePosition().add(player.getViewVector(1.0F).scale(range));
        setDragonBreathActive(true);
        invokeNativeMethod(livingInstance, "stimulateFire", new Class<?>[] { double.class, double.class, double.class, int.class }, end.x, end.y, end.z, 1);
        syncDragonBreathState(serverPlayer, true);

        if(soundCooldown-- <= 0)
        {
            playBreathSound(serverPlayer);
            soundCooldown = DRAGON_BREATH_SOUND_INTERVAL - 1;
        }
    }

    @Override
    protected void onRelease(ServerPlayer player)
    {
        if(!firing)
        {
            return;
        }

        firing = false;
        soundCooldown = 0;
        setDragonBreathActive(false);
        syncDragonBreathState(player, false);
        startCooldown();
    }

    private void startDragonBreath(ServerPlayer player, Vec3 end)
    {
        setDragonBreathActive(true);
        invokeNativeMethod(livingInstance, "stimulateFire", new Class<?>[] { double.class, double.class, double.class, int.class }, end.x, end.y, end.z, 1);
        syncDragonBreathState(player, true);

        firing = true;
        soundCooldown = DRAGON_BREATH_SOUND_INTERVAL - 1;
        playBreathSound(player);
    }

    private void syncDragonBreathState(ServerPlayer player, boolean active)
    {
        syncNativeState(player,
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.method("setBreathingFire", active),
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.field("fireBreathTicks", active ? DRAGON_BREATH_TICKS_ACTIVE : 0),
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.field("fireStopTicks", 0)
        );
    }

    private boolean usesContinuousDragonBreath()
    {
        return "fire".equalsIgnoreCase(element)
                || "ice".equalsIgnoreCase(element)
                || "lightning".equalsIgnoreCase(element);
    }

    private boolean isDragonBreatherInstance()
    {
        Class<?> type = livingInstance == null ? null : livingInstance.getClass();
        while(type != null)
        {
            if(DRAGON_BASE_CLASS_NAME.equals(type.getName()))
            {
                return true;
            }
            type = type.getSuperclass();
        }
        return false;
    }

    private void setDragonBreathActive(boolean active)
    {
        invokeNativeMethod(livingInstance, "setBreathingFire", new Class<?>[] { boolean.class }, active);
        setNativeIntField("fireBreathTicks", active ? DRAGON_BREATH_TICKS_ACTIVE : 0);
        setNativeIntField("fireStopTicks", 0);
    }

    private void setNativeIntField(String fieldName, int value)
    {
        if(livingInstance == null)
        {
            return;
        }
        try
        {
            Class<?> type = livingInstance.getClass();
            while(type != null)
            {
                try
                {
                    java.lang.reflect.Field field = type.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    field.setInt(livingInstance, value);
                    return;
                }
                catch(NoSuchFieldException ignored)
                {
                    type = type.getSuperclass();
                }
            }
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    @Override
    public IceAndFireDragonChargeAbility copy()
    {
        IceAndFireDragonChargeAbility ability = new IceAndFireDragonChargeAbility();
        copyBridgeFieldsTo(ability);
        ability.element = this.element;
        ability.range = this.range;
        ability.speed = this.speed;
        return ability;
    }
}

