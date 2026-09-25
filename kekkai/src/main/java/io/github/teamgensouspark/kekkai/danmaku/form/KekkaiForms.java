// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.form;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * The forms that come with kekkai. Names are the same as in DanmakuCore, except the default sphere, which used to be
 * called {@code normal}.
 */
public final class KekkaiForms {
    private static final DeferredRegister<Form> FORMS = KekkaiRegistries.FORMS_INTERNAL;

    public static final RegistryObject<Form> SPHERE = FORMS.register("sphere", Form::new);
    public static final RegistryObject<Form> CIRCLE = FORMS.register("circle", Form::new);
    public static final RegistryObject<Form> SCALE = FORMS.register("scale", Form::new);
    public static final RegistryObject<Form> STAR = FORMS.register("star", Form::new);
    public static final RegistryObject<Form> CRYSTAL_1 = FORMS.register("crystal1", Form::new);
    public static final RegistryObject<Form> CRYSTAL_2 = FORMS.register("crystal2", Form::new);
    public static final RegistryObject<Form> SPHERE_POINTED = FORMS.register("sphere_pointed", Form::new);
    public static final RegistryObject<Form> FIRE = FORMS.register("fire", Form::new);
    public static final RegistryObject<Form> HEART = FORMS.register("heart", Form::new);
    public static final RegistryObject<Form> NOTE1 = FORMS.register("note1", Form::new);
    public static final RegistryObject<Form> BUBBLE = FORMS.register("bubble", Form::new);

    /** An invisible form whose size can't be changed. Used for danmaku that only exist to run logic. */
    public static final RegistryObject<Form> CONTROL = FORMS.register("control", () -> new Form() {
        @Override
        public ShotData onShotDataChange(ShotData oldShot, ShotData newShot) {
            return newShot.setSize(oldShot.sizeX(), oldShot.sizeY(), oldShot.sizeZ());
        }

        @Override
        public void playShotSound(LivingEntity user, ShotData shot) {
        }

        @Override
        public void playShotSound(Level level, Vector3 pos, ShotData shot) {
        }
    });

    public static final RegistryObject<Form> LASER = FORMS.register("laser", () -> new Form() {
        @Override
        public void playShotSound(LivingEntity user, ShotData shot) {
        }

        @Override
        public void playShotSound(Level level, Vector3 pos, ShotData shot) {
        }
    });

    public static final RegistryObject<Form> KUNAI = FORMS.register("kunai",
            () -> new TexturedForm(Kekkai.id("textures/danmaku/kunai.png"), 1F, 2F));
    public static final RegistryObject<Form> TALISMAN = FORMS.register("talisman",
            () -> new TexturedForm(Kekkai.id("textures/danmaku/talisman.png"), 1F, 20F / 16F));
    public static final RegistryObject<Form> HEART_CARD = FORMS.register("heart_card",
            () -> new TexturedForm(Kekkai.id("textures/danmaku/heart_card.png"), 1F, 1F));
    public static final RegistryObject<Form> RHOMB_CARD = FORMS.register("rhomb_card",
            () -> new TexturedForm(Kekkai.id("textures/danmaku/rhomb_card.png"), 1F, 1F));

    private KekkaiForms() {
    }

    /** Forces the class to load so the entries above are added to the deferred register. */
    public static void init() {
    }
}
