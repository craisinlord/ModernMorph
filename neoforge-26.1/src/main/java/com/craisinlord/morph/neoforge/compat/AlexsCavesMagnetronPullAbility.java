package com.craisinlord.morph.neoforge.compat;

import com.github.alexmodguy.alexscaves.server.entity.living.MagnetronEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AlexsCavesMagnetronPullAbility extends BridgeAbility<AlexsCavesMagnetronPullAbility>
{
    public Double radius;
    public Double damage;
    public Double pullStrength;

    public AlexsCavesMagnetronPullAbility()
    {
        type = "abilityAlexsCavesMagnetronPull";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 90;
        if(radius == null) radius = 12.0D;
        if(damage == null) damage = 4.0D;
        if(pullStrength == null) pullStrength = 1.4D;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel level))
        {
            return false;
        }
        if(livingInstance instanceof MagnetronEntity magnetron)
        {
            magnetron.setFormed(true);
            MagnetronEntity.AttackPose pose = player.getRandom().nextBoolean() ? MagnetronEntity.AttackPose.LEFT_PUNCH : MagnetronEntity.AttackPose.RIGHT_PUNCH;
            magnetron.setAttackPose(pose);

            syncNativeState(player,
                    com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodBoolean("setFormed", true),
                    com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState.Op.methodEnum("setAttackPose", pose)
            );
        }
        AABB box = player.getBoundingBox().inflate(radius);
        for(LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, entity -> entity.isAlive() && entity != player))
        {
            if(damage > 0.0D)
            {
                target.hurt(level.damageSources().source(DamageTypes.MOB_ATTACK, player), damage.floatValue());
            }
            Vec3 pull = player.position().subtract(target.position()).normalize().scale(pullStrength);
            target.push(pull.x, 0.2D, pull.z);
            target.hurtMarked = true;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ACSoundRegistry.MAGNETRON_ATTACK.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public AlexsCavesMagnetronPullAbility copy()
    {
        AlexsCavesMagnetronPullAbility ability = new AlexsCavesMagnetronPullAbility();
        copyBridgeFieldsTo(ability);
        ability.radius = this.radius;
        ability.damage = this.damage;
        ability.pullStrength = this.pullStrength;
        return ability;
    }
}
