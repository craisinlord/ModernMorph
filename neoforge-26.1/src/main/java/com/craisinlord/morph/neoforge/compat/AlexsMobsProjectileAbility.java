package com.craisinlord.morph.neoforge.compat;

import com.github.alexthe666.alexsmobs.entity.EntityFart;
import com.github.alexthe666.alexsmobs.entity.EntityHemolymph;
import com.github.alexthe666.alexsmobs.entity.EntityIceShard;
import com.github.alexthe666.alexsmobs.entity.EntityMosquitoSpit;
import com.github.alexthe666.alexsmobs.entity.EntitySandShot;
import com.github.alexthe666.alexsmobs.entity.EntityVoidWormShot;
import com.github.alexthe666.alexsmobs.misc.AMSoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class AlexsMobsProjectileAbility extends BridgeAbility<AlexsMobsProjectileAbility>
{
    public String projectile;
    public Double range;
    public Double velocity;

    public AlexsMobsProjectileAbility()
    {
        type = "abilityAlexsMobsProjectile";
    }

    @Override
    public void addHooks()
    {
        if(projectile == null) projectile = "mosquito_spit";
        if(cooldown == null) cooldown = 45;
        if(range == null) range = 32.0D;
        if(velocity == null) velocity = 1.4D;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }
        Entity entity = createProjectile(serverLevel, player);
        if(entity == null)
        {
            return false;
        }
        Vec3 origin = player.getEyePosition().add(player.getViewVector(1.0F).scale(1.0D));
        Vec3 direction = player.getViewVector(1.0F).normalize();
        positionEntity(entity, origin.x, origin.y, origin.z);
        invokeShoot(entity, direction);
        addFreshEntity(serverLevel, entity);
        playProjectileSound(player);
        return true;
    }

    private Entity createProjectile(ServerLevel level, ServerPlayer player)
    {
        return switch (projectile.toLowerCase())
        {
            case "void_worm_shot" -> new EntityVoidWormShot(level, player, false);
            case "sand_shot" -> new EntitySandShot(level, player, false);
            case "hemolymph" -> new EntityHemolymph(level, player, false);
            case "ice_shard" -> new EntityIceShard(level, player.getX(), player.getEyeY(), player.getZ(), 0.0D, 0.0D, 0.0D);
            case "fart" -> new EntityFart(level, player, false);
            default -> new EntityMosquitoSpit(level, player, false);
        };
    }

    private void invokeShoot(Entity entity, Vec3 direction)
    {
        try
        {
            entity.getClass().getMethod("shoot", double.class, double.class, double.class, float.class, float.class)
                    .invoke(entity, direction.x, direction.y, direction.z, velocity.floatValue(), 0.0F);
        }
        catch(ReflectiveOperationException ignored)
        {
            setEntityDeltaMovement(entity, direction.scale(velocity));
        }
    }

    private void playProjectileSound(ServerPlayer player)
    {
        SoundEvent sound = switch (projectile.toLowerCase())
        {
            case "void_worm_shot" -> AMSoundRegistry.VOID_WORM_IDLE.get();
            case "sand_shot" -> AMSoundRegistry.GUSTER_HURT.get();
            case "hemolymph" -> AMSoundRegistry.MOSQUITO_LOOP.get();
            case "ice_shard" -> AMSoundRegistry.FROSTSTALKER_HURT.get();
            case "fart" -> AMSoundRegistry.SCULK_BOOMER_FART.get();
            default -> AMSoundRegistry.MOSQUITO_LOOP.get();
        };
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public AlexsMobsProjectileAbility copy()
    {
        AlexsMobsProjectileAbility ability = new AlexsMobsProjectileAbility();
        copyBridgeFieldsTo(ability);
        ability.projectile = this.projectile;
        ability.range = this.range;
        ability.velocity = this.velocity;
        return ability;
    }
}
