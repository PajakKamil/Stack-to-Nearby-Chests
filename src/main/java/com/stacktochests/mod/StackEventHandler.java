package com.stacktochests.mod;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.ILockableContainer; // Dodany import dla ILockableContainer

public class StackEventHandler {

    public static class InventoryRef {
        public final IInventory inventory;
        public final BlockPos pos;
        public InventoryRef(IInventory inventory, BlockPos pos) {
            this.inventory = inventory;
            this.pos = pos;
        }
    }

    public static class StackResult {
        public final int itemsStacked;
        public final Map<String, Integer> stackedItems;
        public final List<BlockPos> affectedPositions;
        public StackResult(int itemsStacked, Map<String, Integer> stackedItems, List<BlockPos> affectedPositions) {
            this.itemsStacked = itemsStacked;
            this.stackedItems = stackedItems;
            this.affectedPositions = affectedPositions;
        }
    }

    private static final int SEARCH_RADIUS = 8; // Search radius for nearby chests

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        // Check if our key is pressed
        if (StackToNearbyChests.stackKey.isPressed()) {
            EntityPlayer player = Minecraft.getMinecraft().player;
            if (player != null) {
                // Send a packet to the server to perform stacking server-side
                NetworkHandler.INSTANCE.sendToServer(new MessageStackKey());
            }
        }
    }

    public StackResult performStacking(EntityPlayer player) {
        World world = player.world;
        BlockPos playerPos = player.getPosition();

        // Find all nearby inventories (chests, trapped chests, hoppers, modded, etc.)
        List<InventoryRef> nearbyInventories = findNearbyInventories(world, playerPos);

        if (nearbyInventories.isEmpty()) {
            player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "No containers found nearby!"));
            return new StackResult(0, new HashMap<>(), new ArrayList<>());
        }

        int itemsStacked = 0;
        Map<String, Integer> stackedItems = new HashMap<>();
        String originalItemName = "";
        List<BlockPos> affectedPositions = new ArrayList<>();

        // Go through player inventory, skipping hotbar (slots 0-8), main inventory (9-35)
        for (int i = 9; i < player.inventory.mainInventory.size(); i++) {
            ItemStack playerStack = player.inventory.mainInventory.get(i);

            if (playerStack.isEmpty()) {
                continue;
            }

            // Zapisz nazwę przedmiotu *przed* potencjalną modyfikacją
            if (playerStack.hasTagCompound()) {
                 originalItemName = playerStack.getDisplayName();
            } else {
                 originalItemName = (new ItemStack(playerStack.getItem(), 1, playerStack.getMetadata())).getDisplayName();
            }

            // Try to stack this item in nearby inventories
            for (InventoryRef ref : nearbyInventories) {
                IInventory inventory = ref.inventory;
                if (playerStack.isEmpty()) {
                    break;
                }

                // Check if inventory already contains this item
                if (chestContainsItem(inventory, playerStack)) {
                    int stackedCount = stackItemToChest(inventory, playerStack, player, i);
                    if (stackedCount > 0) {
                        itemsStacked += stackedCount;
                        stackedItems.put(originalItemName, stackedItems.getOrDefault(originalItemName, 0) + stackedCount);
                        if (!affectedPositions.contains(ref.pos)) {
                            affectedPositions.add(ref.pos);
                        }
                        // If stack is emptied, update it in player's inventory
                        if(playerStack.getCount() <= 0) {
                             player.inventory.mainInventory.set(i, ItemStack.EMPTY);
                             break; // Przerwij pętlę skrzyń, bo przedmiot się skończył
                        }
                    }
                }
            }
        }

        // Send feedback to player
        if (itemsStacked > 0) {
            player.sendMessage(new TextComponentString(TextFormatting.GREEN + "Stacked " + itemsStacked + " items to nearby containers!"));
            for (Map.Entry<String, Integer> entry : stackedItems.entrySet()) {
                player.sendMessage(new TextComponentString(TextFormatting.GRAY + "  - " + entry.getValue() + "x " + entry.getKey()));
            }
        } else {
            player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "No items to stack! Containers must already contain the item."));
        }
        return new StackResult(itemsStacked, stackedItems, affectedPositions);
    }

    /**
     * Finds all nearby inventories, correctly handling double chests i inne IInventory.
     */
    private List<InventoryRef> findNearbyInventories(World world, BlockPos centerPos) {
        List<InventoryRef> inventories = new ArrayList<>();
        Set<BlockPos> processedPositions = new HashSet<>();

        for (int x = -SEARCH_RADIUS; x <= SEARCH_RADIUS; x++) {
            for (int y = -SEARCH_RADIUS; y <= SEARCH_RADIUS; y++) {
                for (int z = -SEARCH_RADIUS; z <= SEARCH_RADIUS; z++) {
                    BlockPos checkPos = centerPos.add(x, y, z);

                    if (processedPositions.contains(checkPos)) {
                        continue;
                    }

                    TileEntity tileEntity = world.getTileEntity(checkPos);
                    IInventory inventory = null;

                    if (tileEntity instanceof TileEntityChest) {
                        Block block = world.getBlockState(checkPos).getBlock();
                        if (block instanceof BlockChest) {
                            // Wersja 1.12.2: Użyj getLockableContainer, który bezpiecznie obsługuje podwójne skrzynie
                            ILockableContainer container = ((BlockChest) block).getLockableContainer(world, checkPos);

                            if (container != null && container instanceof IInventory) {
                                inventory = (IInventory) container;
                            }
                        }
                    } else if (tileEntity instanceof IInventory) {
                        // This handles trapped chests, hoppers, dispensers, modded containers, etc.
                        inventory = (IInventory) tileEntity;
                    }

                    if (inventory != null) {
                        inventories.add(new InventoryRef(inventory, checkPos));
                        // Dla bezpieczeństwa i ogólności, zawsze dodajemy pozycję do przetworzonych
                        // Zapobiega to wielokrotnemu przetwarzaniu tego samego kontenera (np.
                        // jednej połówki podwójnej skrzyni, jeśli została już zidentyfikowana)
                        processedPositions.add(checkPos);
                    }
                }
            }
        }
        return inventories;
    }

    private boolean chestContainsItem(IInventory inventory, ItemStack itemStack) {
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack chestStack = inventory.getStackInSlot(i);
            if (!chestStack.isEmpty() && itemsMatch(chestStack, itemStack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Optimized version: Tries to stack in one pass.
     * It merges with existing stacks and finds the first empty slot simultaneously.
     */
    private int stackItemToChest(IInventory inventory, ItemStack playerStack, EntityPlayer player, int playerSlot) {
        if (playerStack.isEmpty()) {
            return 0;
        }

        int totalStacked = 0;
        int firstEmptySlot = -1;

        // --- Pass 1: Try to merge with existing stacks and find first empty slot ---
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            if (playerStack.isEmpty()) {
                break;
            }

            ItemStack chestStack = inventory.getStackInSlot(i);

            if (!chestStack.isEmpty() && itemsMatch(chestStack, playerStack)) {
                // Try to merge with this stack
                int maxStackSize = chestStack.getMaxStackSize();
                int currentSize = chestStack.getCount();
                int spaceAvailable = maxStackSize - currentSize;

                if (spaceAvailable > 0) {
                    int toTransfer = Math.min(spaceAvailable, playerStack.getCount());
                    chestStack.grow(toTransfer);
                    playerStack.shrink(toTransfer);
                    totalStacked += toTransfer;
                    inventory.markDirty();
                }
            } else if (chestStack.isEmpty() && firstEmptySlot == -1) {
                // Found the first empty slot
                firstEmptySlot = i;
            }
        }

        // --- Pass 2: If items still remain, place them in the first empty slot found ---
        if (!playerStack.isEmpty() && firstEmptySlot != -1) {
            // We can only move up to the item's max stack size into an empty slot
            int toTransfer = Math.min(playerStack.getCount(), playerStack.getMaxStackSize());
            ItemStack newStack = playerStack.copy();
            newStack.setCount(toTransfer);

            inventory.setInventorySlotContents(firstEmptySlot, newStack);
            inventory.markDirty();
            playerStack.shrink(toTransfer);
            totalStacked += toTransfer;
        }

        // Update player inventory if the stack is now empty
        if (playerStack.isEmpty() || playerStack.getCount() <= 0) {
            player.inventory.mainInventory.set(playerSlot, ItemStack.EMPTY);
        }

        return totalStacked;
    }

    private boolean itemsMatch(ItemStack stack1, ItemStack stack2) {
        if (stack1.isEmpty() || stack2.isEmpty()) {
            return false;
        }

        // Check if items are the same type and have same metadata/damage (1.12.2 compatibility)
        return stack1.getItem() == stack2.getItem() &&
                stack1.getMetadata() == stack2.getMetadata() &&
                ItemStack.areItemStackTagsEqual(stack1, stack2);
    }
}