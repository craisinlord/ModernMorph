package com.craisinlord.morph.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import javax.annotation.Nullable;
import java.lang.reflect.Field;

public final class ClientScreenCompat
{
    private ClientScreenCompat()
    {
    }

    public static void setScreen(Minecraft minecraft, @Nullable Screen screen)
    {
        minecraft.setScreenAndShow(screen);
    }

    @Nullable
    public static Screen getCurrentScreen(Minecraft minecraft)
    {
        try
        {
            for(Field field : Minecraft.class.getDeclaredFields())
            {
                if(Screen.class.isAssignableFrom(field.getType()))
                {
                    field.setAccessible(true);
                    return (Screen)field.get(minecraft);
                }
            }
        }
        catch(IllegalAccessException ignored)
        {
        }
        return null;
    }
}
