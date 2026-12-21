package com.emcraft.macguffin.DBRecords;

import net.minecraft.world.phys.Vec3;

public record Stash(int timestamp, Vec3 pos, String stashType) {}