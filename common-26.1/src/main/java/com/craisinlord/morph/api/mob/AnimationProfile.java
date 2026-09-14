package com.craisinlord.morph.api.mob;

import com.craisinlord.morph.Constants;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class AnimationProfile
{
    private static final Map<MethodKey, Method> METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<FieldKey, Field> FIELD_CACHE = new ConcurrentHashMap<>();

    public String controllerName;
    public String idle;
    public String walk;
    public String run;
    public String fly;
    public String swim;
    public String crouch;
    public String fall;

    public Boolean triggerOnStateChange;
    public Boolean flyWhenAirborne;
    public Boolean swimWhenInWater;
    public Boolean sprintUsesRun;
    public Double movingSpeedThresholdSqr;

    public String nativeStateSetter;
    public HashMap<String, Integer> nativeStateValues;
    public HashMap<String, String> nativeStateFields;
    public HashMap<String, Boolean> nativeBooleanSetters;
    public HashMap<String, HashMap<String, Boolean>> stateBooleanSetters;

    public String apply(LivingEntity morphEntity, Player player, @Nullable String lastState)
    {
        String state = selectState(player);
        applyNativeBooleanSetters(morphEntity);
        applyStateBooleanSetters(morphEntity, state);
        applyNativeState(morphEntity, state);

        if(Boolean.TRUE.equals(triggerOnStateChange) && !state.equals(lastState))
        {
            String animName = animationNameFor(state);
            if(animName != null)
            {
                triggerGeckoAnimation(morphEntity, controllerName == null ? "main_controller" : controllerName, animName);
            }
        }

        return state;
    }

    private String selectState(Player player)
    {
        if(Boolean.TRUE.equals(swimWhenInWater == null ? true : swimWhenInWater) && player.isSwimming() && swim != null)
        {
            return "swim";
        }
        if(Boolean.TRUE.equals(flyWhenAirborne == null ? true : flyWhenAirborne) && !player.onGround())
        {
            return fall != null && player.getDeltaMovement().y < -0.08D ? "fall" : "fly";
        }

        Vec3 motion = player.getDeltaMovement();
        double horizontalSpeedSqr = motion.x * motion.x + motion.z * motion.z;
        double threshold = movingSpeedThresholdSqr == null ? 0.003D : movingSpeedThresholdSqr;
        if(horizontalSpeedSqr > threshold)
        {
            if(Boolean.TRUE.equals(sprintUsesRun == null ? true : sprintUsesRun) && player.isSprinting() && run != null)
            {
                return "run";
            }
            return "walk";
        }

        if(player.isCrouching() && crouch != null)
        {
            return "crouch";
        }

        return "idle";
    }

    @Nullable
    private String animationNameFor(String state)
    {
        return switch(state)
        {
            case "walk" -> walk;
            case "run" -> run;
            case "fly" -> fly;
            case "swim" -> swim;
            case "crouch" -> crouch;
            case "fall" -> fall;
            default -> idle;
        };
    }

    private void applyNativeState(LivingEntity entity, String state)
    {
        if(nativeStateSetter == null)
        {
            return;
        }

        Integer value = nativeStateValues != null ? nativeStateValues.get(state) : null;
        if(value == null && nativeStateFields != null)
        {
            value = readStaticIntField(entity.getClass(), nativeStateFields.get(state));
        }
        if(value == null)
        {
            return;
        }

        try
        {
            Method method = findMethod(entity.getClass(), nativeStateSetter, int.class);
            method.invoke(entity, value);
        }
        catch(ReflectiveOperationException | RuntimeException e)
        {
            Constants.LOGGER.debug("Failed to set morph animation state {} on {}", state, entity, e);
        }
    }

    private void applyNativeBooleanSetters(LivingEntity entity)
    {
        if(nativeBooleanSetters == null)
        {
            return;
        }

        for(Map.Entry<String, Boolean> entry : nativeBooleanSetters.entrySet())
        {
            try
            {
                Method method = findMethod(entity.getClass(), entry.getKey(), boolean.class);
                method.invoke(entity, Boolean.TRUE.equals(entry.getValue()));
            }
            catch(ReflectiveOperationException | RuntimeException ignored)
            {
            }
        }
    }

    private void applyStateBooleanSetters(LivingEntity entity, String state)
    {
        if(stateBooleanSetters == null)
        {
            return;
        }

        HashMap<String, Boolean> defaultSetters = stateBooleanSetters.get("default");
        if(defaultSetters != null)
        {
            applyBooleanSetters(entity, defaultSetters);
        }

        HashMap<String, Boolean> stateSetters = stateBooleanSetters.get(state);
        if(stateSetters != null)
        {
            applyBooleanSetters(entity, stateSetters);
        }
    }

    private void applyBooleanSetters(LivingEntity entity, Map<String, Boolean> setters)
    {
        for(Map.Entry<String, Boolean> entry : setters.entrySet())
        {
            try
            {
                Method method = findMethod(entity.getClass(), entry.getKey(), boolean.class);
                method.invoke(entity, Boolean.TRUE.equals(entry.getValue()));
            }
            catch(ReflectiveOperationException | RuntimeException ignored)
            {
            }
        }
    }

    private void triggerGeckoAnimation(LivingEntity entity, String controllerName, String animName)
    {
        try
        {
            Class<?> compatClass = Class.forName("com.craisinlord.morph.client.render.GeckoLibCompat");
            Method method = compatClass.getMethod("triggerAnimation", LivingEntity.class, String.class, String.class);
            method.invoke(null, entity, controllerName, animName);
        }
        catch(ReflectiveOperationException | LinkageError ignored)
        {
        }
    }

    @Nullable
    private Integer readStaticIntField(Class<?> owner, @Nullable String fieldName)
    {
        if(fieldName == null)
        {
            return null;
        }
        try
        {
            Field field = findField(owner, fieldName);
            return field.getInt(null);
        }
        catch(ReflectiveOperationException | RuntimeException ignored)
        {
            return null;
        }
    }

    private Field findField(Class<?> owner, String name) throws NoSuchFieldException
    {
        FieldKey key = new FieldKey(owner, name);
        Field cached = FIELD_CACHE.get(key);
        if(cached != null)
        {
            return cached;
        }

        Class<?> current = owner;
        while(current != null)
        {
            try
            {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                FIELD_CACHE.put(key, field);
                return field;
            }
            catch(NoSuchFieldException ignored)
            {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private Method findMethod(Class<?> owner, String name, Class<?>... parameterTypes) throws NoSuchMethodException
    {
        MethodKey key = new MethodKey(owner, name, parameterTypes);
        Method cached = METHOD_CACHE.get(key);
        if(cached != null)
        {
            return cached;
        }

        Class<?> current = owner;
        while(current != null)
        {
            try
            {
                Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                METHOD_CACHE.put(key, method);
                return method;
            }
            catch(NoSuchMethodException ignored)
            {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException(name);
    }

    private record FieldKey(Class<?> owner, String name)
    {
    }

    private record MethodKey(Class<?> owner, String name, Class<?>[] parameterTypes)
    {
        private MethodKey
        {
            parameterTypes = parameterTypes.clone();
        }

        @Override
        public boolean equals(Object obj)
        {
            if(this == obj) return true;
            if(!(obj instanceof MethodKey other)) return false;
            return owner.equals(other.owner) && name.equals(other.name) && java.util.Arrays.equals(parameterTypes, other.parameterTypes);
        }

        @Override
        public int hashCode()
        {
            return Objects.hash(owner, name, java.util.Arrays.hashCode(parameterTypes));
        }
    }
}
