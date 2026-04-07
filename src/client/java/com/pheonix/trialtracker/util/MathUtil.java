package com.pheonix.trialtracker.util;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class MathUtil {
	private MathUtil() {
	}

	public static Box centeredBox(BlockPos pos, double inflate) {
		return new Box(pos).expand(inflate);
	}

	public static double squaredDistance(Vec3d first, Vec3d second) {
		return first.squaredDistanceTo(second);
	}

	public static int floorToInt(double value) {
		return (int) Math.floor(value);
	}
}
