package com.craisinlord.morph.neoforge.compat;

import com.github.alexmodguy.alexscaves.server.entity.item.GumballEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.InkBombEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.TephraEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.WaterBoltEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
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
        entity.setPos(origin.x, origin.y, origin.z);
        if(entity instanceof Projectile projectileEntity)
        {
            projectileEntity.shoot(direction.x, direction.y, direction.z, velocity.floatValue(), 0.0F);
        }
        else
        {
            entity.setDeltaMovement(direction.scale(velocity));
        }
        serverLevel.addFreshEntity(entity);
        playProjectileSound(player);
        return true;
    }

    private Entity createProjectile(ServerLevel level, ServerPlayer player)
    {
        return switch (projectile.toLowerCase())
        {
            case "tephra" -> new TephraEntity(level, player);
            case "gumball" -> {
                GumballEntity gumball = new GumballEntity(level, player);
                gumball.setMaximumBounces(4);
                gumball.setDamage(6.0F);
                gumball.setTargetsOnBounce(true);
                yield gumball;
            }
            case "ink_bomb" -> new InkBombEntity(level, player);
            default -> {
                WaterBoltEntity bolt = new WaterBoltEntity(level, player);
                bolt.seekAmount = 0.15F;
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
