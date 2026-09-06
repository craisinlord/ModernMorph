package com.craisinlord.morph.api.event;

import com.craisinlord.morph.api.morph.MorphVariant;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

// no neoforge event bus on fabric so its just a homemade listener list
public class MorphEvent
{
    private final Player player;
    private final MorphVariant variant;
    private boolean canceled;

    protected MorphEvent(Player player, MorphVariant variant)
    {
        this.player = player;
        this.variant = variant;
    }

    public Player getEntity()
    {
        return player;
    }

    public MorphVariant getVariant()
    {
        return variant;
    }

    public boolean isCanceled()
    {
        return canceled;
    }

    public void setCanceled(boolean canceled)
    {
        this.canceled = canceled;
    }

    public static class CanAcquire extends MorphEvent
    {
        public static final List<Consumer<CanAcquire>> LISTENERS = new CopyOnWriteArrayList<>();

        public CanAcquire(Player player, MorphVariant variant)
        {
            super(player, variant);
        }

        public static CanAcquire post(Player player, MorphVariant variant)
        {
            CanAcquire event = new CanAcquire(player, variant);
            for (Consumer<CanAcquire> listener : LISTENERS)
            {
                listener.accept(event);
            }
            return event;
        }
    }

    public static class Acquire extends MorphEvent
    {
        public static final List<Consumer<Acquire>> LISTENERS = new CopyOnWriteArrayList<>();

        public Acquire(Player player, MorphVariant variant)
        {
            super(player, variant);
        }

        public static Acquire post(Player player, MorphVariant variant)
        {
            Acquire event = new Acquire(player, variant);
            for (Consumer<Acquire> listener : LISTENERS)
            {
                listener.accept(event);
            }
            return event;
        }
    }

    public static class Morph extends MorphEvent
    {
        public static final List<Consumer<Morph>> LISTENERS = new CopyOnWriteArrayList<>();

        public Morph(Player player, MorphVariant variant)
        {
            super(player, variant);
        }

        public static Morph post(Player player, MorphVariant variant)
        {
            Morph event = new Morph(player, variant);
            for (Consumer<Morph> listener : LISTENERS)
            {
                listener.accept(event);
            }
            return event;
        }
    }
}
