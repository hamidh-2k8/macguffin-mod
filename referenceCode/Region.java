package com.emcraft.factions;

import java.util.List;
import java.util.Optional;

import net.minecraft.util.math.Vec3d;

public class Region {

    private int xMin, xMax, zMin, zMax;

    private String displayName;

    public Region(int xMin, int xMax, int zMin, int zMax, String displayName) {

        this.xMin = xMin;
        this.xMax = xMax;

        this.zMin = zMin;
        this.zMax = zMax;

        this.displayName = displayName;

    }

    public String getDisplayName() { return displayName; }

    public static Optional<Region> getPlayerRegion(List<Region> regions, Vec3d playerBlockPos) {

        for (Region region : regions) {

            if (playerBlockPos.x >= region.xMin && playerBlockPos.x <= region.xMax
                && playerBlockPos.z >= region.zMin && playerBlockPos.z <= region.zMax) {
                    return Optional.of(region);
                }

        }

        return Optional.empty();

    }

    public String toString() {
        return String.format("Region \"%s\" with bounds: (%d, -inf, %d), (%d, inf, %d)", displayName, xMin, zMin, xMax, zMax);
    }

}
