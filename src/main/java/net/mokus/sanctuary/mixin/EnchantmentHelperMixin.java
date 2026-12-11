package net.mokus.sanctuary.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.mokus.sanctuary.util.SanctuaryMarkCheck;
import org.spongepowered.asm.mixin.Mixin;

/**
 * @OGauthor Chemthunder
 * Why is your mod in yarn????
 */
@Mixin(value = EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @WrapMethod(method = "getItemEnchantmentLevel")
    private static int sanctuary$denyEnchantments(Holder<Enchantment> holder, ItemStack itemStack, Operation<Integer> original) {
        Entity entity = itemStack.getEntityRepresentation();
        if (SanctuaryMarkCheck.sanctuaryEnchant(entity)) {
            return 0;
        }
        return original.call(holder, itemStack);
    }

    @WrapMethod(method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V")
    private static void sanctuary$denySlotIteration(ItemStack itemStack, EquipmentSlot equipmentSlot, LivingEntity livingEntity, EnchantmentHelper.EnchantmentInSlotVisitor visitor, Operation<Void> original) {
        if (SanctuaryMarkCheck.sanctuaryEnchant(livingEntity)) {
            return;
        }
        original.call(itemStack, equipmentSlot, livingEntity, visitor);
    }
}