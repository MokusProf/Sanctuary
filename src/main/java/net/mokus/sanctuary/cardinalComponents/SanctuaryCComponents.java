package net.mokus.sanctuary.cardinalComponents;

import net.minecraft.resources.Identifier;
import net.mokus.sanctuary.Sanctuary;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;
import org.ladysnake.cca.api.v3.world.WorldComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.world.WorldComponentInitializer;

public class SanctuaryCComponents implements EntityComponentInitializer, WorldComponentInitializer {

    public static final ComponentKey<PrisonComponent> PRISON =
            ComponentRegistry.getOrCreate(
                    Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "prison"),
                    PrisonComponent.class
            );

    public static final ComponentKey<SanctuaryPlayerComponent> SANCTUARY_PLAYER =
            ComponentRegistry.getOrCreate(
                    Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "sanctuary_player"),
                    SanctuaryPlayerComponent.class
            );

    public static final ComponentKey<KillstreakComponent> KILLSTREAK =
            ComponentRegistry.getOrCreate(
                    Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "killstreak"),
                    KillstreakComponent.class
            );

    public static final ComponentKey<AnnouncmentComponent> ANNOUNCEMENT =
            ComponentRegistry.getOrCreate(
                    Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, "announcement"),
                    AnnouncmentComponent.class
            );

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerForPlayers(SANCTUARY_PLAYER,SanctuaryPlayerComponent::new, RespawnCopyStrategy.ALWAYS_COPY);
        registry.registerForPlayers(KILLSTREAK,KillstreakComponent::new, RespawnCopyStrategy.NEVER_COPY);
        registry.registerForPlayers(ANNOUNCEMENT,AnnouncmentComponent::new, RespawnCopyStrategy.ALWAYS_COPY);
    }

    @Override
    public void registerWorldComponentFactories(WorldComponentFactoryRegistry registry) {
        registry.register(PRISON,PrisonComponent::new);
    }
}
