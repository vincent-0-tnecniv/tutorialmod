package com.vincent.tutorialmod.entity.custom;

import com.vincent.tutorialmod.entity.ModEntities;
import com.vincent.tutorialmod.item.ModItems;
import com.vincent.tutorialmod.item.custom.WarturtleArmorItem;
import com.vincent.tutorialmod.menu.custom.WarturtleMenu;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.ranges.RangeException;

import java.util.List;

public class Warturtle extends TamableAnimal implements ContainerListener, HasCustomInventoryScreen {
    public final AnimationState idleAnimationState = new AnimationState();
    private int idleAnimationTimeout = 0;

    public final AnimationState sittingTransitionAnimationState = new AnimationState();
    public final AnimationState sittingAnimationState = new AnimationState();
    public final AnimationState standingTransitionAnimationState = new AnimationState();

    public static final EntityDataAccessor<Long> LAST_POSE_TICK =
            SynchedEntityData.defineId(Warturtle.class, EntityDataSerializers.LONG);

    public static final EntityDataAccessor<Boolean> HAS_TIER_1_CHEST =
            SynchedEntityData.defineId(Warturtle.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> HAS_TIER_2_CHEST =
            SynchedEntityData.defineId(Warturtle.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> HAS_TIER_3_CHEST =
            SynchedEntityData.defineId(Warturtle.class, EntityDataSerializers.BOOLEAN);

    public static final EntityDataAccessor<ItemStack> DYE_STACK =
            SynchedEntityData.defineId(Warturtle.class, EntityDataSerializers.ITEM_STACK);

    protected SimpleContainer inventory;

    private static final int ARMOR_SLOT = 0;
    private static final int DYE_SLOT = 1;
    private static final int TIER_1_CHEST_SLOT = 2;
    private static final int TIER_2_CHEST_SLOT = 3;
    private static final int TIER_3_CHEST_SLOT = 4;

    public Warturtle(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.createInventory();
    }

    private static final Item ITEM_FOR_BREEDING = ModItems.ONION.get();

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));

        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        // This is needed or else the mob can move while sitting - just sliding all over the ground

        this.goalSelector.addGoal(2, new BreedGoal(this, 1.15d));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25D, Ingredient.of(ITEM_FOR_BREEDING), false));

        this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.1, 10, 3));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));

        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 4));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 20d)
                .add(Attributes.MOVEMENT_SPEED, 0.25d)
                .add(Attributes.TEMPT_RANGE, 16d)
                .add(Attributes.FOLLOW_RANGE, 24d);
    }

    private void setupAnimationState() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = 0;
            this.idleAnimationState.start(this.tickCount);
        } else this.idleAnimationTimeout--;

        if (this.shouldUpdateSittingAnimations()) {
            this.standingTransitionAnimationState.stop();
            if (this.shouldPlaySittingTransitionAnimation()) {
                this.sittingTransitionAnimationState.startIfStopped(this.tickCount);
                this.sittingAnimationState.stop();
            } else {
                this.sittingTransitionAnimationState.stop();
                this.sittingAnimationState.startIfStopped(this.tickCount);
            }
        } else {
            this.sittingAnimationState.stop();
            this.sittingTransitionAnimationState.stop();
            this.standingTransitionAnimationState.animateWhen(this.isChangingPose() && this.getLastPoseTickDelta() >= 0L, this.tickCount);
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) this.setupAnimationState();
    }

    private boolean shouldPlaySittingTransitionAnimation() {
        return this.isSitting() && this.getLastPoseTickDelta() < 40L && this.getLastPoseTickDelta() >= 0L;
    }

    public boolean shouldUpdateSittingAnimations() {
        return this.getLastPoseTickDelta() < 0L != this.isSitting();
    }

    public long getLastPoseTickDelta() {
        return this.level().getGameTime() - Math.abs(this.entityData.get(LAST_POSE_TICK));
    }

    public boolean isChangingPose() {
        return this.getLastPoseTickDelta() < (long) (this.isSitting() ? 40 : 52);
    }

    public void setLastPoseTick(long lastPoseTick) {
        this.entityData.set(LAST_POSE_TICK, lastPoseTick);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(LAST_POSE_TICK, 0L);

        entityData.define(HAS_TIER_1_CHEST, false);
        entityData.define(HAS_TIER_2_CHEST, false);
        entityData.define(HAS_TIER_3_CHEST, false);

        entityData.define(DYE_STACK, ItemStack.EMPTY);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putLong("LastPoseTick", this.entityData.get(LAST_POSE_TICK));

        ValueOutput.TypedOutputList<ItemStackWithSlot> items = output.list("Items", ItemStackWithSlot.CODEC);
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty()) items.add(new ItemStackWithSlot(i, itemStack));
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        long postTick = input.getLongOr("LastPoseTick", 0);
        if (postTick > 0L) this.setPose(Pose.SITTING);
        this.setLastPoseTick(postTick);

        this.createInventory();
        for (ItemStackWithSlot item : input.listOrEmpty("Items", ItemStackWithSlot.CODEC))
            if (item.isValidInContainer(this.inventory.getContainerSize()))
                this.inventory.setItem(item.slot(), item.stack());

        List<Integer> chestToSlotMap = List.of(0, TIER_1_CHEST_SLOT, TIER_2_CHEST_SLOT, TIER_3_CHEST_SLOT);
        // This is, by the code, a list; but since the key is an integer, it is, by the application, a map
        for (int i = 1; i <= 3; i++) {
            int slotValue = chestToSlotMap.get(i);
            if (inventory.getItem(slotValue).is(Items.CHEST) && !hasChest(i)) {
                setChest(slotValue, true);
            }
        }

        this.entityData.set(DYE_STACK, this.inventory.getItem(DYE_SLOT));
    }

    /* SITTING */

    public void toggleSitting() {
        if (this.isSitting()) startStanding(); else startSitting();
    }

    public void startSitting() {
        if (this.isSitting()) return;
        this.playSound(SoundEvents.CAMEL_SIT);
        this.setPose(Pose.SITTING);
        this.gameEvent(GameEvent.ENTITY_ACTION);
        this.setLastPoseTick(-this.level().getGameTime());

        setInSittingPose(true);
        setOrderedToSit(true);
    }

    public void startStanding() {
        if (!this.isSitting()) return;
        this.playSound(SoundEvents.CAMEL_STAND);
        this.setPose(Pose.STANDING);
        this.gameEvent(GameEvent.ENTITY_ACTION);
        this.setLastPoseTick(this.level().getGameTime());

        setInSittingPose(false);
        setOrderedToSit(false);
    }

    public boolean isSitting() {
        return this.entityData.get(LAST_POSE_TICK) < 0L;
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(ITEM_FOR_BREEDING);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return ModEntities.WARTURTLE.get().create(serverLevel, EntitySpawnReason.BREEDING);
    }

    /* RIGHT CLICK */

    private static final Item ITEM_FOR_TAMING = Items.APPLE;

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        Item item = itemStack.getItem();

        if (item == ITEM_FOR_TAMING && !this.isTame()) {
            if (!this.level().isClientSide()) {
                if (!player.isCreative()) {
                    itemStack.shrink(1);
                }
                super.tame(player);
                this.navigation.recomputePath();
                this.setTarget(null);
                this.level().broadcastEntityEvent(this, (byte) 7);
                toggleSitting();
            }
            return InteractionResult.SUCCESS;
        }

        if (isTame() && hand == InteractionHand.MAIN_HAND && !isFood(itemStack) && !player.isSecondaryUseActive()) {
            toggleSitting();
            return InteractionResult.SUCCESS;
        } else if(isTame()) {
            this.openCustomInventoryScreen(player);
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    /* INVENTORY */

    @Override
    public void slotChanged(AbstractContainerMenu container, int voided, ItemStack itemStack) {
        final List<Integer> slotValues = List.of(0, TIER_1_CHEST_SLOT, TIER_2_CHEST_SLOT, TIER_3_CHEST_SLOT);
        for (int j = 1; j <= 3; j++) {
            int slotValue = slotValues.get(j);
            if (container.getSlot(slotValue).getItem().is(Items.CHEST) && !hasChest(j)) {
                setChest(slotValue, true);
            }
            if (!container.getSlot(slotValue).getItem().is(Items.CHEST) && hasChest(j)) {
                setChest(slotValue, false);
                dropChestInventory(slotValue);
            }
        }
        if (container.getSlot(ARMOR_SLOT).getItem().getItem() instanceof WarturtleArmorItem) {
            setBodyArmorItem(container.getSlot(ARMOR_SLOT).getItem());
        }
        if (container.getSlot(ARMOR_SLOT).getItem().isEmpty() && isWearingBodyArmor()) {
            setBodyArmorItem(ItemStack.EMPTY);
        }
        if (!container.getSlot(DYE_SLOT).getItem().isEmpty()) {
            entityData.set(DYE_STACK, container.getSlot(DYE_SLOT).getItem());
        }
        if (container.getSlot(DYE_SLOT).getItem().isEmpty()) {
            entityData.set(DYE_STACK, ItemStack.EMPTY);
        }
    }

    @Override
    public void dataChanged(AbstractContainerMenu abstractContainerMenu, int i, int i1) {

    }

    @Override
    protected void dropEquipment(ServerLevel level) {
        super.dropEquipment(level);
        Containers.dropContents(level(), this.blockPosition().above(1), inventory);
    }

    private static final List<List<Integer>> slotMap = List.of(List.of(5, 6, 7, 8), List.of(9, 10, 11, 12), List.of(13, 14, 15, 16));

    private void dropChestInventory(int slot) {
        List<Integer> droppingSlotNumbers = List.of();
        if (slot == TIER_1_CHEST_SLOT)      droppingSlotNumbers = slotMap.get(0);
        else if (slot == TIER_2_CHEST_SLOT) droppingSlotNumbers = slotMap.get(1);
        else if (slot == TIER_3_CHEST_SLOT) droppingSlotNumbers = slotMap.get(2);
        else throw new RangeException((short) -1, "Cannot give chest to a slot that doesn't exist!");

        for (final int slotIndex : droppingSlotNumbers) {
            Containers.dropItemStack(level(), getX(), getY(), getZ(), inventory.removeItem(slotIndex, 64));
        }
    }

    public void setChest(int slot, boolean chested) {
        switch (slot) {
            case TIER_1_CHEST_SLOT -> this.entityData.set(HAS_TIER_1_CHEST, chested);
            case TIER_2_CHEST_SLOT -> this.entityData.set(HAS_TIER_2_CHEST, chested);
            case TIER_3_CHEST_SLOT -> this.entityData.set(HAS_TIER_3_CHEST, chested);
            default -> throw new RangeException((short) -1, "Cannot give chest to a slot that doesn't exist!");
        }
    }

    private boolean hasChest(int tierValue) {
        return switch (tierValue) {
            case 1 -> this.entityData.get(HAS_TIER_1_CHEST);
            case 2 -> this.entityData.get(HAS_TIER_2_CHEST);
            case 3 -> this.entityData.get(HAS_TIER_3_CHEST);
            default -> throw new RangeException((short) -1, "Invalid tier value!");
        };
    }

    public boolean hasT1Chest() { return hasChest(1); }
    public boolean hasT2Chest() { return hasChest(2); }
    public boolean hasT3Chest() { return hasChest(3); }

    public final int getInventorySize() { return getInventorySize(4); }

    public static int getInventorySize(int columns) { return columns*3+5; }

    protected void createInventory() {
        SimpleContainer container = this.inventory;
        this.inventory = new SimpleContainer(this.getInventorySize());

        if (container == null) return;
        int i = Math.min(container.getContainerSize(), this.inventory.getContainerSize());
        for (int j = 0; j < i; j++) {
            ItemStack itemStack = container.getItem(j);
            if (!itemStack.isEmpty()) this.inventory.setItem(j, itemStack.copy());
        }
    }

    public boolean hasInventoryChanged(Container inventory) {
        return this.inventory != inventory;
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (!this.level().isClientSide() && isTame()) {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            if (serverPlayer.containerMenu != serverPlayer.inventoryMenu)
                serverPlayer.closeContainer();

            serverPlayer.openMenu(new SimpleMenuProvider((ix, playerInventory, _) -> {
                AbstractContainerMenu menu = new WarturtleMenu(ix, playerInventory, this.inventory, this, 4);
                menu.addSlotListener(Warturtle.this);
                return menu;
            }, this.getDisplayName()), buf -> buf.writeUUID(getUUID()));
        }
    }

    /* ARMOR */
    public boolean hasArmorOn() {
        return isWearingBodyArmor();
    }

    @Override
    public boolean isWearingBodyArmor() {
        return this.inventory.getItem(0).getItem() instanceof WarturtleArmorItem;
    }

    @Override
    protected void actuallyHurt(ServerLevel level, DamageSource source, float dmg) {
        if (!this.canArmorAbsorb(source)) super.actuallyHurt(level, source, dmg);
        else {
            ItemStack itemStack = this.getBodyArmorItem();
            itemStack.hurtAndBreak(Mth.ceil(dmg), this, EquipmentSlot.BODY);

            if (itemStack.getItem() instanceof WarturtleArmorItem armor) {
                int damageReduction = armor.getDefense();
                super.actuallyHurt(level, source, Math.max(dmg - damageReduction, 0));
            }
        }
    }

    private boolean canArmorAbsorb(DamageSource source) {
        return this.hasArmorOn() && !source.is(DamageTypeTags.BYPASSES_WOLF_ARMOR);
    }

    private void setBodyArmorItem(ItemStack itemStack) {
        this.setItemSlot(EquipmentSlot.BODY, itemStack);
    }

    /* DYEABLE */
    @Nullable
    private static DyeColor getDyeColor(ItemStack itemStack) {
        Block block = Block.byItem(itemStack.getItem());
        return block instanceof WoolCarpetBlock ? ((WoolCarpetBlock) block).getColor() : null;
    }

    @Nullable
    public DyeColor getSwag() {
        return getDyeColor(this.entityData.get(DYE_STACK));
    }
}
