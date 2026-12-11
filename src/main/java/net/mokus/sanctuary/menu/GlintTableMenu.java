package net.mokus.sanctuary.menu;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.mokus.sanctuary.block.SanctuaryBlocks;
import net.mokus.sanctuary.glint.GlintData;
import net.mokus.sanctuary.glint.GlintPalette;
import net.mokus.sanctuary.util.SanctuaryDataComponents;

import java.util.ArrayList;
import java.util.List;

public class GlintTableMenu extends AbstractContainerMenu {
    public static final int TYPES = 5;
    private static final int RESULT = 4;
    private static final int INV_START = 5;
    private static final int INV_END = 41;

    private final ContainerLevelAccess access;
    private final DataSlot selected = DataSlot.standalone();
    private final Container input = new SimpleContainer(4) {
        @Override
        public void setChanged() {
            super.setChanged();
            GlintTableMenu.this.slotsChanged(this);
        }
    };
    private final Container output = new SimpleContainer(1);
    private final List<Slot> dyeSlots = new ArrayList<>();

    private Slot itemSlot;
    private Slot resultSlot;

    public GlintTableMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public GlintTableMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(SanctuaryMenus.GLINT_TABLE, containerId);
        this.access = access;

        itemSlot = addSlot(new Slot(input, 0, 24, 25));
        addDyeSlot(1, 5, 53);
        addDyeSlot(2, 24, 53);
        addDyeSlot(3, 43, 53);
        resultSlot = addSlot(new Slot(output, 0, 146, 57) {
            @Override
            public boolean mayPlace(ItemStack itemStack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack itemStack) {
                GlintTableMenu.this.itemSlot.remove(1);
                for (Slot dyeSlot : GlintTableMenu.this.dyeSlots) {
                    dyeSlot.remove(1);
                }
                GlintTableMenu.this.access.execute((level, blockPos) ->
                        level.playSound(null, blockPos, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.0F, 1.0F));
                super.onTake(player, itemStack);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }

        addDataSlot(selected);
    }

    private void addDyeSlot(int index, int x, int y) {
        dyeSlots.add(addSlot(new Slot(input, index, x, y) {
            @Override
            public boolean mayPlace(ItemStack itemStack) {
                return isGlintMaterial(itemStack);
            }
        }));
    }

    public int getSelected() {
        return selected.get();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < 0 || id >= TYPES) return false;
        selected.set(id);
        createResult();
        return true;
    }

    @Override
    public void slotsChanged(Container container) {
        createResult();
        broadcastChanges();
    }

    private void createResult() {
        ItemStack stack = itemSlot.getItem();
        ItemStack result = ItemStack.EMPTY;

        if (!stack.isEmpty()) {
            List<DyeColor> dyes = new ArrayList<>();
            GlintPalette palette = GlintPalette.NONE;
            for (Slot dyeSlot : dyeSlots) {
                ItemStack dye = dyeSlot.getItem();
                if (dye.getItem() instanceof DyeItem dyeItem) {
                    dyes.add(dyeItem.getDyeColor());
                } else if (palette == GlintPalette.NONE) {
                    palette = GlintPalette.fromItem(dye);
                }
            }

            if (palette != GlintPalette.NONE) {
                result = stack.copyWithCount(1);
                DyeColor first = dyes.isEmpty() ? DyeColor.WHITE : dyes.get(0);
                result.set(SanctuaryDataComponents.GLINT_COLOR, new GlintData(first, selected.get(), palette));
            } else if (!dyes.isEmpty()) {
                result = stack.copyWithCount(1);
                result.set(SanctuaryDataComponents.GLINT_COLOR, new GlintData(dyes.get(0), selected.get(), GlintPalette.NONE, List.copyOf(dyes.subList(1, dyes.size()))));
            } else if (stack.has(SanctuaryDataComponents.GLINT_COLOR)) {
                result = stack.copyWithCount(1);
                result.remove(SanctuaryDataComponents.GLINT_COLOR);
            }
        }

        if (!ItemStack.matches(result, resultSlot.getItem())) {
            resultSlot.set(result);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = slots.get(index);

        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();

            if (index == RESULT) {
                if (!moveItemStackTo(stack, INV_START, INV_END, true)) return ItemStack.EMPTY;
                slot.onQuickCraft(stack, copy);
            } else if (index < RESULT) {
                if (!moveItemStackTo(stack, INV_START, INV_END, false)) return ItemStack.EMPTY;
            } else if (isGlintMaterial(stack)) {
                if (!moveItemStackTo(stack, 1, 4, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stack);
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, SanctuaryBlocks.GLINT_TABLE);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, blockPos) -> clearContainer(player, input));
    }

    private static boolean isGlintMaterial(ItemStack itemStack) {
        return itemStack.getItem() instanceof DyeItem || GlintPalette.fromItem(itemStack) != GlintPalette.NONE;
    }
}