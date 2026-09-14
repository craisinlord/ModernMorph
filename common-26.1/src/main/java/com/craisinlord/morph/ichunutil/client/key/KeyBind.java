package com.craisinlord.morph.ichunutil.client.key;

import net.minecraft.client.KeyMapping;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.function.Consumer;

public class KeyBind
{
    public static final java.util.List<KeyMapping> KEY_MAPPINGS = new java.util.ArrayList<>();
    public static final java.util.List<KeyBind> ALL = new java.util.ArrayList<>();

    @Nonnull
    public final KeyMapping keyBinding;
    @Nullable
    public final Consumer<KeyBind> pressConsumer;
    @Nullable
    public final Consumer<KeyBind> releaseConsumer;
    @Nullable
    public Consumer<KeyBind> tickConsumer;

    public boolean pressed = false;
    public int pressTime = 0;

    public boolean holdable = false;
    public int holdTime = 0;

    public KeyBind(KeyMapping keyBinding, @Nullable Consumer<KeyBind> pressConsumer, @Nullable Consumer<KeyBind> releaseConsumer)
    {
        this.keyBinding = keyBinding;
        this.pressConsumer = pressConsumer;
        this.releaseConsumer = releaseConsumer;

        KEY_MAPPINGS.add(this.keyBinding);
        ALL.add(this);
    }

    public KeyBind setTickConsumer(Consumer<KeyBind> tickConsumer)
    {
        this.tickConsumer = tickConsumer;
        return this;
    }

    public KeyBind setHoldable()
    {
        this.holdable = true;
        return this;
    }

    public void tick()
    {
        if(pressed)
        {
            pressTime++;
            if(!keyBinding.isDown())
            {
                pressed = false;
                holdTime = 0;
                if(releaseConsumer != null)
                {
                    releaseConsumer.accept(this);
                }
            }
            else
            {
                if(tickConsumer != null)
                {
                    tickConsumer.accept(this);
                }
                if(holdTime > 0)
                {
                    holdTime--;
                    if(holdTime == 0)
                    {
                        holdTime = 5;
                        if(pressConsumer != null)
                        {
                            pressConsumer.accept(this);
                        }
                    }
                }
            }
        }
        else
        {
            pressTime = 0;
            if(keyBinding.isDown())
            {
                pressed = true;
                if(pressConsumer != null)
                {
                    pressConsumer.accept(this);
                }
                if(holdable)
                {
                    holdTime = 20;
                }
            }
        }
    }
}
