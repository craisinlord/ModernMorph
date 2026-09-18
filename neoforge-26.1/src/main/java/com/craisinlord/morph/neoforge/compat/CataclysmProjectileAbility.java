package com.craisinlord.morph.neoforge.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Constructor;

public class CataclysmProjectileAbility extends BridgeAbility<CataclysmProjectileAbility>
{
    public String projectile;
    public Double range;
    public Double velocity;
    public Double damage;
    public Double hpDamage;
    public Integer duration;
    public Boolean soul;
    public Boolean fire;
    public Integer setup;
    public Integer head;
    public Double beamDirection;

    public CataclysmProjectileAbility()
    {
        type = "abilityCataclysmProjectile";
    }

    @Override
    public void addHooks()
    {
        if(projectile == null) projectile = "wither_missile";
        if(cooldown == null) cooldown = 60;
        if(range == null) range = 40.0D;
        if(velocity == null) velocity = 1.35D;
        if(damage == null) damage = 8.0D;
        if(hpDamage == null) hpDamage = 0.0D;
        if(duration == null) duration = 40;
        if(head == null) head = 0;
        if(beamDirection == null) beamDirection = 0.0D;
        super.addHooks();
    }

    @Override
    protected boolean use(ServerPlayer player)
    {
        if(!(player.level() instanceof ServerLevel serverLevel))
        {
            return false;
        }
        Entity projectileEntity = createProjectile(serverLevel, player);
        if(projectileEntity == null)
        {
            return false;
        }
        serverLevel.addFreshEntity(projectileEntity);
        playProjectileSound(player);
        return true;
    }

    private Entity createProjectile(ServerLevel level, ServerPlayer player)
    {
        return switch (projectile.toLowerCase())
        {
            case "death_laser_beam" -> createBeam(level, player, entityId(), "com.github.L_Ender.cataclysm.entity.projectile.Death_Laser_Beam_Entity", false);
            case "abyss_blast" -> createBeam(level, player, entityId(), "com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Abyss_Blast_Entity", true);
            default -> createLaunchedProjectile(level, player);
        };
    }

    private Entity createLaunchedProjectile(ServerLevel level, ServerPlayer player)
    {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(entityId())).orElse(null);
        if(type == null)
        {
            return null;
        }
        Entity entity = constructOwned(type, level, player);
        if(entity == null)
        {
            entity = type.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        }
        if(entity == null)
        {
            return null;
        }
        Vec3 direction = player.getViewVector(1.0F).normalize();
        Vec3 origin = player.getEyePosition().add(direction.scale(1.2D));
        positionEntity(entity, origin.x, origin.y, origin.z);
        orientEntity(entity, player.getYRot(), player.getXRot());
        if(entity instanceof Projectile projectileEntity)
        {
            projectileEntity.setOwner(player);
            projectileEntity.shoot(direction.x, direction.y, direction.z, velocity.floatValue(), 0.5F);
        }
        else
        {
            setEntityDeltaMovement(entity, direction.scale(velocity));
        }
        invoke(entity, "setDamage", new Class<?>[] { float.class }, damage.floatValue());
        invoke(entity, "setHpDamage", new Class<?>[] { float.class }, hpDamage.floatValue());
        if(setup != null)
        {
            invoke(entity, "setUp", new Class<?>[] { int.class }, setup);
        }
        if(soul != null)
        {
            invoke(entity, "setSoul", new Class<?>[] { boolean.class }, soul);
        }
        if(fire != null)
        {
            invoke(entity, "setFire", new Class<?>[] { boolean.class }, fire);
        }
        invoke(entity, "setFired", new Class<?>[] { boolean.class }, true);
        return entity;
    }

    private Entity constructOwned(EntityType<?> type, ServerLevel level, ServerPlayer player)
    {
        String className = projectileClassName();
        if(className == null)
        {
            return null;
        }
        try
        {
            Class<?> owner = Class.forName(className);
            for(Constructor<?> constructor : owner.getConstructors())
            {
                Class<?>[] parameters = constructor.getParameterTypes();
                if(parameters.length == 3 && Level.class.isAssignableFrom(parameters[0]) && LivingEntity.class.isAssignableFrom(parameters[1]))
                {
                    if(parameters[2] == Vec3.class)
                    {
                        return (Entity)constructor.newInstance(level, player, player.getViewVector(1.0F).normalize());
                    }
                    if(parameters[2] == boolean.class)
                    {
                        return (Entity)constructor.newInstance(level, player, false);
                    }
                }
                if(parameters.length == 3 && EntityType.class.isAssignableFrom(parameters[0]) && Level.class.isAssignableFrom(parameters[1]) && LivingEntity.class.isAssignableFrom(parameters[2]))
                {
                    return (Entity)constructor.newInstance(type, level, player);
                }
                if(parameters.length == 4 && LivingEntity.class.isAssignableFrom(parameters[0]) && parameters[1] == Vec3.class && Level.class.isAssignableFrom(parameters[2]) && parameters[3] == float.class)
                {
                    return (Entity)constructor.newInstance(player, player.getViewVector(1.0F).normalize(), level, damage.floatValue());
                }
            }
        }
        catch(ReflectiveOperationException | LinkageError | RuntimeException ignored)
        {
        }
        return null;
    }

    private Entity createBeam(ServerLevel level, ServerPlayer player, String entityId, String className, boolean hasBeamDirection)
    {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(entityId)).orElse(null);
        if(type == null)
        {
            return null;
        }
        try
        {
            Vec3 origin = player.getEyePosition().add(player.getViewVector(1.0F).scale(1.0D));
            Class<?> owner = Class.forName(className);
            if(hasBeamDirection)
            {
                return (Entity)owner.getConstructor(EntityType.class, Level.class, LivingEntity.class, double.class, double.class, double.class, float.class, float.class, int.class, float.class, float.class, float.class)
                        .newInstance(type, level, player, origin.x, origin.y, origin.z, player.getYRot(), player.getXRot(), duration, damage.floatValue(), hpDamage.floatValue(), beamDirection.floatValue());
            }
            Entity entity = (Entity)owner.getConstructor(EntityType.class, Level.class, LivingEntity.class, double.class, double.class, double.class, float.class, float.class, int.class, float.class, float.class)
                    .newInstance(type, level, player, origin.x, origin.y, origin.z, player.getYRot(), player.getXRot(), duration, damage.floatValue(), hpDamage.floatValue());
            if(fire != null)
            {
                invoke(entity, "setFire", new Class<?>[] { boolean.class }, fire);
            }
            if(head != null)
            {
                invoke(entity, "setHead", new Class<?>[] { int.class }, head);
            }
            return entity;
        }
        catch(ReflectiveOperationException | LinkageError | RuntimeException ignored)
        {
            return null;
        }
    }

    private String entityId()
    {
        return "cataclysm:" + switch (projectile.toLowerCase())
        {
            case "ignis_fireball" -> "ignis_fireball";
            case "ignis_abyss_fireball" -> "ignis_abyss_fireball";
            case "lava_bomb" -> "lava_bomb";
            case "flare_bomb" -> "flare_bomb";
            case "ender_guardian_bullet" -> "ender_guardian_bullet";
            case "death_laser_beam" -> "death_laser_beam";
            case "abyss_blast" -> "abyss_blast";
            case "void_scatter_arrow" -> "void_scatter_arrow";
            case "amethyst_cluster_projectile" -> "amethyst_cluster_projectile";
            case "axe_blade" -> "axe_blade";
            case "phantom_arrow" -> "phantom_arrow";
            case "phantom_halberd" -> "phantom_halberd";
            case "blazing_bone" -> "blazing_bone";
            case "lionfish_spike" -> "lionfish_spike";
            case "urchin_spike" -> "urchin_spike";
            case "poison_dart" -> "poison_dart";
            case "water_spear" -> "water_spear";
            case "lightning_spear" -> "lightning_spear";
            case "tidal_hook" -> "tidal_hook";
            case "tidal_tentacle" -> "tidal_tentacle";
            case "void_howitzer" -> "void_howitzer";
            case "wither_homing_missile" -> "wither_homing_missile";
            case "wither_howitzer" -> "wither_howitzer";
            default -> "wither_missile";
        };
    }

    private String projectileClassName()
    {
        return switch (projectile.toLowerCase())
        {
            case "ignis_fireball" -> "com.github.L_Ender.cataclysm.entity.projectile.Ignis_Fireball_Entity";
            case "ignis_abyss_fireball" -> "com.github.L_Ender.cataclysm.entity.projectile.Ignis_Abyss_Fireball_Entity";
            case "lava_bomb" -> "com.github.L_Ender.cataclysm.entity.projectile.Lava_Bomb_Entity";
            case "flare_bomb" -> "com.github.L_Ender.cataclysm.entity.projectile.Flare_Bomb_Entity";
            case "ender_guardian_bullet" -> "com.github.L_Ender.cataclysm.entity.projectile.Ender_Guardian_Bullet_Entity";
            case "wither_missile" -> "com.github.L_Ender.cataclysm.entity.projectile.Wither_Missile_Entity";
            case "wither_homing_missile" -> "com.github.L_Ender.cataclysm.entity.projectile.Wither_Homing_Missile_Entity";
            case "wither_howitzer" -> "com.github.L_Ender.cataclysm.entity.projectile.Wither_Howitzer_Entity";
            default -> null;
        };
    }

    private void invoke(Entity entity, String methodName, Class<?>[] parameterTypes, Object... args)
    {
        try
        {
            entity.getClass().getMethod(methodName, parameterTypes).invoke(entity, args);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    private void playProjectileSound(ServerPlayer player)
    {
        String soundId = soundEventId != null ? soundEventId : switch (projectile.toLowerCase())
        {
            case "death_laser_beam" -> "cataclysm:death_laser";
            case "abyss_blast" -> "cataclysm:abyss_blast";
            case "ignis_fireball", "ignis_abyss_fireball" -> "cataclysm:flamethrower";
            case "lava_bomb", "flare_bomb" -> "cataclysm:monstrosityshoot";
            case "ender_guardian_bullet" -> "cataclysm:enderguardianattack";
            case "water_spear", "lightning_spear", "phantom_halberd" -> "cataclysm:maledictus_spear";
            case "wither_missile", "wither_homing_missile", "wither_howitzer" -> "cataclysm:rocket_launch";
            default -> null;
        };
        SoundEvent sound = resolveSound(soundId);
        if(sound != null)
        {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, soundVolume.floatValue(), soundPitch.floatValue());
        }
    }

    @Override
    public CataclysmProjectileAbility copy()
    {
        CataclysmProjectileAbility ability = new CataclysmProjectileAbility();
        copyBridgeFieldsTo(ability);
        ability.type = this.type;
        ability.projectile = this.projectile;
        ability.range = this.range;
        ability.velocity = this.velocity;
        ability.damage = this.damage;
        ability.hpDamage = this.hpDamage;
        ability.duration = this.duration;
        ability.soul = this.soul;
        ability.fire = this.fire;
        ability.setup = this.setup;
        ability.head = this.head;
        ability.beamDirection = this.beamDirection;
        return ability;
    }
}
