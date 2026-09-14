package com.craisinlord.morph.client.render;

import com.craisinlord.morph.Constants;
import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.Method;

public final class GeckoLibCompat
{
    private static final Class<?> GEO_ANIMATABLE_CLASS;
    private static final Class<?> GEO_ENTITY_CLASS;
    private static final Method TRIGGER_ANIM_METHOD;

    static
    {
        Class<?> animatableClass;
        Class<?> entityClass;
        Method triggerAnim;
        try
        {
            animatableClass = Class.forName("software.bernie.geckolib.animatable.GeoAnimatable");
            entityClass = Class.forName("software.bernie.geckolib.animatable.GeoEntity");
            triggerAnim = entityClass.getMethod("triggerAnim", String.class, String.class);
        }
        catch(ClassNotFoundException | NoSuchMethodException | LinkageError e)
        {
            animatableClass = null;
            entityClass = null;
            triggerAnim = null;
        }
        GEO_ANIMATABLE_CLASS = animatableClass;
        GEO_ENTITY_CLASS = entityClass;
        TRIGGER_ANIM_METHOD = triggerAnim;
    }

    public static boolean isPresent()
    {
        return GEO_ANIMATABLE_CLASS != null;
    }

    public static boolean isGeckoLibEntity(LivingEntity entity)
    {
        return GEO_ANIMATABLE_CLASS != null && entity != null && GEO_ANIMATABLE_CLASS.isInstance(entity);
    }

    public static void triggerAnimation(LivingEntity entity, String controllerName, String animName)
    {
        if(TRIGGER_ANIM_METHOD == null || entity == null || !GEO_ENTITY_CLASS.isInstance(entity))
        {
            return;
        }
        try
        {
            TRIGGER_ANIM_METHOD.invoke(entity, controllerName, animName);
        }
        catch(ReflectiveOperationException e)
        {
            Constants.LOGGER.warn("Failed to trigger GeckoLib animation {}.{} on {}", controllerName, animName, entity, e);
        }
    }

    private GeckoLibCompat()
    {
    }
}
