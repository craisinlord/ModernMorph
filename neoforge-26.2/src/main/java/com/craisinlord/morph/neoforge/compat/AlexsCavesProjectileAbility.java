package com.craisinlord.morph.neoforge.compat;

import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class AlexsCavesProjectileAbility extends BridgeAbility<AlexsCavesProjectileAbility>
{
    public String projectile;
    public Double range;
    public Double velocity;

    public AlexsCavesProjectileAbility()
    {
        type = "abilityAlexsCavesProjectile";
    }

    @Override
    public void addHooks()
    {
        if(projectile == null) projectile = "water_bolt";
        if(cooldown == null) cooldown = 50;
        if(range == null) range = 36.0D;
        if(velocity == null) velocity = 1.35D;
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
        shootEntity(entity, direction, velocity.floatValue(), 0.0F);
        addFreshEntity(serverLevel, entity);
        playProjectileSound(player);
        return true;
    }

    private Entity createProjectile(ServerLevel level, ServerPlayer player)
    {
        return switch (projectile.toLowerCase())
        {
            case "tephra" -> createEntity("alexscaves:tephra", level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
            case "gumball" -> {
                Entity gumball = createEntity("alexscaves:gumball", level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
                invokeAny(gumball, new String[] { "setMaximumBounces" }, new Class<?>[] { int.class }, 4);
                invokeAny(gumball, new String[] { "setDamage" }, new Class<?>[] { float.class }, 6.0F);
                invokeAny(gumball, new String[] { "setTargetsOnBounce" }, new Class<?>[] { boolean.class }, true);
                setEntityOwner(gumball, player);
                yield gumball;
            }
            case "ink_bomb" -> {
                Entity bomb = createEntity("alexscaves:ink_bomb", level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
                setEntityOwner(bomb, player);
                yield bomb;
            }
            default -> {
                Entity bolt = createEntity("alexscaves:water_bolt", level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
                invokeAny(bolt, new String[] { "setOwner" }, new Class<?>[] { net.minecraft.world.entity.Entity.class }, player);
                try
                {
                    java.lang.reflect.Field field = bolt == null ? null : bolt.getClass().getField("seekAmount");
                    if(field != null)
                    {
                        field.setFloat(bolt, 0.15F);
                    }
                }
                catch(ReflectiveOperationException | RuntimeException ignored)
                {
                }
                yield bolt;
            }
        };
    }

    private void playProjectileSound(ServerPlayer player)
    {
        SoundEvent sound = switch (projectile.toLowerCase())
        {
            case "tephra" -> ACSoundRegistry.TEPHRA_WHISTLE.get();
            case "gumball" -> ACSoundRegistry.GUMBALL_LAUNCH.get();
            case "ink_bomb" -> ACSoundRegistry.SEA_STAFF_CAST.get();
            default -> ACSoundRegistry.SEA_STAFF_CAST.get();
        };
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public AlexsCavesProjectileAbility copy()
    {
        AlexsCavesProjectileAbility ability = new AlexsCavesProjectileAbility();
        copyBridgeFieldsTo(ability);
        ability.projectile = this.projectile;
        ability.range = this.range;
        ability.velocity = this.velocity;
        return ability;
    }
}
