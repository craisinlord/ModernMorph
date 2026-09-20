package com.craisinlord.morph.ichunutil.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import javax.annotation.Nonnull;

public class NativeImageTexture extends DynamicTexture
{
    @Nonnull
    public final NativeImage image;
    private final Identifier resourceLocation;

    public NativeImageTexture(@Nonnull NativeImage image)
    {
        super(() -> "ichunutil_native_image_" + Math.abs(image.hashCode()), image);
        this.image = image;
        this.resourceLocation = Identifier.fromNamespaceAndPath("ichunutil", "native_image_" + Math.abs(image.hashCode()));
    }

    public Identifier getIdentifier()
    {
        return resourceLocation;
    }
}
