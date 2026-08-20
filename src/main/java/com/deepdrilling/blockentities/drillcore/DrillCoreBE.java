package com.deepdrilling.blockentities.drillcore;

import com.deepdrilling.DrillHeadStats;
import com.deepdrilling.Truple;
import com.deepdrilling.blockentities.drillhead.DrillHeadBE;
import com.deepdrilling.blockentities.module.Modifier;
import com.deepdrilling.blockentities.module.ModifierTypes;
import com.deepdrilling.blockentities.module.Module;
import com.deepdrilling.blockentities.module.ModuleBE;
import com.deepdrilling.blocks.DrillCore;
import com.deepdrilling.nodes.OreNode;
import com.deepdrilling.nodes.OreNodes;
import com.simibubi.create.content.kinetics.base.BlockBreakingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** lots of this is taken from {@link BlockBreakingKineticBlockEntity} */
public class DrillCoreBE extends KineticBlockEntity {
    private final int breakerId = -BlockBreakingKineticBlockEntity.NEXT_BREAKER_ID.incrementAndGet();
    private int ticksUntilProgress; // increments destroyProgress at 0, is -1 if not progressing at all
    private int destroyProgress;
    private BlockPos breakingPos;

    /**
     * When true, the module/modifier caches are stale and rebuilt on the next tick.
     * Modules and drill heads only set this flag instead of triggering a rescan directly,
     * so removal/unload paths never read neighboring block entities (issue #26 upstream:
     * scans during chunk unload corrupted the unload+save pipeline and rolled chunks back).
     */
    private boolean modulesDirty = true;

    private final List<Module> modules = new ArrayList<>();
    // { modifierType: [(distance from core, associated BE, modifier)] }
    private final HashMap<Modifier.Type, List<Truple<Integer, BlockEntity, Modifier>>> modifiers = new HashMap<>();

    public DrillCoreBE(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    public boolean isStalled() {
        return ticksUntilProgress < 0;
    }

    public void progressNextTick() {
        ticksUntilProgress = 1;
    }

    public void markModulesDirty() {
        modulesDirty = true;
    }

    public BlockPos getDrillHeadPosition() {
        return getBlockPos().relative(getBlockState().getValue(DrillCore.FACING));
    }

    public BlockPos getBreakingPosition() {
        return getBlockPos().relative(getBlockState().getValue(DrillCore.FACING), 2);
    }

    public void ifDrillHeadDo(Consumer<DrillHeadBE> lambda) {
        DrillHeadBE drillHead = getDrillHead();
        if (drillHead != null) {
            lambda.accept(drillHead);
        }
    }

    // this is awful :3
    public <T> T applyModifiers(T baseValue, Modifier.Type<T> type) {
        T value = baseValue;
        for (Truple<Integer, BlockEntity, Modifier> modifier : modifiers.getOrDefault(type, List.of())) {
            value = (T) modifier.getC().modifier.apply(this, getDrillHead(), modifier.getB(), baseValue, value);
        }
        return value;
    }

    // ticks per mining operation (will be affected by rounding)
    public double calculateSpeed() {
        if (getSpeed() == 0)
            return -1;
        // 10 seconds at 256 rpm, 20s at 64, 40s at 16
        double baseSpeed = (20 * 10) / Math.sqrt(Math.abs(getSpeed() / 256f));
        return Math.max(0, applyModifiers(baseSpeed, ModifierTypes.SPEED));
    }

    public double calculateDamage() {
        return Math.max(applyModifiers(1d, ModifierTypes.DAMAGE), 0);
    }

    public DrillHeadStats.WeightMultipliers getWeightMultipliers() {
        return applyModifiers(DrillHeadStats.WeightMultipliers.ONE, ModifierTypes.RESOURCE_WEIGHT);
    }

    public int ticksPerProgress() {
        double destroySpeed = calculateSpeed();
        if (destroySpeed < 0)
            return -1;
        return (int) Mth.clamp(0.05 * destroySpeed, 1, 160);
    }

    private DrillHeadBE drillHead = null;

    @Nullable
    public DrillHeadBE getDrillHead() {
        if (drillHead != null && drillHead.isRemoved())
            drillHead = null;
        if (drillHead == null && level != null) {
            BlockPos headPos = getDrillHeadPosition();
            if (level.isLoaded(headPos) && level.getBlockEntity(headPos) instanceof DrillHeadBE levelDrillHead)
                drillHead = levelDrillHead;
        }
        return drillHead;
    }

    public void removeDrillHead() {
        drillHead = null;
        markModulesDirty();
    }

    public boolean canDrill(BlockState state) {
        return !state.liquid() &&
                !state.isAir() &&
                getDrillHead() != null &&
                OreNodes.get(state.getBlock()).hasTables() &&
                applyModifiers(true, ModifierTypes.CAN_FUNCTION);
    }

    public List<ItemStack> getDrops(ServerLevel level) {
        OreNode node = OreNodes.get(level.getBlockState(breakingPos).getBlock());
        OreNode.LOOT_TYPE type = getWeightMultipliers().pick(level.random);

        LootTable lootTable = node.getTable(level, type);
        if (lootTable == null)
            return new ArrayList<>();
        // todo: proper lootcontextparam
        LootParams lootParams = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(getBreakingPosition()))
                .create(LootContextParamSets.ARCHAEOLOGY);
        List<ItemStack> drops = new ArrayList<>();
        double dropCount = applyModifiers(1D, ModifierTypes.FORTUNE);
        while (dropCount-- > level.random.nextFloat()) {
            drops.addAll(lootTable.getRandomItems(lootParams));
        }
        return drops;
    }

    public void mineBlock(ServerLevel level) {
        List<ItemStack> drops = applyModifiers(getDrops(level), ModifierTypes.OUTPUT_LIST);

        for (ItemStack drop : drops) {
            ItemEntity item = new ItemEntity(level,
                    getBlockPos().getX() + 0.5, getBlockPos().getY() + 0.5, getBlockPos().getZ() + 0.5,
                    drop
            );
            level.addFreshEntity(item);
        }
    }

    public static int searchDist = 5;

    /**
     * Rebuilds the module/modifier caches. Only ever called from {@link #tick()} during
     * normal ticking - never from removal, unload or save paths.
     */
    private void rebuildModules() {
        modulesDirty = false;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        pos.set(getBlockPos());
        Direction dir = getBlockState().getValue(DrillCore.FACING).getOpposite();

        modules.clear();
        modifiers.clear();

        Set<ResourceLocation> uniqueNames = new HashSet<>();

        for (int distance = 0; distance < searchDist; distance++) {
            pos.move(dir);
            if (!level.isLoaded(pos))
                break;
            BlockEntity candidate = level.getBlockEntity(pos);

            if (candidate instanceof ModuleBE module && !module.isRemoved() &&
                    module.getModuleAxis() == getBlockState().getValue(DrillCore.FACING).getAxis()) {
                if (Collections.disjoint(uniqueNames, module.getMutuallyExclusiveNames())) {
                    uniqueNames.addAll(module.getMutuallyExclusiveNames());

                    modules.add(module);
                    for (Modifier modifier : module.getModifiers()) {
                        modifiers.computeIfAbsent(modifier.type, k -> new ArrayList<>())
                                .add(new Truple<>(distance, module, modifier));
                    }
                }
            } else {
                break;
            }
        }
        DrillHeadBE head = getDrillHead();
        if (head != null) {
            for (Modifier modifier : head.getModifiers()) {
                modifiers.computeIfAbsent(modifier.type, k -> new ArrayList<>())
                        .add(new Truple<>(-1, head, modifier));
            }
        }

        for (List<Truple<Integer, BlockEntity, Modifier>> modifierInstances : modifiers.values()) {
            modifierInstances.sort(Modifier.modifierComparator);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean val = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!modules.isEmpty() && isPlayerSneaking) {
            CreateLang.text("Attached Modules:")
                    .style(ChatFormatting.GRAY)
                    .forGoggles(tooltip);
            for (Module module : modules) {
                CreateLang.builder().space()
                        .add(module.getName())
                        .style(ChatFormatting.GRAY)
                        .forGoggles(tooltip);
            }
            val = true;
        }

        return val;
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        if (isStalled())
            progressNextTick();
        ticksUntilProgress = Math.min(ticksUntilProgress, ticksPerProgress());
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (isStalled())
            progressNextTick();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        // runs on both destruction and chunk unload; during unload we must neither touch
        // the level nor send packets - the progress overlay dies with the chunk anyway
        if (level != null && !level.isClientSide && !isChunkUnloaded()
                && destroyProgress != 0 && breakingPos != null)
            level.destroyBlockProgress(breakerId, breakingPos, -1);
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null)
            return;

        if (modulesDirty)
            rebuildModules();

        if (!(level instanceof ServerLevel serverLevel) || getSpeed() == 0 || ticksUntilProgress < 0)
            return;

        breakingPos = getBreakingPosition();
        BlockState breakingState = level.getBlockState(breakingPos);

        if (!canDrill(breakingState)) {
            if (destroyProgress > 0) {
                destroyProgress = 0;
                setChanged();
                level.destroyBlockProgress(breakerId, breakingPos, -1);
            }
            return;
        }

        if (ticksUntilProgress-- == 0) {
            ticksUntilProgress = ticksPerProgress();
            destroyProgress++;
            setChanged();
            modules.forEach(m -> m.progressBreaking(this));
            if (destroyProgress >= 10) {
                destroyProgress = 0;
                modules.forEach(m -> m.blockBroken(this));
                mineBlock(serverLevel);
                ifDrillHeadDo(drillHead -> drillHead.applyDamage(calculateDamage()));
                level.destroyBlockProgress(breakerId, breakingPos, -1);
            } else {
                level.destroyBlockProgress(breakerId, breakingPos, destroyProgress);
            }
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Progress", destroyProgress);
        compound.putInt("NextTick", ticksUntilProgress);
        if (breakingPos != null)
            compound.putIntArray("Breaking", new int[] { breakingPos.getX(), breakingPos.getY(), breakingPos.getZ() });
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        destroyProgress = compound.getInt("Progress");
        ticksUntilProgress = compound.getInt("NextTick");
        int[] breaking = compound.getIntArray("Breaking");
        if (breaking.length == 3)
            breakingPos = new BlockPos(breaking[0], breaking[1], breaking[2]);
        super.read(compound, registries, clientPacket);
    }
}
