package net.luckystudio.cozyhome.block.custom.water_holding_blocks;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class LiquidRenderState extends BlockEntityRenderState {
    public TextureAtlasSprite sprite;
    public int color;
    public int light;
    public int level;
    public boolean tub;
    public float rotation;
}
