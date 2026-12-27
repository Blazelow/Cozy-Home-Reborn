package net.luckystudio.cozyhome.block.util;

import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

public final class Connections {
    public static final int NORTH = 1;
    public static final int EAST = 2;
    public static final int SOUTH = 4;
    public static final int WEST = 8;
    public static final int NORTH_EAST = 16;
    public static final int SOUTH_EAST = 32;
    public static final int SOUTH_WEST = 64;
    public static final int NORTH_WEST = 128;

    public static final int COUNT = 47;

    private static final int[] MASKS = new int[COUNT];
    private static final int[] INDICES = new int[256];

    static {
        int index = 0;
        for (int mask = 0; mask < 256; mask++) {
            if (trim(mask) == mask) {
                MASKS[index] = mask;
                INDICES[mask] = index++;
            }
        }
    }

    private Connections() {
    }

    public static boolean hasAll(int mask, int sides) {
        return (mask & sides) == sides;
    }

    public static int mask(int index) {
        return MASKS[index];
    }

    public static int index(int mask) {
        return INDICES[trim(mask)];
    }

    public static int rotate(int index, Rotation rotation) {
        int turns = switch (rotation) {
            case CLOCKWISE_90 -> 1;
            case CLOCKWISE_180 -> 2;
            case COUNTERCLOCKWISE_90 -> 3;
            default -> 0;
        };
        int mask = MASKS[index];
        return index(turn(mask & 15, turns) | turn(mask >> 4, turns) << 4);
    }

    public static int mirror(int index, Mirror mirror) {
        int mask = MASKS[index];
        return index(switch (mirror) {
            case LEFT_RIGHT -> swap(swap(swap(mask, 0, 2), 4, 5), 6, 7);
            case FRONT_BACK -> swap(swap(swap(mask, 1, 3), 4, 7), 5, 6);
            default -> mask;
        });
    }

    private static int trim(int mask) {
        if (!hasAll(mask, NORTH | EAST)) mask &= ~NORTH_EAST;
        if (!hasAll(mask, SOUTH | EAST)) mask &= ~SOUTH_EAST;
        if (!hasAll(mask, SOUTH | WEST)) mask &= ~SOUTH_WEST;
        if (!hasAll(mask, NORTH | WEST)) mask &= ~NORTH_WEST;
        return mask;
    }

    private static int turn(int sides, int turns) {
        return (sides << turns | sides >> (4 - turns)) & 15;
    }

    private static int swap(int mask, int first, int second) {
        return ((mask >> first ^ mask >> second) & 1) == 0 ? mask : mask ^ (1 << first | 1 << second);
    }
}
