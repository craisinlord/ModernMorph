package com.craisinlord.morph.client.core;

import com.craisinlord.morph.Morph;
import com.craisinlord.morph.ichunutil.client.key.KeyBind;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public final class KeyBinds
{
    public static KeyBind keySelectorUp;
    public static KeyBind keySelectorDown;
    public static KeyBind keySelectorLeft;
    public static KeyBind keySelectorRight;
    public static KeyBind keyFavourite;
    public static KeyBind keyAbility;
    public static KeyBind keyBiomass;

    public static void init()
    {
        keySelectorUp = new KeyBind(new KeyMapping("morph.key.selectorUp", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_BRACKET, "key.categories.morph"), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), null).setHoldable();
        keySelectorDown = new KeyBind(new KeyMapping("morph.key.selectorDown", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, "key.categories.morph"), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), null).setHoldable();
        keySelectorLeft = new KeyBind(new KeyMapping("morph.key.selectorLeft", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_COMMA, "key.categories.morph"), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), null).setHoldable();
        keySelectorRight = new KeyBind(new KeyMapping("morph.key.selectorRight", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_PERIOD, "key.categories.morph"), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), null).setHoldable();
        keyFavourite = new KeyBind(new KeyMapping("morph.key.favourite", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_GRAVE_ACCENT, "key.categories.morph"), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), keyBind -> Morph.clientEventHandler.handleInput(keyBind, true));
        //Too many questions asking why it's "disabled"
        keyAbility = new KeyBind(new KeyMapping("morph.key.ability", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.morph"), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), keyBind -> Morph.clientEventHandler.handleInput(keyBind, true));
    }
}
