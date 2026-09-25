// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.math;

/**
 * Fuzzy floating point comparisons. Named to avoid clashing with Minecraft's {@code Mth}.
 */
public final class MathUtil {
    public static final double EPSILON = 1E-5;

    private MathUtil() {
    }

    public static boolean fuzzyEqual(float a, float b) {
        return Math.abs(a - b) <= EPSILON;
    }

    public static boolean fuzzyEqual(double a, double b) {
        return Math.abs(a - b) <= EPSILON;
    }

    /** Like {@link Float#compare}, but values closer than {@link #EPSILON} are equal. */
    public static int fuzzyCompare(float a, float b) {
        return Math.abs(a - b) <= EPSILON ? 0 : Float.compare(a, b);
    }

    public static int fuzzyCompare(double a, double b) {
        return Math.abs(a - b) <= EPSILON ? 0 : Double.compare(a, b);
    }
}
