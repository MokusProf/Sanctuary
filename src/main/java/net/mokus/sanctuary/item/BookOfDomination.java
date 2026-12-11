package net.mokus.sanctuary.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.mokus.sanctuary.cardinalComponents.SanctuaryCComponents;
import net.mokus.sanctuary.entity.DefenseEntity;
import net.mokus.sanctuary.entity.SanctuaryEntities;
import net.mokus.sanctuary.networking.ScreenShakePacket;
import net.mokus.sanctuary.util.SanctuaryDataComponents;
import net.mokus.sanctuary.util.SanctuaryMarkCheck;
import net.mokus.sanctuary.util.SanctuarySounds;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public class BookOfDomination extends Item {
    private static final String[] NAMES = {"Passive", "Guard", "Aggressive"};

    public BookOfDomination(Properties properties) {
        super(properties);
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack itemStack, ItemStack itemStack2, Slot slot, ClickAction clickAction, Player player, SlotAccess slotAccess) {
        if (clickAction != ClickAction.SECONDARY || !itemStack2.isEmpty()) {
            return super.overrideOtherStackedOnMe(itemStack, itemStack2, slot, clickAction, player, slotAccess);
        }
        itemStack.set(SanctuaryDataComponents.BOD, (itemStack.getOrDefault(SanctuaryDataComponents.BOD, 0) + 1) % 3);
        player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 1f);
        return true;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        if (!level.isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) level;
            int modeOnStack = player.getItemInHand(interactionHand).getOrDefault(SanctuaryDataComponents.BOD, 0);
            SanctuaryCComponents.PRISON.get(level).setMode(modeOnStack);
            switch (modeOnStack) {
                case 0 -> serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SanctuarySounds.SANCTUARY_CHANGE, SoundSource.PLAYERS, 1.0f, 1.5f);
                case 1 -> serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SanctuarySounds.SANCTUARY_CHANGE, SoundSource.PLAYERS, 1.0f, 1.0f);
                case 2 -> serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SanctuarySounds.SANCTUARY_CHANGE, SoundSource.PLAYERS, 1.0f, 0.9f);
            }

        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        super.appendHoverText(itemStack, tooltipContext, tooltipDisplay, consumer, tooltipFlag);
        consumer.accept(Component.literal(NAMES[itemStack.getOrDefault(SanctuaryDataComponents.BOD, 0)]).withStyle(ChatFormatting.GRAY));
    }

    public static void fuckoff(Level level, Vec3 pos) {
        double radius = 30.0;

        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                new AABB(pos.add(-radius, -radius, -radius), pos.add(radius, radius, radius)),
                LivingEntity::isAlive
        );
        for (LivingEntity target : targets) {
            double distance = pos.distanceTo(target.getEyePosition());
            if (distance <= radius) {
                Vec3 knockbackDir = target.getEyePosition().subtract(pos).normalize();
                Vec3 knockback = knockbackDir.multiply(1.2, 1.2, 1.2);
                target.addDeltaMovement(knockback);
                target.hurtMarked = true;
            }
        }
    }
}