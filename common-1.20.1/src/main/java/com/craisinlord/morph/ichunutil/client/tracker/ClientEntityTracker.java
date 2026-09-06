package com.craisinlord.morph.ichunutil.client.tracker;
import net.minecraft.world.entity.EntityType;
import java.util.HashMap;
public class ClientEntityTracker {
    public static final HashMap<net.minecraft.world.entity.Entity, com.craisinlord.morph.ichunutil.client.tracker.entity.EntityTracker> TRACKERS = new HashMap<>();
    public static class EntityTypes {
        public static EntityType<com.craisinlord.morph.ichunutil.client.tracker.entity.EntityTracker> TRACKER;
    }
    public static void attachClient() {}

    private static int nextEntId = -1000000;
    public static int getNextEntId()
    {
        return nextEntId--;
    }
}
