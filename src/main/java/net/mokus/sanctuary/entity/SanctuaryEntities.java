package net.mokus.sanctuary.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.mokus.sanctuary.Sanctuary;

public class SanctuaryEntities {

    public static final EntityType<DefenseEntity> DEFENSE_ENTITY = register(
            "defense_entity",
            EntityType.Builder.<DefenseEntity>of(DefenseEntity::new, MobCategory.MISC)
                    .sized(0.75f, 1.75f)
                    .updateInterval(1)
                    .noSave()
    );

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Sanctuary.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void init() {
    }

}
