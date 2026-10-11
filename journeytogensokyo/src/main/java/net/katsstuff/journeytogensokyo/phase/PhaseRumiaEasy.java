/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.phase;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.shape.Shapes;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.phase.Phase;
import io.github.teamgensouspark.kekkai.phase.PhaseManager;
import io.github.teamgensouspark.kekkai.phase.PhaseType;
import net.katsstuff.journeytogensokyo.helper.JTGSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.List;

import static io.github.teamgensouspark.kekkai.lib.LibColor.COLOR_SATURATED_BLUE;
import static io.github.teamgensouspark.kekkai.lib.LibColor.COLOR_SATURATED_GREEN;
import static io.github.teamgensouspark.kekkai.lib.LibColor.COLOR_SATURATED_MAGENTA;
import static io.github.teamgensouspark.kekkai.lib.LibColor.COLOR_SATURATED_ORANGE;
import static io.github.teamgensouspark.kekkai.lib.LibColor.COLOR_SATURATED_RED;
import static io.github.teamgensouspark.kekkai.lib.LibColor.COLOR_SATURATED_YELLOW;

/**
 * The non-spellcard phases of Rumia. The first is an eleven second loop of sphere bursts; the second and third were
 * never written in 1.12.2, so Rumia only moves around in them.
 */
public final class PhaseRumiaEasy {

    private PhaseRumiaEasy() {
    }

    public static class Warmup1Type extends PhaseType {
        @Override
        public Phase instantiate(PhaseManager manager) {
            return new Warmup1(this, manager);
        }
    }

    public static class Warmup2Type extends PhaseType {
        @Override
        public Phase instantiate(PhaseManager manager) {
            return new Empty(this, manager);
        }
    }

    public static class Warmup3Type extends PhaseType {
        @Override
        public Phase instantiate(PhaseManager manager) {
            return new Empty(this, manager);
        }
    }

    private static class Empty extends Phase {
        private final PhaseType type;

        Empty(PhaseType type, PhaseManager manager) {
            super(manager);
            this.type = type;
        }

        @Override
        public PhaseType phaseType() {
            return type;
        }
    }

    /**
     * <pre>
     *   0      power up, lagging sphere of blue circles
     *   60     five spheres of big pellets, one of each color, slowly speeding up
     *   100    power up, lagging spheres of green circles
     *   110    and yellow ones
     *   160    blue crystals and pellets, slow with a little acceleration
     *   163    red, faster and accelerating more
     *   167    green, slowest
     *   170    yellow, the pellets much slower than the crystals
     *   172    orange, fastest of all
     *   210    lagging spheres of blue circles
     *   220    and red ones, then from the start
     * </pre>
     */
    private static class Warmup1 extends Phase {
        private final PhaseType type;

        Warmup1(PhaseType type, PhaseManager manager) {
            super(manager);
            this.type = type;
            interval = 220;
        }

        @Override
        public PhaseType phaseType() {
            return type;
        }

        @Override
        public void init() {
            super.init();
            interval = 220;
        }

        @Override
        public void serverUpdate() {
            super.serverUpdate();
            interval = 220;
            if (!canAttack()) {
                return;
            }
            Mob mob = entity();
            switch (counter) {
                case 0 -> {
                    JTGSounds.playPowerUp(mob);
                    lagSphere(COLOR_SATURATED_BLUE);
                }
                case 60 -> rainbowSpheres();
                case 100 -> {
                    JTGSounds.playPowerUp(mob);
                    lagSphere(COLOR_SATURATED_GREEN);
                }
                case 110 -> lagSphere(COLOR_SATURATED_YELLOW);
                case 160 -> spray(COLOR_SATURATED_BLUE, MovementData.noGravity(0.05D, 0.05D, 0.4D, 0.05D),
                        MovementData.noGravity(0.05D, 0.06D, 0.45D, 0.05D));
                case 163 -> spray(COLOR_SATURATED_RED, MovementData.noGravity(0.05D, 0.075D, 0.6D, 0.07D),
                        MovementData.noGravity(0.05D, 0.07D, 0.65D, 0.07D));
                case 167 -> spray(COLOR_SATURATED_GREEN, MovementData.noGravity(0.05D, 0.05D, 0.3D, 0.02D),
                        MovementData.noGravity(0.05D, 0.05D, 0.3D, 0.02D));
                case 170 -> spray(COLOR_SATURATED_YELLOW, MovementData.noGravity(0.05D, 0.05D, 0.45D, 0.05D),
                        MovementData.noGravity(0.05D, 0.05D, 0.3D, 0.05D));
                case 172 -> spray(COLOR_SATURATED_ORANGE, MovementData.noGravity(0.05D, 0.075D, 0.8D, 0.05D),
                        MovementData.noGravity(0.05D, 0.08D, 0.85D, 0.08D));
                case 210 -> lagSphere(COLOR_SATURATED_BLUE);
                case 220 -> lagSphere(COLOR_SATURATED_RED);
                default -> {
                }
            }
        }

        private void spawn(List<Danmaku> danmaku) {
            DanmakuManager.get(entity().level()).spawn(danmaku);
        }

        /** A few spheres of circles at rising speeds, so they trail behind each other. */
        private void lagSphere(int color) {
            Mob mob = entity();
            int multiplier = level.getMultiplier();
            int rings = 4 * multiplier;
            int amount = 2 + multiplier;
            Quat orientation = Quat.orientationOf(mob);
            List<Danmaku> all = new ArrayList<>();
            for (int i = 1; i <= amount; i++) {
                DanmakuTemplate template = DanmakuTemplate.builder()
                        .setUser(mob)
                        .setShot(LibShotData.SHOT_CIRCLE.setEdgeColor(color))
                        .setMovementData(0.4D / amount * i)
                        .build();
                all.addAll(Shapes.sphere(template, rings, rings / 2, 0F, 0.25D)
                        .draw(Vector3.of(mob), orientation, 0).spawnedDanmaku());
            }
            spawn(all);
        }

        private static ShotData rainbowPellet(int i) {
            int color = switch (i % 6) {
                case 0 -> COLOR_SATURATED_BLUE;
                case 1 -> COLOR_SATURATED_MAGENTA;
                case 2 -> COLOR_SATURATED_GREEN;
                case 4 -> COLOR_SATURATED_YELLOW;
                default -> COLOR_SATURATED_RED;
            };
            return LibShotData.pellet(color).scaleSize(2F);
        }

        private void rainbowSpheres() {
            Mob mob = entity();
            LivingEntity target = mob.getTarget();
            Vector3 forward = target != null ? Vector3.directionToEntity(mob, target) : Vector3.of(mob.getLookAngle());
            Quat orientation = Quat.orientationOfVec(forward);
            int amount = 5 * level.getMultiplier();
            List<Danmaku> all = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                DanmakuTemplate template = DanmakuTemplate.builder()
                        .setUser(mob)
                        .setShot(rainbowPellet(i))
                        .setMovementData(0.05D, 0.5D, 0.01D + 0.001D * i)
                        .build();
                all.addAll(Shapes.sphere(template, amount, amount / 2, 0F, 0.05D)
                        .draw(Vector3.of(mob), orientation.multiply(Quat.fromAxisAngle(Vector3.UP, i * 5F)), 0)
                        .spawnedDanmaku());
            }
            spawn(all);
        }

        /** A sphere of crystals with a sphere of pellets turned a random amount against it. */
        private void spray(int color, MovementData crystalMovement, MovementData pelletMovement) {
            Mob mob = entity();
            Quat orientation = Quat.orientationOf(mob);
            int amount = level.getMultiplier() * 8;
            float angle = (float) mob.getRandom().nextGaussian() * 90F;
            DanmakuTemplate crystals = DanmakuTemplate.builder()
                    .setUser(mob)
                    .setShot(LibShotData.SHOT_CRYSTAL1.setEdgeColor(color))
                    .setMovementData(crystalMovement)
                    .build();
            DanmakuTemplate pellets = DanmakuTemplate.builder()
                    .setUser(mob)
                    .setShot(LibShotData.pellet(color).scaleSize(2F))
                    .setMovementData(pelletMovement)
                    .build();
            List<Danmaku> all = new ArrayList<>(Shapes.sphere(crystals, amount, amount / 2, 0F, 0.25D)
                    .draw(Vector3.of(mob), orientation, 0).spawnedDanmaku());
            all.addAll(Shapes.sphere(pellets, amount, amount / 2, angle, 0.25D)
                    .draw(Vector3.of(mob), orientation, 0).spawnedDanmaku());
            spawn(all);
        }
    }
}
