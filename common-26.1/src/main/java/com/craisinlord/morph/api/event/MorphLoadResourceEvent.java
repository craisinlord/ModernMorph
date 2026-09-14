package com.craisinlord.morph.api.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class MorphLoadResourceEvent
{
    public enum Type
    {
        BIOMASS,
        InteractionHand,
        MOB,
        NBT
    }

    public static final List<Consumer<MorphLoadResourceEvent>> LISTENERS = new CopyOnWriteArrayList<>();

    private final Type type;

    public MorphLoadResourceEvent(Type type)
    {
        this.type = type;
    }

    public Type getType()
    {
        return type;
    }

    public static void post(Type type)
    {
        MorphLoadResourceEvent event = new MorphLoadResourceEvent(type);
        for (Consumer<MorphLoadResourceEvent> listener : LISTENERS)
        {
            listener.accept(event);
        }
    }
}
