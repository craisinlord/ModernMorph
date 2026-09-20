package com.craisinlord.morph.client.renderer.state;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

public class SimpleEntityReferenceState<T extends Entity> extends EntityRenderState
{
    public T entity;
}
