/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.api.items;

/**
 * The modes of the Hakurei gohei.
 */
public enum GoheiMode {
	PASSIVE("passive", (byte) 0),
	AURA_MANIPULATION("aura_manipulation", (byte) 1),
	YING_YANG_ORB("hakurei_yin_yang_orbs", (byte) 2),
	BARRIER_EXPLODE("exploding_barrier", (byte) 3),
	BARRIER_MOTION("motion_barrier", (byte) 4),
	OFFENSIVE("offensive", (byte) 5);

	private final String name;
	private final byte type;

	GoheiMode(String name, byte type) {
		this.name = name;
		this.type = type;
	}

	public static GoheiMode fromType(byte type) {
		return switch(type) {
			case 0 -> PASSIVE;
			case 1 -> AURA_MANIPULATION;
			case 2 -> YING_YANG_ORB;
			case 3 -> BARRIER_EXPLODE;
			case 4 -> BARRIER_MOTION;
			default -> OFFENSIVE;
		};
	}

	public byte getType() {
		return type;
	}

	@Override
	public String toString() {
		return name;
	}
}
