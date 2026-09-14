package com.craisinlord.morph.client.core;

import com.craisinlord.morph.Constants;
import com.craisinlord.morph.Morph;
import com.craisinlord.morph.ichunutil.client.key.KeyBind;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class KeyBinds
{
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "morph"));

    public static KeyBind keySelectorUp;
    public static KeyBind keySelectorDown;
    public static KeyBind keySelectorLeft;
    public static KeyBind keySelectorRight;
    public static KeyBind keyFavourite;
    public static KeyBind keyAbility;
    public static KeyBind keyAbility2;
    public static KeyBind keyAbility3;
    public static KeyBind keyAbility4;
    public static KeyBind keyAbility5;
    public static KeyBind keyBiomass;

    public static void init()
    {
        keySelectorUp = new KeyBind(new KeyMapping("morph.key.selectorUp", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_BRACKET, CATEGORY), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), null).setHoldable();
        keySelectorDown = new KeyBind(new KeyMapping("morph.key.selectorDown", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, CATEGORY), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), null).setHoldable();
        keySelectorLeft = new KeyBind(new KeyMapping("morph.key.selectorLeft", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_COMMA, CATEGORY), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), null).setHoldable();
        keySelectorRight = new KeyBind(new KeyMapping("morph.key.selectorRight", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_PERIOD, CATEGORY), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), null).setHoldable();
        keyFavourite = new KeyBind(new KeyMapping("morph.key.favourite", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_GRAVE_ACCENT, CATEGORY), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), keyBind -> Morph.clientEventHandler.handleInput(keyBind, true));
        //Too many questions asking why it's "disabled"
        keyAbility = new KeyBind(new KeyMapping("morph.key.ability", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), keyBind -> Morph.clientEventHandler.handleInput(keyBind, true));
        keyAbility2 = new KeyBind(new KeyMapping("morph.key.ability2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), keyBind -> Morph.clientEventHandler.handleInput(keyBind, true));
        keyAbility3 = new KeyBind(new KeyMapping("morph.key.ability3", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, CATEGORY), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), keyBind -> Morph.clientEventHandler.handleInput(keyBind, true));
        keyAbility4 = new KeyBind(new KeyMapping("morph.key.ability4", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, CATEGORY), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), keyBind -> Morph.clientEventHandler.handleInput(keyBind, true));
        keyAbility5 = new KeyBind(new KeyMapping("morph.key.ability5", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, CATEGORY), keyBind -> Morph.clientEventHandler.handleInput(keyBind, false), keyBind -> Morph.clientEventHandler.handleInput(keyBind, true));
    }
}
