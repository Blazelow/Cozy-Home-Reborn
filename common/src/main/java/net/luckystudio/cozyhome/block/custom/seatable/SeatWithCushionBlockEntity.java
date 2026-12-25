package net.luckystudio.cozyhome.block.custom.seatable;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.util.FastColor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
import net.luckystudio.cozyhome.item.custom.DyeableCushionItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.HolderLookup;

import net.luckystudio.cozyhome.item.custom.CushionItem;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
public class SeatWithCushionBlockEntity extends BlockEntity implements RandomizableContainer, Container {
    protected ResourceKey<LootTable> lootTableId;
    protected long lootTableSeed;
    private ItemStack stack;
    public float currentOffset;

    public SeatWithCushionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.stack = ItemStack.EMPTY;
        this.currentOffset = 0;
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.saveAdditional(nbt, registryLookup);
        if (!this.trySaveLootTable(nbt) && !this.stack.isEmpty()) {
            nbt.put("item", this.stack.save(registryLookup));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.loadAdditional(nbt, registryLookup);
        if (!this.tryLoadLootTable(nbt)) {
            if (nbt.contains("item", Tag.TAG_COMPOUND)) {
                this.stack = ItemStack.parse(registryLookup, nbt.getCompound("item")).orElse(ItemStack.EMPTY);
            } else {
                this.stack = ItemStack.EMPTY;
            }
        }
    }

    // This Syncs the Client and Server
    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // This Syncs the Client and Server
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
        return saveWithoutMetadata(registryLookup);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag nbt) {
        super.removeComponentsFromTag(nbt);
        nbt.remove("item");
    }

    @Override
    public @Nullable ResourceKey<LootTable> getLootTable() {
        return this.lootTableId;
    }

    @Override
    public void setLootTable(@Nullable ResourceKey<LootTable> lootTable) {
        this.lootTableId = lootTable;
    }

    @Override
    public long getLootTableSeed() {
        return this.lootTableSeed;
    }

    @Override
    public void setLootTableSeed(long lootTableSeed) {
        this.lootTableSeed = lootTableSeed;
    }

    public ItemStack getTheItem() {
        this.unpackLootTable(null);
        return this.stack;
    }

    public void setTheItem(ItemStack stack) {
        this.unpackLootTable(null);
        this.stack = stack;
        updateListeners();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getItem() instanceof CushionItem && stack.isEmpty();
    }

    private void updateListeners() {
        this.setChanged();
        this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
    }


    @Override
    public int getMaxStackSize() {
        return 1;
    }

    // One-slot container implementation (the cushion)
    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return this.getTheItem().isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == 0 ? this.getTheItem() : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot != 0 || amount <= 0) return ItemStack.EMPTY;
        ItemStack taken = this.getTheItem().split(amount);
        if (!taken.isEmpty()) this.updateListeners();
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot != 0) return ItemStack.EMPTY;
        ItemStack previous = this.getTheItem();
        this.stack = ItemStack.EMPTY;
        return previous;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot == 0) this.setTheItem(stack);
    }

    @Override
    public void clearContent() {
        this.stack = ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    public boolean isCushionHit(Player player, BlockHitResult hit, float yaw, double pivotZ, float tilt) {
        Vec3 eye = this.toCushionSpace(player.getEyePosition(), yaw, pivotZ);
        Vec3 target = this.toCushionSpace(hit.getLocation(), yaw, pivotZ);
        if (eye.z >= 4 - pivotZ) return false;
        boolean behindCushion = hit.getLocation().y - this.getBlockPos().getY() > 0.5625 && Math.abs(target.x) < 5;
        Vec3 end = behindCushion ? target.add(target.subtract(eye).normalize().scale(5)) : target;
        return new AABB(-5, -10, -1, 5, 0, 1).clip(eye.xRot(tilt), end.xRot(tilt)).isPresent();
    }

    private Vec3 toCushionSpace(Vec3 point, float yaw, double pivotZ) {
        Vec3 offset = point.subtract(Vec3.atLowerCornerOf(this.getBlockPos())).scale(16).subtract(8, 24, 8);
        double cos = Math.cos(Math.toRadians(yaw));
        double sin = Math.sin(Math.toRadians(yaw));
        double x = offset.x * cos + offset.z * sin;
        double z = offset.x * sin - offset.z * cos;
        return new Vec3(x, -offset.y - 16, z - pivotZ);
    }

    public boolean hasDyeableCushion() {
        return this.getTheItem().getItem() instanceof DyeableCushionItem;
    }

    public boolean dyeCushion(int dyeColor) {
        ItemStack cushion = this.getTheItem();
        int current = DyedItemColor.getOrDefault(cushion, -393218);
        int mixed = FastColor.ARGB32.average(current, dyeColor);
        if (current == mixed) return false;
        cushion.set(DataComponents.DYED_COLOR, new DyedItemColor(mixed, false));
        this.setChanged();
        return true;
    }
}
