package com.tejaslamba.vanillacore.feature;

import org.bukkit.World;

public interface RoofFeature extends Feature {

    String getAction();

    boolean isBlockPlacement();

    int getCeiling(World world);
}
