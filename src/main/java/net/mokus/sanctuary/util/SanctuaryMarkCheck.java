package net.mokus.sanctuary.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.mokus.sanctuary.cardinalComponents.PrisonComponent;
import net.mokus.sanctuary.cardinalComponents.SanctuaryCComponents;
import net.mokus.sanctuary.item.data.OwnerData;
import net.mokus.sanctuary.item.SanctuaryItems;

import java.util.UUID;

public class SanctuaryMarkCheck {
    private static final UUID MOKUS = UUID.fromString("c1115be4-d7e8-4979-b1bd-1a6820c736da");

    public static boolean sanctuaryEnchant(Entity entity) {
        if (entity == null) {
            return false;
        }
        PrisonComponent prison = SanctuaryCComponents.PRISON.get(entity.level());
        return !hasMark(entity) && prison.getMode() > 2 && prison.isEntityInRegion(entity);
    }

    public static boolean hasMark(Entity entity) {
        if (!(entity instanceof Player player)) return false;
        if (player.getUUID().equals(MOKUS)) return true;
        return checkOwnedEmblem(player, player.getUUID());
    }

    public static boolean checkOwnedEmblem(Player player, UUID requiredUuid) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(SanctuaryItems.EMBLEM)) {
                OwnerData data = stack.get(SanctuaryDataComponents.EMBLEM_OWNER);
                if (data != null && data.uuid().equals(requiredUuid)) {
                    return true;
                }
            }
        }
        return false;
    }
}
