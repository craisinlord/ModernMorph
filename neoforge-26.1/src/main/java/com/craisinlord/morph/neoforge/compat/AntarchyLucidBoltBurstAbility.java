package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.antarchy.content.AntarchySoundEvents;
import com.craisinlord.antarchy.content.entity.lucid.LucidBoltEntity;
import com.craisinlord.antarchy.neoforge.registry.AntarchyNeoforgeEntites;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class AntarchyLucidBoltBurstAbility extends BridgeAbility<AntarchyLucidBoltBurstAbility>
{
    public Double range;
    public Double velocity;
    public Integer shots;
    public Double spread;

    public AntarchyLucidBoltBurstAbility()
    {
        type = "abilityAntarchyLucidBoltBurst";
    }

    @Override
    public void addHooks()
    {
        if(cooldown == null) cooldown = 52;
        if(range == null) range = 40.0D;
        if(velocity == null) velocity = 0.71D;
        if(shots == null) shots = 3;
        if(spread == null) spread = 0.12D;
        if(animControllerName == null) animControllerName = "main_controller";
        if(animName == null) animName = "attack";
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }

        LivingEntity target = getLookTarget(player, range, 1.0D);
        Vec3 origin = player.getEyePosition();
        Vec3 aimPoint = target != null ? target.getEyePosition().add(target.getDeltaMovement().scale(0.35D)) : origin.add(player.getViewVector(1.0F).scale(range));
        Vec3 baseDirection = aimPoint.subtract(origin);
        if(baseDirection.lengthSqr() < 1.0E-6D)
        {
            return false;
        }
        baseDirection = baseDirection.normalize();

        int count = Math.max(1, shots);
        for(int i = 0; i < count; i++)
        {
            Vec3 direction = baseDirection.add(
                    (player.getRandom().nextDouble() - 0.5D) * spread,
                    (player.getRandom().nextDouble() - 0.5D) * spread,
                    (player.getRandom().nextDouble() - 0.5D) * spread
            ).normalize();
            spawnBolt(serverLevel, player, origin.add(direction.scale(0.75D)), direction);
        }

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), AntarchySoundEvents.LUCID_ATTACK.get(), SoundSource.PLAYERS, 0.9F, 1.15F);
        return true;
    }

    private void spawnBolt(ServerLevel serverLevel, ServerPlayer player, Vec3 position, Vec3 direction)
    {
        LucidBoltEntity bolt = new LucidBoltEntity(AntarchyNeoforgeEntites.LUCID_BOLT.get(), player, serverLevel);
        positionEntity(bolt, position.x, position.y, position.z);
        shootEntity(bolt, direction, velocity.floatValue(), 0.0F);
        orientEntity(bolt,
                (float)(Mth.atan2(direction.z, direction.x) * (180.0D / Math.PI)) - 90.0F,
                (float)(-(Mth.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * (180.0D / Math.PI))));
        addFreshEntity(serverLevel, bolt);
    }

    @Override
    public AntarchyLucidBoltBurstAbility copy()
    {
        AntarchyLucidBoltBurstAbility ability = new AntarchyLucidBoltBurstAbility();
        copyBridgeFieldsTo(ability);
        ability.range = this.range;
        ability.velocity = this.velocity;
        ability.shots = this.shots;
        ability.spread = this.spread;
        return ability;
    }
}
