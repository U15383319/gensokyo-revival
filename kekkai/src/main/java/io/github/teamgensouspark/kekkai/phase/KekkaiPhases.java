// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.phase;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The phase types that come with kekkai.
 */
public final class KekkaiPhases {
    /** Used when a saved phase type no longer exists. Shoots small circles, and warns in the log. */
    public static final RegistryObject<PhaseType> FALLBACK =
            KekkaiRegistries.PHASE_TYPES_INTERNAL.register("fallback", () -> new PhaseType() {
                @Override
                public Phase instantiate(PhaseManager manager) {
                    PhaseType self = this;
                    return new Phase(manager) {
                        @Override
                        public PhaseType phaseType() {
                            return self;
                        }

                        @Override
                        public void serverUpdate() {
                            super.serverUpdate();
                            if (isCounterStart()) {
                                Kekkai.LOGGER.warn("Fallback phase used for {}. Something is broken", entity());
                                DanmakuCreationHelper.createCircleShot(DanmakuTemplate.builder()
                                        .setUser(entity())
                                        .setShot(LibShotData.SHOT_MEDIUM)
                                        .setMovementData(0.3)
                                        .build(), 1 + entity().getRandom().nextInt(8), 0F, 0.2D);
                            }
                        }
                    };
                }
            });

    public static final RegistryObject<ShapePhase.Type> SHAPE_CIRCLE = KekkaiRegistries.PHASE_TYPES_INTERNAL
            .register("shape_circle", () -> new ShapePhase.Type(ShapePhase.Kind.CIRCLE, 0F));
    public static final RegistryObject<ShapePhase.Type> SHAPE_WIDE = KekkaiRegistries.PHASE_TYPES_INTERNAL
            .register("shape_wide", () -> new ShapePhase.Type(ShapePhase.Kind.WIDE, 90F));
    public static final RegistryObject<ShapePhase.Type> SHAPE_RING = KekkaiRegistries.PHASE_TYPES_INTERNAL
            .register("shape_ring", () -> new ShapePhase.Type(ShapePhase.Kind.RING, 15F));
    public static final RegistryObject<SpellcardPhase.Type> SPELLCARD = KekkaiRegistries.PHASE_TYPES_INTERNAL
            .register("spellcard", SpellcardPhase.Type::new);

    private KekkaiPhases() {
    }

    public static void init() {
    }
}
