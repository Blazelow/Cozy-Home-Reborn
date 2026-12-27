package net.luckystudio.cozyhome.entity.custom;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.Pose;
import net.minecraft.core.Direction;
import net.luckystudio.cozyhome.client.SkyTiltSender;
import net.luckystudio.cozyhome.client.SunGlare;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlock;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlock;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlockEntity;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
public class SeatEntity extends Entity {
    private boolean wasAimedAtMoon = false;
    private Component moonMessage;
    private int moonMessageTick;
    private boolean wasAimedAtSun = false;
    private int sunTicks;
    private float skyTilt;
    private static final int SUN_LIMIT_TICKS = 60;
    private static final int SUN_DAMAGE_INTERVAL = 20;
    private int ticksWithoutSeat;


    public SeatEntity(EntityType<? extends Entity> entityType, Level world) {
        super(entityType, world);
    }

    public void setSkyTilt(float degrees) {
        if (Float.isFinite(degrees)) this.skyTilt = Math.max(-90.0F, Math.min(90.0F, degrees));
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        return InteractionResult.PASS;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {

    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {

    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    // Can player ride entity
    @Override
    protected boolean canRide(Entity entity) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        Level world = this.level();
        if (!world.isClientSide()) {
            if (world.getBlockState(blockPosition()).getBlock() instanceof SeatBlock) {
                ticksWithoutSeat = 0;
            } else if (++ticksWithoutSeat > 5) {
                this.discard();
                return;
            }
        }
        Entity entity = this.getFirstPassenger();
        // Delete the entity if no player is riding it
        if (entity instanceof LivingEntity livingEntity) {
            if (world.getBlockState(blockPosition()).getBlock() instanceof BathTubBlock && world.getBlockState(blockPosition().below()).getBlock() == Blocks.MAGMA_BLOCK) {
                livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0)); // 3 seconds (60 ticks), level 1
            }
            // Aiming the telescope
            if (isOffsettingBlock()) {
                if (this.level().getBlockEntity(this.blockPosition()) instanceof TelescopeBlockEntity telescopeBlockEntity) {
                    BlockState telescopeBlockState = this.level().getBlockState(this.blockPosition());
                    telescopeBlockEntity.setYaw(livingEntity.getYRot() - telescopeBlockState.getValue(TelescopeBlock.FACING).toYRot());
                    telescopeBlockEntity.setPitch(-livingEntity.getXRot());
                    if (world.isClientSide() && this.tickCount % 10 == 1 && livingEntity instanceof Player rider && rider.isLocalPlayer()) {
                        SkyTiltSender.send();
                    }
                    if (world.isClientSide() && livingEntity instanceof Player watcher && watcher.isLocalPlayer()
                            && TelescopeBlock.isFacingSun(world, blockPosition(), livingEntity.getYRot(), -livingEntity.getXRot(), SkyTiltSender.shaderSunTilt())) {
                        SunGlare.look();
                    }
                    boolean aimedAtMoon = !world.isClientSide()
                            && TelescopeBlock.isFacingMoon(world, telescopeBlockState, blockPosition(), livingEntity.getYRot(), -livingEntity.getXRot(), skyTilt);
                    // Show the moon info when the telescope gets aimed at the moon. The same text stays up (it is sent again
                    // every couple of seconds so it does not fade) and only changes to a new fact after a while.
                    if (aimedAtMoon && livingEntity instanceof Player player) {
                        if (!wasAimedAtMoon || moonMessage == null || this.tickCount - moonMessageTick >= 400) {
                            moonMessage = TelescopeBlock.getMoonMessage(world, blockPosition());
                            moonMessageTick = this.tickCount;
                            player.sendOverlayMessage(moonMessage);
                        } else if (this.tickCount % 40 == 0) {
                            player.sendOverlayMessage(moonMessage);
                        }
                    }
                    wasAimedAtMoon = aimedAtMoon;
                    boolean aimedAtSun = !world.isClientSide() && TelescopeBlock.isFacingSun(world, blockPosition(), livingEntity.getYRot(), -livingEntity.getXRot(), skyTilt);
                    if (aimedAtSun && livingEntity instanceof Player sunPlayer) {
                        if (!wasAimedAtSun || this.tickCount % 40 == 0) {
                            sunPlayer.sendOverlayMessage(Component.translatable("message.cozyhome.telescope.sun_blinding"));
                        }
                        if (!sunPlayer.isCreative() && !sunPlayer.isSpectator() && ++sunTicks >= SUN_LIMIT_TICKS) {
                            if (sunPlayer.getHealth() > 2.0F) {
                                sunPlayer.hurtServer((ServerLevel) world, world.damageSources().magic(), 2.0F);
                            }
                            sunPlayer.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
                            if (sunPlayer.getHealth() > 2.0F) {
                                sunTicks = SUN_LIMIT_TICKS - SUN_DAMAGE_INTERVAL;
                            } else {
                                sunPlayer.stopRiding();
                                sunTicks = 0;
                            }
                        }
                    } else {
                        sunTicks = 0;
                    }
                    wasAimedAtSun = aimedAtSun;
                }
            }
        }
    }

    // Runs when
    @Override
    protected void addPassenger(Entity passenger) {
        BlockPos pos = this.blockPosition();
        BlockState state = this.level().getBlockState(pos);
        if (state.getBlock() instanceof SeatBlock) {
            passenger.setYRot(this.getYRot());
            super.addPassenger(passenger);
        }
    }
/**
     This method makes sure the dismount location is valid.
     This is the same as the pig class, maybe try and access it instead?
     Also, this method handles the despawning of the entity when the player dismounts
 */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 spot = isOffsettingBlock() ? findSpotBesideSeat(passenger) : null;
        this.remove(RemovalReason.DISCARDED);
        return spot != null ? spot : super.getDismountLocationForPassenger(passenger);
    }

    private Vec3 findSpotBesideSeat(LivingEntity passenger) {
        Direction back = passenger.getDirection().getOpposite();
        for (Direction side : new Direction[]{back, back.getClockWise(), back.getCounterClockWise(), back.getOpposite()}) {
            BlockPos pos = this.blockPosition().relative(side);
            double floor = this.level().getBlockFloorHeight(pos);
            if (!DismountHelper.isBlockFloorValid(floor)) continue;
            Vec3 spot = Vec3.upFromBottomCenterOf(pos, floor);
            if (DismountHelper.canDismountTo(this.level(), passenger, passenger.getLocalBoundsForPose(Pose.STANDING).move(spot))) return spot;
        }
        return null;
    }

    @Override
    public void remove(RemovalReason reason) {
        Level world = this.level();
        BlockPos pos = this.blockPosition();
        if (world.getBlockState(pos).getBlock() instanceof SeatBlock seatBlock && seatBlock.marksOccupied()) {
            BlockState state = world.getBlockState(pos);
            world.setBlock(pos, state.setValue(BlockStateProperties.TRIGGERED, false), Block.UPDATE_ALL);
        }
        super.remove(reason);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        Vec3 attachmentPoint = super.getPassengerAttachmentPoint(passenger, dimensions, scaleFactor);
        if (passenger instanceof Player) {
            float yaw = passenger.getYRot();
            if (Float.isNaN(yaw)) yaw = 0.0F;

            float riderYaw = yaw + 180.0F;
            double radians = Math.toRadians(riderYaw);

            double offsetX = isOffsettingBlock() ? -Math.sin(radians) : 0.0;
            double offsetZ = isOffsettingBlock() ? Math.cos(radians) : 0.0;

            double yOffset = getHeightOffset();

            // Apply the offset
            return attachmentPoint.add(offsetX, yOffset - 1, offsetZ);
        }
        return super.getPassengerAttachmentPoint(passenger, dimensions, scaleFactor);
    }

    private float getHeightOffset() {
        BlockPos pos = this.blockPosition();
        BlockState state = level().getBlockState(pos);
        if (state.getBlock() instanceof SeatBlock seatBlock) {
            return seatBlock.getSeatHeight(state);
        }
        return 0f;
    }

    // This allows the seat entity to get moved by a piston
    @Override
    protected Vec3 limitPistonMovement(Vec3 movement) {
        return super.limitPistonMovement(movement);
    }

    private boolean isOffsettingBlock() {
        BlockPos pos = this.blockPosition();
        BlockState state = this.level().getBlockState(pos);
        return state.getBlock() == ModBlocks.TELESCOPE;
    }
}
