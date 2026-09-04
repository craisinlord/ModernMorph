package com.craisinlord.morph.neoforge.compat;

import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AlexsCavesTremorzillaBeamAbility extends BridgeAbility<AlexsCavesTremorzillaBeamAbility>
{
    private static final String TREMORZILLA_CLASS_NAME = "com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity";
    private static final int DAMAGE_INTERVAL_TICKS = 5;

    public Double range;
    public Double damage;
    public Integer fireTicks;
    public Integer beamDurationTicks;

    private transient boolean firing;
    private transient int ticksRemaining;
    private transient int ticksSinceLastDamage;

    public AlexsCavesTremorzillaBeamAbility()
    {
        type = "abilityAlexsCavesTremorzillaBeam";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 600;
        if(holdToUse == null) holdToUse = true;
        if(range == null) range = 64.0D;
        if(damage == null) damage = 5.0D;
        if(fireTicks == null) fireTicks = 4;
        if(beamDurationTicks == null) beamDurationTicks = 200;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel) || livingInstance == null
                || !livingInstance.getClass().getName().equals(TREMORZILLA_CLASS_NAME))
        {
            return false;
        }

        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getViewVector(1.0F).scale(range));

        setTremorzillaBeamServerTarget(end);
        invokeTremorzilla("setFiring", new Class<?>[] { boolean.class }, true);
        invokeTremorzilla("setCharge", new Class<?>[] { int.class }, 100);
        invokeTremorzilla("setBeamEndPosition", new Class<?>[] { Vec3.class }, end);
        setTremorzillaMaxBeamTime(beamDurationTicks);

        syncNativeState(player,
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.fieldVec3("beamServerTarget", end),
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodBoolean("setFiring", true),
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodInt("setCharge", 100),
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodVec3("setBeamEndPosition", end)
        );

        firing = true;
        ticksRemaining = beamDurationTicks;
        ticksSinceLastDamage = 0;

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ACSoundRegistry.TREMORZILLA_BEAM_START.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
        return true;
    }

    @Override
    public void tick(float strength)
    {
        if(!firing)
        {
            return;
        }

        if(!(player instanceof ServerPlayer) || !(player.level() instanceof ServerLevel serverLevel)
                || livingInstance == null || !livingInstance.getClass().getName().equals(TREMORZILLA_CLASS_NAME))
        {
            firing = false;
            return;
        }

        ticksRemaining--;
        if(ticksRemaining <= 0)
        {
            stopFiring(player);
            return;
        }

        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getViewVector(1.0F).scale(range));

        setTremorzillaBeamServerTarget(end);
        invokeTremorzilla("setBeamEndPosition", new Class<?>[] { Vec3.class }, end);

        syncNativeState((ServerPlayer)player,
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.fieldVec3("beamServerTarget", end),
                com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodVec3("setBeamEndPosition", end)
        );

        ticksSinceLastDamage++;
        if(ticksSinceLastDamage >= DAMAGE_INTERVAL_TICKS)
        {
            ticksSinceLastDamage = 0;
            AABB beamBox = new AABB(start, end).inflate(1.5D);
            for(LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, beamBox, entity -> entity.isAlive() && entity != player))
            {
                target.hurt(serverLevel.damageSources().source(DamageTypes.MAGIC, player), damage.floatValue());
                target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), fireTicks * 20));
            }
        }
    }

    @Override
    protected void onRelease(ServerPlayer player)
    {
        stopFiring(player);
    }

    private void stopFiring(net.minecraft.world.entity.player.Player player)
    {
        if(!firing)
        {
            return;
        }
        firing = false;
        invokeTremorzilla("setFiring", new Class<?>[] { boolean.class }, false);
        invokeTremorzilla("setBeamEndPosition", new Class<?>[] { Vec3.class }, (Object)null);
        setTremorzillaBeamServerTarget(null);

        if(player instanceof ServerPlayer serverPlayer)
        {
            syncNativeState(serverPlayer,
                    com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodBoolean("setFiring", false),
                    com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodVec3("setBeamEndPosition", null),
                    com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.fieldVec3("beamServerTarget", null)
            );
        }

        startCooldown();
    }

    private void invokeTremorzilla(String methodName, Class<?>[] parameterTypes, Object... args)
    {
        try
        {
            livingInstance.getClass().getMethod(methodName, parameterTypes).invoke(livingInstance, args);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    private void setTremorzillaBeamServerTarget(Vec3 target)
    {
        try
        {
            java.lang.reflect.Field field = livingInstance.getClass().getField("beamServerTarget");
            field.set(livingInstance, target);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    private void setTremorzillaMaxBeamTime(int ticks)
    {
        try
        {
            java.lang.reflect.Field field = livingInstance.getClass().getDeclaredField("maxBeamTime");
            field.setAccessible(true);
            field.set(livingInstance, ticks);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    @Override
    public AlexsCavesTremorzillaBeamAbility copy()
    {
        AlexsCavesTremorzillaBeamAbility ability = new AlexsCavesTremorzillaBeamAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        ability.damage = this.damage;
        ability.fireTicks = this.fireTicks;
        ability.beamDurationTicks = this.beamDurationTicks;
        return ability;
    }
}
