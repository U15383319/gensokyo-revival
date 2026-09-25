// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.lib;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The colors of the Atom One Dark theme, a softer palette than {@link LibColor}'s saturated colors.
 */
public final class AtomColors {
    public static final int ATOM_COLOR_BLACK = 0x282C34;
    public static final int ATOM_COLOR_BLUE = 0x61AFEF;
    public static final int ATOM_COLOR_CYAN = 0x56B6C2;
    public static final int ATOM_COLOR_GREEN = 0x98C379;
    public static final int ATOM_COLOR_PURPLE = 0xC678DD;
    public static final int ATOM_COLOR_RED = 0xE06C75;
    public static final int ATOM_COLOR_WHITE = 0xDCDFE4;
    public static final int ATOM_COLOR_YELLOW = 0xE5C07B;

    public static final List<Integer> ATOM_COLORS = List.of(
            ATOM_COLOR_BLACK, ATOM_COLOR_BLUE, ATOM_COLOR_CYAN, ATOM_COLOR_GREEN,
            ATOM_COLOR_PURPLE, ATOM_COLOR_RED, ATOM_COLOR_WHITE, ATOM_COLOR_YELLOW);

    static {
        ATOM_COLORS.forEach(LibColor::registerColor);
    }

    private AtomColors() {
    }

    public static int randomColor() {
        return ATOM_COLORS.get(ThreadLocalRandom.current().nextInt(ATOM_COLORS.size()));
    }
}
