package io.github.santiagosantofimio.grimoria.entity;

import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FamiliarTome extends Familiar {

    public FamiliarTome(EntityType<? extends FamiliarTome> type, Level level) {
        super(type, level, FamiliarType.TOME);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0);
    }

    @Override
    public void joinOwner(ServerPlayer player) {
        Vec3 spot = besideOwner(player, 0.025, 1.2, 0.1);
        moveTo(spot.x, spot.y, spot.z, player.getYRot(), 0.0F);
        setDeltaMovement(Vec3.ZERO);
    }

    @Override
    protected void assist(ServerLevel level, ServerPlayer player) {
        noPhysics = distanceToSqr(player) > 64.0;
        steer(besideOwner(player, 0.025, 1.5, 0.3), 0.45);
        if (tickCount % (isBoosted() ? 10 : 30) == 0) {
            level.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.4, player.getZ(), 6, 0.3, 0.4, 0.3, 0.2);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide && random.nextInt(12) == 0) {
            this.level.addParticle(ParticleTypes.ENCHANT, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0.0, 0.02, 0.0);
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BOOK_PUT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BOOK_PUT;
    }
}
