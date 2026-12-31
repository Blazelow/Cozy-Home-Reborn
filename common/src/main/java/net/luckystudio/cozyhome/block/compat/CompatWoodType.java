package net.luckystudio.cozyhome.block.compat;

import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockBlock;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockBlock;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlock;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlock;

public record CompatWoodType(String id) implements ChairBlock.ChairType, SofaBlock.SofaType,
        WallClockBlock.ClockType, GrandfatherClockBlock.GrandfatherClockType {

    static CompatWoodType register(String id) {
        CompatWoodType type = new CompatWoodType(id);
        ChairBlock.ChairType.TYPES.put(id, type);
        SofaBlock.SofaType.TYPES.put(id, type);
        WallClockBlock.ClockType.TYPES.put(id, type);
        GrandfatherClockBlock.GrandfatherClockType.TYPES.put(id, type);
        return type;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
