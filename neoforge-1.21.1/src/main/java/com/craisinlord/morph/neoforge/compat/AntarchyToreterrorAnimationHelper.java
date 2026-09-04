package com.craisinlord.morph.neoforge.compat;

import com.craisinlord.morph.common.packet.PacketSyncNativeAbilityState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

final class AntarchyToreterrorAnimationHelper
{
    private static final String TORETERROR_CLASS = "com.craisinlord.antarchy.content.entity.ToreterrorEntity";
    private static final int ANIM_SHOOT = 2;
    private static final int ANIM_JUMP_ATTACK = 3;
    private static final int ANIM_SPIN_START = 4;
    private static final int ATTACK_BOMBERS = 1;

    static void primeShoot(BridgeAbility<?> ability, ServerPlayer player, Object nativeEntity, String nativeClassName)
    {
        if(!isToreterror(nativeEntity, nativeClassName))
        {
            return;
        }

        List<PacketSyncNativeAbilityState.Op> ops = new ArrayList<>();
        setInt(nativeEntity, "shootAnimTicks", 75, ops);
        setInt(nativeEntity, "shootAttackType", ATTACK_BOMBERS, ops);
        setBoolean(nativeEntity, "shootBomberFired", true, ops);
        setBoolean(nativeEntity, "shootBomberFiredSecond", true, ops);
        setInt(nativeEntity, "rapidFireNextTick", 999, ops);
        setAnimationState(ability, nativeEntity, ANIM_SHOOT, ops);
        sync(ability, player, ops);
    }

    static void primeJump(BridgeAbility<?> ability, ServerPlayer player, Object nativeEntity, String nativeClassName, int jumpTicks)
    {
        if(!isToreterror(nativeEntity, nativeClassName))
        {
            return;
        }

        List<PacketSyncNativeAbilityState.Op> ops = new ArrayList<>();
        setInt(nativeEntity, "jumpAnimTicks", Math.max(1, jumpTicks), ops);
        setBoolean(nativeEntity, "jumpLaunched", true, ops);
        setBoolean(nativeEntity, "jumpAirborne", false, ops);
        setBoolean(nativeEntity, "shockwaveApplied", true, ops);
        setAnimationState(ability, nativeEntity, ANIM_JUMP_ATTACK, ops);
        sync(ability, player, ops);
    }

    static void primeSpin(BridgeAbility<?> ability, ServerPlayer player, Object nativeEntity, String nativeClassName, int loopTicks)
    {
        if(!isToreterror(nativeEntity, nativeClassName))
        {
            return;
        }

        if(nativeEntity instanceof Mob mob)
        {
            mob.setTarget(ability.getLookTarget(player, 16.0D, 2.0D));
        }

        Vec3 direction = player.getViewVector(1.0F);
        direction = new Vec3(direction.x, 0.0D, direction.z);
        if(direction.lengthSqr() <= 1.0E-4D)
        {
            direction = new Vec3(0.0D, 0.0D, 1.0D);
        }
        else
        {
            direction = direction.normalize();
        }

        List<PacketSyncNativeAbilityState.Op> ops = new ArrayList<>();
        setInt(nativeEntity, "spinStartTicks", 5, ops);
        setInt(nativeEntity, "spinLoopTotalTicks", Math.max(1, loopTicks), ops);
        setInt(nativeEntity, "spinLoopTicks", Math.max(1, loopTicks), ops);
        setInt(nativeEntity, "spinEndTicks", 0, ops);
        setInt(nativeEntity, "spinStuckTicks", 0, ops);
        setInt(nativeEntity, "spinProgressTicks", 0, ops);
        setInt(nativeEntity, "spinStrafeSign", 1, ops);
        setVec3(nativeEntity, "spinProgressAnchor", player.position(), ops);
        setVec3(nativeEntity, "spinDirection", direction, ops);
        setAnimationState(ability, nativeEntity, ANIM_SPIN_START, ops);
        sync(ability, player, ops);
    }

    private static boolean isToreterror(Object nativeEntity, String nativeClassName)
    {
        if(nativeEntity == null)
        {
            return false;
        }
        String expectedClass = nativeClassName == null ? TORETERROR_CLASS : nativeClassName;
        return nativeEntity.getClass().getName().equals(expectedClass);
    }

    private static void setAnimationState(BridgeAbility<?> ability, Object nativeEntity, int state, List<PacketSyncNativeAbilityState.Op> ops)
    {
        ability.invokeNativeMethod(nativeEntity, "setAnimationState", new Class<?>[] { int.class }, state);
        ops.add(PacketSyncNativeAbilityState.Op.methodInt("setAnimationState", state));
    }

    private static void setInt(Object nativeEntity, String fieldName, int value, List<PacketSyncNativeAbilityState.Op> ops)
    {
        try
        {
            Field field = findField(nativeEntity.getClass(), fieldName);
            field.setInt(nativeEntity, value);
            ops.add(PacketSyncNativeAbilityState.Op.fieldInt(fieldName, value));
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    private static void setBoolean(Object nativeEntity, String fieldName, boolean value, List<PacketSyncNativeAbilityState.Op> ops)
    {
        try
        {
            Field field = findField(nativeEntity.getClass(), fieldName);
            field.setBoolean(nativeEntity, value);
            ops.add(PacketSyncNativeAbilityState.Op.fieldBoolean(fieldName, value));
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    private static void setVec3(Object nativeEntity, String fieldName, Vec3 value, List<PacketSyncNativeAbilityState.Op> ops)
    {
        try
        {
            Field field = findField(nativeEntity.getClass(), fieldName);
            field.set(nativeEntity, value);
            ops.add(PacketSyncNativeAbilityState.Op.fieldVec3(fieldName, value));
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    private static void sync(BridgeAbility<?> ability, ServerPlayer player, List<PacketSyncNativeAbilityState.Op> ops)
    {
        if(!ops.isEmpty())
        {
            ability.syncNativeState(player, ops.toArray(new PacketSyncNativeAbilityState.Op[0]));
        }
    }

    private static Field findField(Class<?> owner, String name) throws NoSuchFieldException
    {
        Class<?> current = owner;
        while(current != null)
        {
            try
            {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            }
            catch(NoSuchFieldException ignored)
            {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private AntarchyToreterrorAnimationHelper()
    {
    }
}
