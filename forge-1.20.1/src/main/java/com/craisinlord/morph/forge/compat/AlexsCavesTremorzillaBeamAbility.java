package com.craisinlord.morph.forge.compat;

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
    public Double range;
    public Double damage;
    public Integer fireTicks;

    public AlexsCavesTremorzillaBeamAbility()
    {
        type = "abilityAlexsCavesTremorzillaBeam";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 160;
        if(range == null) range = 64.0D;
        if(damage == null) damage = 18.0D;
        if(fireTicks == null) fireTicks = 4;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getViewVector(1.0F).scale(range));
        if(livingInstance != null && livingInstance.getClass().getName().equals("com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity"))
        {
            setTremorzillaBeamServerTarget(end);
            invokeTremorzilla("setFiring", new Class<?>[] { boolean.class }, true);
            invokeTremorzilla("setCharge", new Class<?>[] { int.class }, 100);
            invokeTremorzilla("setBeamEndPosition", new Class<?>[] { Vec3.class }, end);

            syncNativeState(player,
                    com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.field("beamServerTarget", end),
                    com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.method("setFiring", true),
                    com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.method("setCharge", 100),
                    com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.method("setBeamEndPosition", end)
            );
        }
        AABB beamBox = new AABB(start, end).inflate(1.5D);
        for(LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, beamBox, entity -> entity.isAlive() && entity != player))
        {
            target.hurt(serverLevel.damageSources().source(DamageTypes.MAGIC, player), damage.floatValue());
            target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), fireTicks * 20));
        }
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), ACSoundRegistry.TREMORZILLA_BEAM_START.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
        return true;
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

    @Override
    public AlexsCavesTremorzillaBeamAbility copy()
    {
        AlexsCavesTremorzillaBeamAbility ability = new AlexsCavesTremorzillaBeamAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        ability.damage = this.damage;
        ability.fireTicks = this.fireTicks;
        return ability;
    }
}

