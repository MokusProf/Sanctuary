package net.mokus.sanctuary;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.mokus.sanctuary.block.SanctuaryBlockEntities;
import net.mokus.sanctuary.block.SanctuaryBlocks;
import net.mokus.sanctuary.block.beacons.PirateBeaconBlock;
import net.mokus.sanctuary.cardinalComponents.PrisonComponent;
import net.mokus.sanctuary.cardinalComponents.SanctuaryCComponents;
import net.mokus.sanctuary.entity.DefenseEntity;
import net.mokus.sanctuary.entity.SanctuaryEntities;
import net.mokus.sanctuary.events.StrangeEvents;
import net.mokus.sanctuary.item.BookOfDomination;
import net.mokus.sanctuary.item.SanctuaryItems;
import net.mokus.sanctuary.menu.SanctuaryMenus;
import net.mokus.sanctuary.networking.BookAttackPayload;
import net.mokus.sanctuary.networking.ScreenShakePacket;
import net.mokus.sanctuary.sanctuary.SanctuaryRegion;
import net.mokus.sanctuary.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.List;

public class Sanctuary implements ModInitializer {
    public static final SimpleParticleType SHOCKWAVE = FabricParticleTypes.simple();
    public static final SimpleParticleType SHOCKWAVEOS = FabricParticleTypes.simple();
    public static final ParticleType<ColorParticleOption> COLORED_ENCHANT = FabricParticleTypes.complex(ColorParticleOption::codec, ColorParticleOption::streamCodec);
    //Could someone tell me WHY THE FUCK THIS REG DIDN'T WORK PROPERLY BUT IT WORKS FINE HERE? WHYYYYY

    public static final String MOD_ID = "sanctuary";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        SanctuaryItems.init();

        SanctuaryBlocks.init();
        SanctuaryBlockEntities.init();

        SanctuarySounds.init();

        LithiumConfig.iDontTrustAnyOfYouSoIAddedThisSoNoMatterWhatMyModShouldWork();

        Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "shockwave"), SHOCKWAVE);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "shockwaveos"), SHOCKWAVEOS);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "colored_enchant"), COLORED_ENCHANT);

        ScreenShakePacket.registerPayloadType();

        SanctuaryDamageSources.init();
        SanctuaryDataComponents.init();

        StrangeEvents.serverEvents();
        SanctuaryLootTables.init();

        SanctuaryCommands.init();
        SanctuaryMenus.init();

        SanctuaryEntities.init();

        PayloadTypeRegistry.playC2S().register(BookAttackPayload.TYPE, BookAttackPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(BookAttackPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof BookOfDomination)) {
                return;
            }
            ServerLevel serverLevel = player.level();
            PrisonComponent prison = SanctuaryCComponents.PRISON.get(serverLevel);
            SanctuaryRegion region = prison.getRegion();
            if (region == null) {
                return;
            }
            BlockPos pos = region.center();
            Vec3 origin = Vec3.atCenterOf(pos);

            if (player.getCooldowns().isOnCooldown(stack)) return;

            switch (prison.getMode()) {
                case 0 -> {
                }
                case 1 -> {
                    BookOfDomination.fuckoff(serverLevel, origin);
                    ScreenShakePacket.send(serverLevel, origin, 32, 1, 20);
                    player.getCooldowns().addCooldown(stack, 40);
                }
                case 2 -> {
                    List<ServerPlayer> targets = serverLevel.players().stream()
                            .filter(p -> !SanctuaryMarkCheck.hasMark(p) && prison.isEntityInRegion(p))
                            .sorted(Comparator.comparingDouble(p -> p.distanceToSqr(origin)))
                            .toList();
                    if (!targets.isEmpty()) {
                        for (int i = 0; i < 5; i++) {
                            DefenseEntity sword = new DefenseEntity(SanctuaryEntities.DEFENSE_ENTITY, serverLevel);
                            sword.setPos(origin);
                            sword.setTarget(targets.get(i % targets.size()));
                            serverLevel.addFreshEntity(sword);
                        }
                    }
                    player.getCooldowns().addCooldown(stack, 20);
                }
            }

        });
    }
}
