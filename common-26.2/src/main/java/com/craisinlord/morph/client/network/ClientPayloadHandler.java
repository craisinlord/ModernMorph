package com.craisinlord.morph.client.network;

import com.craisinlord.morph.api.morph.MorphVariant;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.common.morph.save.PlayerMorphData;
import com.craisinlord.morph.common.packet.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.craisinlord.morph.common.morph.MorphHandler;
import com.craisinlord.morph.platform.PacketContext;
import com.craisinlord.morph.client.util.ClientScreenCompat;

public class ClientPayloadHandler {

    public static void handlePacketAcquisition(PacketAcquisition msg, PacketContext context) {
        Minecraft mc = Minecraft.getInstance();
        // can recieve these before the level exists on join, just drop them
        if (mc.level == null) return;
        
        Entity origin = mc.level.getEntity(msg.originId);
        Entity acquired = mc.level.getEntity(msg.acquiredId);

        if(origin instanceof LivingEntity && acquired instanceof LivingEntity)
        {
            LivingEntity livingAcquired = (LivingEntity)acquired;
            com.craisinlord.morph.client.entity.EntityAcquisition ent = Morph.acquisitionEntityType.create(mc.level, EntitySpawnReason.LOAD);
            if (ent != null) {
                ent.setTargets((LivingEntity)origin, livingAcquired, msg.isMorphAcquisition);
                mc.level.addEntity(ent);
            }
            
            if(livingAcquired != mc.player)
            {
                livingAcquired.remove(Entity.RemovalReason.DISCARDED);
            }
            else
            {
                if (origin instanceof net.minecraft.world.entity.LivingEntity livingOrigin) {
                    livingAcquired.setYRot(livingOrigin.getYRot());
                    livingAcquired.setXRot(livingOrigin.getXRot());
                    livingAcquired.yHeadRot = livingOrigin.yHeadRot;
                    livingAcquired.yBodyRot = livingOrigin.yBodyRot;
                }
            }

            //block the hurt overlay/death rotation
            livingAcquired.setPos(acquired.getX(), acquired.getY(), acquired.getZ());
            livingAcquired.setYRot(acquired.getYRot());
            livingAcquired.setXRot(acquired.getXRot());
            
            livingAcquired.yBodyRotO = livingAcquired.yBodyRot;
            livingAcquired.oAttackAnim = livingAcquired.attackAnim;
            livingAcquired.yHeadRotO = livingAcquired.yHeadRot;
            livingAcquired.yRotO = livingAcquired.getYRot();
            livingAcquired.xRotO = livingAcquired.getXRot();
            livingAcquired.deathTime = 0;
            livingAcquired.hurtTime = 0;
        }
    }

    public static void handlePacketInvalidateClientHealth(PacketInvalidateClientHealth msg, PacketContext context) {
        // Minecraft.getInstance().player.hasValidHealth = false;
    }

    public static void handlePacketUpdateMorph(PacketUpdateMorph msg, PacketContext context) {
        MorphVariant variant = MorphVariant.createFromNBT(msg.nbt);
        Morph.clientEventHandler.updateMorph(variant);
    }

    public static void handlePacketUpdateBiomassValue(PacketUpdateBiomassValue msg, PacketContext context) {
        Morph.clientEventHandler.getMorphData().biomass = msg.value;
        Morph.clientEventHandler.updateBiomassHud();
    }

    public static void handlePacketUpdateBiomassUpgrades(PacketUpdateBiomassUpgrades msg, PacketContext context) {
        Morph.clientEventHandler.getMorphData().upgrades = msg.upgrades;
        Morph.clientEventHandler.updateBiomassHud();
    }

    public static void handlePacketPlayerData(PacketPlayerData msg, PacketContext context) {
        PlayerMorphData playerMorphData = new PlayerMorphData();
        playerMorphData.read(msg.nbt);
        Morph.clientEventHandler.setPlayerMorphData(playerMorphData);
    }

    public static void handlePacketOpenGenerator(PacketOpenGenerator msg, PacketContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        if(msg.targetId >= 0)
        {
            Entity target = mc.level.getEntity(msg.targetId);

            if(target instanceof LivingEntity && !(target instanceof Player))
            {
                LivingEntity living = (LivingEntity)target;

                openScreenReflectively("com.craisinlord.morph.client.gui.nbt.WorkspaceNbt", new Class[]{net.minecraft.client.gui.screens.Screen.class, LivingEntity.class}, new Object[]{ClientScreenCompat.getCurrentScreen(mc), living});
            }
        }
        else
        {
            openScreenReflectively("com.craisinlord.morph.client.gui.mob.WorkspaceMobData", new Class[]{net.minecraft.client.gui.screens.Screen.class}, new Object[]{ClientScreenCompat.getCurrentScreen(mc)});
        }
    }

    public static void handlePacketMorphInfo(PacketMorphInfo msg, PacketContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Entity entity = mc.level.getEntity(msg.entId);
        if(entity instanceof Player && !entity.isRemoved())
        {
            MorphHandler.INSTANCE.getMorphInfo((Player)entity).read(msg.nbt);
        }
    }

    public static void handlePacketTriggerAnimation(PacketTriggerAnimation msg, PacketContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Entity entity = mc.level.getEntity(msg.playerId);
        if(entity instanceof Player player && !entity.isRemoved())
        {
            var info = MorphHandler.INSTANCE.getMorphInfo(player);
            if(info.isMorphed())
            {
                LivingEntity livingInstance = info.nextState.getEntityInstance(mc.level, player);
                invokeStaticIfPresent("com.craisinlord.morph.client.render.GeckoLibCompat", "triggerAnimation", new Class[]{LivingEntity.class, String.class, String.class}, livingInstance, msg.controllerName, msg.animName);
            }
        }
    }

    private static void openScreenReflectively(String className, Class<?>[] parameterTypes, Object[] args) {
        Minecraft mc = Minecraft.getInstance();
        try
        {
            Class<?> screenClass = Class.forName(className);
            Object screen = screenClass.getConstructor(parameterTypes).newInstance(args);
            ClientScreenCompat.setScreen(mc, (net.minecraft.client.gui.screens.Screen)screen);
        }
        catch(ReflectiveOperationException ignored)
        {
        }
    }

    private static void invokeStaticIfPresent(String className, String methodName, Class<?>[] parameterTypes, Object... args) {
        try
        {
            Class<?> clazz = Class.forName(className);
            clazz.getMethod(methodName, parameterTypes).invoke(null, args);
        }
        catch(ReflectiveOperationException ignored)
        {
        }
    }

    public static void handlePacketSyncNativeAbilityState(PacketSyncNativeAbilityState msg, PacketContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Entity entity = mc.level.getEntity(msg.playerId);
        if(entity instanceof Player player && !entity.isRemoved())
        {
            var info = MorphHandler.INSTANCE.getMorphInfo(player);
            if(info.isMorphed())
            {
                LivingEntity livingInstance = info.nextState.getEntityInstance(mc.level, player);
                for(PacketSyncNativeAbilityState.Op op : msg.ops)
                {
                    applyNativeStateOp(livingInstance, op);
                }
            }
        }
    }

    private static void applyNativeStateOp(LivingEntity livingInstance, PacketSyncNativeAbilityState.Op op) {
        try
        {
            switch(op.kind)
            {
                case FIELD_VEC3 ->
                {
                    java.lang.reflect.Field field = findField(livingInstance.getClass(), op.name);
                    field.set(livingInstance, op.value);
                }
                case FIELD_INT ->
                {
                    java.lang.reflect.Field field = findField(livingInstance.getClass(), op.name);
                    field.setInt(livingInstance, (Integer)op.value);
                }
                case FIELD_BOOLEAN ->
                {
                    java.lang.reflect.Field field = findField(livingInstance.getClass(), op.name);
                    field.setBoolean(livingInstance, (Boolean)op.value);
                }
                case METHOD_BOOLEAN -> findMethod(livingInstance.getClass(), op.name, boolean.class).invoke(livingInstance, op.value);
                case METHOD_INT -> findMethod(livingInstance.getClass(), op.name, int.class).invoke(livingInstance, op.value);
                case METHOD_VEC3 -> findMethod(livingInstance.getClass(), op.name, net.minecraft.world.phys.Vec3.class).invoke(livingInstance, op.value);
                case METHOD_NO_ARG -> findMethod(livingInstance.getClass(), op.name).invoke(livingInstance);
                case METHOD_ENUM -> applyEnumMethod(livingInstance, op);
                case NATIVE_ANIM_FIELD -> applyNativeAnimField(livingInstance, op.name);
                case NATIVE_ANIMATION_STATE_START -> applyNativeAnimationStateStart(livingInstance, op.name, (Integer)op.value);
            }
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
        }
    }

    private static void applyEnumMethod(LivingEntity livingInstance, PacketSyncNativeAbilityState.Op op) throws ReflectiveOperationException {
        String[] parts = (String[])op.value;
        @SuppressWarnings({"unchecked", "rawtypes"})
        Enum<?> enumValue = Enum.valueOf((Class<? extends Enum>)Class.forName(parts[0]), parts[1]);
        for(java.lang.reflect.Method method : livingInstance.getClass().getMethods())
        {
            if(method.getName().equals(op.name) && method.getParameterCount() == 1 && method.getParameterTypes()[0].isInstance(enumValue))
            {
                method.invoke(livingInstance, enumValue);
                return;
            }
        }
    }

    private static void applyNativeAnimField(LivingEntity livingInstance, String animationFieldName) throws ReflectiveOperationException {
        java.lang.reflect.Field field = findField(livingInstance.getClass(), animationFieldName);
        Object animation = field.get(null);
        for(java.lang.reflect.Method method : livingInstance.getClass().getMethods())
        {
            if(method.getName().equals("setAnimation") && method.getParameterCount() == 1 && method.getParameterTypes()[0].isInstance(animation))
            {
                method.invoke(livingInstance, animation);
                return;
            }
        }
    }

    private static void applyNativeAnimationStateStart(LivingEntity livingInstance, String stateName, int tick) throws ReflectiveOperationException {
        java.lang.reflect.Method getter = findMethod(livingInstance.getClass(), "getAnimationState", String.class);
        Object state = getter.invoke(livingInstance, stateName);
        if(state == null)
        {
            return;
        }
        state.getClass().getMethod("start", int.class).invoke(state, tick);
    }

    private static java.lang.reflect.Field findField(Class<?> owner, String name) throws NoSuchFieldException {
        Class<?> current = owner;
        while(current != null)
        {
            try
            {
                java.lang.reflect.Field field = current.getDeclaredField(name);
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

    private static java.lang.reflect.Method findMethod(Class<?> owner, String name, Class<?>... paramTypes) throws NoSuchMethodException {
        Class<?> current = owner;
        while(current != null)
        {
            try
            {
                java.lang.reflect.Method method = current.getDeclaredMethod(name, paramTypes);
                method.setAccessible(true);
                return method;
            }
            catch(NoSuchMethodException ignored)
            {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException(name);
    }

}
