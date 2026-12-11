package net.mokus.sanctuary.entity;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.mokus.sanctuary.Sanctuary;
import net.mokus.sanctuary.util.SanctuaryDamageSources;
import org.jetbrains.annotations.Nullable;

public class DefenseEntity extends Entity {
    private static final double SPEED = 0.8;
    private static final int AGE = 120;

    private final InterpolationHandler interpolation = new InterpolationHandler(this, 2);

    @Nullable
    private Player target;
    private double riseTo;
    private boolean rising = true;

    public DefenseEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public void setTarget(Player target) {
        this.target = target;
        this.riseTo = getY() + 6.0;
        setXRot(-90f);
        setYRot(yawTo(targetPos().subtract(position())));
        this.yRotO = getYRot();
        this.xRotO = getXRot();
    }

    private Vec3 targetPos() {
        return target.position().add(0, target.getBbHeight() * 0.5, 0);
    }

    private float yawTo(Vec3 to) {
        return (float) (Mth.atan2(-to.x, to.z) * 180.0 / Math.PI);
    }

    private void aim() {
        Vec3 to = targetPos().subtract(position());
        double horizontal = Math.sqrt(to.x * to.x + to.z * to.z);
        float pitch = (float) (-Mth.atan2(to.y, horizontal) * 180.0 / Math.PI);
        setYRot(Mth.rotLerp(0.5f, getYRot(), yawTo(to)));
        setXRot(Mth.rotLerp(0.5f, getXRot(), pitch));
    }

    @Override
    public InterpolationHandler getInterpolation() {
        return interpolation;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            interpolation.interpolate();
            for (int i = 0; i < 1; i++) {
                level().addParticle(ColorParticleOption.create(Sanctuary.COLORED_ENCHANT, 0xFFff4283), getX(), getY(), getZ(), random.nextDouble() - 0.5, random.nextDouble() - 0.5, random.nextDouble() - 0.5);
            }
            return;
        }
        if (target == null || !target.isAlive() || tickCount > AGE) {
            discard();
            return;
        }

        if (rising) {
            double remaining = riseTo - getY();
            if (remaining > 0.001) {
                setYRot(yawTo(targetPos().subtract(position())));
                Vec3 velocity = new Vec3(0, Math.min(0.9, remaining), 0);
                setDeltaMovement(velocity);
                setPos(position().add(velocity));
                return;
            }
            rising = false;
        }

        Vec3 to = targetPos().subtract(position());
        double dist = to.length();
        if (dist < 1.0) {
            if (level() instanceof ServerLevel serverLevel) {
                DamageSource damageSource = new DamageSource(
                        serverLevel.registryAccess()
                                .lookupOrThrow(Registries.DAMAGE_TYPE)
                                .get(SanctuaryDamageSources.SANCTUARY_DAMAGE.identifier()).get()
                );
                target.hurtServer(serverLevel, damageSource, 8.0f);
            }
            discard();
            return;
        }
        aim();
        Vec3 velocity = to.scale(Math.min(SPEED, dist) / dist);
        setDeltaMovement(velocity);
        setPos(position().add(velocity));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float f) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
    }
}