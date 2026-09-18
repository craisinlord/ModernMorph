package com.craisinlord.morph.neoforge.compat;

import com.iafenvoy.iceandfire.registry.IafSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class IceAndFireDragonChargeAbility extends BridgeAbility<IceAndFireDragonChargeAbility>
{
    private static final String DRAGON_BASE_CLASS_NAME = "com.iafenvoy.iceandfire.entity.DragonBaseEntity";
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
        Entity charge = createEntity(projectileEntityId(), serverLevel, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        if(charge == null)
        {
            return false;
        }

        positionEntity(charge, origin.x, origin.y, origin.z);
        setEntityOwner(charge, player);
        orientEntity(charge, player.getYRot(), player.getXRot());
        setEntityDeltaMovement(charge, accel);
        addFreshEntity(serverLevel, charge);
        playBreathSound(player);
        return true;
    }

    private void playBreathSound(ServerPlayer player)
    {
        SoundEvent sound = switch (element.toLowerCase())
        {
            case "ice" -> IafSounds.ICEDRAGON_BREATH.get();
            case "lightning" -> IafSounds.LIGHTNINGDRAGON_BREATH.get();
            case "hydra" -> IafSounds.HYDRA_SPIT.get();
            case "sea_serpent" -> IafSounds.SEA_SERPENT_BREATH.get();
            case "pixie" -> IafSounds.PIXIE_WAND.get();
            default -> IafSounds.FIREDRAGON_BREATH.get();
        };
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.6F, 0.9F + player.getRandom().nextFloat() * 0.15F);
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
        invokeNativeMethod(livingInstance, "breathAttack", new Class<?>[] { double.class, double.class, double.class, boolean.class }, end.x, end.y, end.z, false);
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
        invokeNativeMethod(livingInstance, "breathAttack", new Class<?>[] { double.class, double.class, double.class, boolean.class }, end.x, end.y, end.z, false);
        syncDragonBreathState(player, true);

        firing = true;
        soundCooldown = DRAGON_BREATH_SOUND_INTERVAL - 1;
        playBreathSound(player);
    }

    private void syncDragonBreathState(ServerPlayer player, boolean active)
    {
        syncNativeState(player,
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodBoolean("setBreathingFire", active),
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.fieldInt("fireBreathTicks", active ? DRAGON_BREATH_TICKS_ACTIVE : 0),
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.fieldInt("fireStopTicks", 0)
        );
    }

    private boolean usesContinuousDragonBreath()
    {
        return "fire".equalsIgnoreCase(element)
                || "ice".equalsIgnoreCase(element)
                || "lightning".equalsIgnoreCase(element);
    }

    private String projectileEntityId()
    {
        return switch (element.toLowerCase())
        {
            case "ice" -> "iceandfire:ice_dragon_charge";
            case "lightning" -> "iceandfire:lightning_dragon_charge";
            case "hydra" -> "iceandfire:hydra_breath";
            case "sea_serpent" -> "iceandfire:sea_serpent_bubbles";
            case "pixie" -> "iceandfire:pixie_charge";
            default -> "iceandfire:fire_dragon_charge";
        };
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
