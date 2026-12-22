package io.github.santiagosantofimio.grimoria.entity;

import java.util.UUID;
import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.school.School;
import io.github.santiagosantofimio.grimoria.spell.Aim;
import io.github.santiagosantofimio.grimoria.spell.Censorship;
import io.github.santiagosantofimio.grimoria.spell.Element;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public class Archivist extends Monster implements RangedAttackMob {

    private static final String AWAKE = "Awake";
    private static final String GOLEMS = "GolemsCalled";
    private static final double WAKE_DISTANCE = 12.0;
    private static final double ARENA_RADIUS = 20.0;
    private static final float PAGE_DAMAGE = 5.0F;
    private static final float RUNE_DAMAGE = 6.0F;
    private static final double RUNE_RADIUS = 2.2;
    private static final int RUNE_FUSE = 30;
    private static final int RUNE_INTERVAL = 140;
    private static final int TOME_INTERVAL = 220;
    private static final int TOME_CAP = 4;
    private static final int CENSOR_INTERVAL = 260;
    private static final int GOLEMS_IN_PHASE_THREE = 2;
    private static final List<School> CYCLE = List.of(School.FIRE, School.FROST, School.ARCANE);

    private static final EntityDataAccessor<Integer> SHIELD = SynchedEntityData.defineId(Archivist.class, EntityDataSerializers.INT);

    private static final class Rune {
        final Vec3 center;
        int fuse = RUNE_FUSE;

        Rune(Vec3 center) {
            this.center = center;
        }
    }

    private final ServerBossEvent bossBar = new ServerBossEvent(UUID.randomUUID(),
            Component.translatable("entity.grimoria.archivist"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
    private final List<Rune> runes = new ArrayList<>();
    private boolean awake;
    private boolean golemsCalled;
    private int shieldTimer;

    public Archivist(EntityType<? extends Archivist> type, Level level) {
        super(type, level);
        xpReward = 250;
        setPersistenceRequired();
        setNoAi(true);
        bossBar.setVisible(false);
        if (!level.isClientSide()) {
            double health = GrimoriaConfig.get().archivistHealth();
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
            setHealth((float) health);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHIELD, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, () -> 40, () -> 60, 16.0F));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 20.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public boolean isAwake() {
        return awake;
    }

    public void wake() {
        if (awake) {
            return;
        }
        awake = true;
        bossBar.setVisible(true);
        setNoAi(false);
        shieldTimer = shieldInterval();
        setShield(School.FIRE);
        if (level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ENCHANT, getX(), getY() + 1.5, getZ(), 80, 1.0, 1.5, 1.0, 0.5);
            playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 2.0F, 0.6F);
        }
    }

    public School shield() {
        int index = entityData.get(SHIELD);
        return index >= 0 && index < CYCLE.size() ? CYCLE.get(index) : School.NONE;
    }

    public void setShield(School school) {
        entityData.set(SHIELD, Math.max(0, CYCLE.indexOf(school)));
        updateBossName();
    }

    public int phase() {
        float fraction = getHealth() / getMaxHealth();
        return fraction > 0.66F ? 1 : fraction > 0.33F ? 2 : 3;
    }

    private int shieldInterval() {
        double seconds = phase() == 3 ? GrimoriaConfig.get().archivistShieldSecondsFinal() : GrimoriaConfig.get().archivistShieldSeconds();
        return Math.max(20, (int) (seconds * 20));
    }

    public double shieldMultiplier(Element element) {
        School school = switch (element) {
            case FIRE -> School.FIRE;
            case FROST -> School.FROST;
            default -> School.ARCANE;
        };
        return school == shield() ? 1.0 : GrimoriaConfig.get().archivistMismatchMultiplier();
    }

    private boolean spellHit;

    public void beginSpellHit() {
        spellHit = true;
    }

    public void endSpellHit() {
        spellHit = false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!spellHit && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            amount *= (float) GrimoriaConfig.get().archivistMismatchMultiplier();
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (!awake && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level() instanceof ServerLevel level && !awake && tickCount % 10 == 0) {
            Player near = level.getNearestPlayer(this, WAKE_DISTANCE);
            if (near != null && !near.isSpectator() && !near.isCreative()) {
                wake();
            }
        }
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (!(level() instanceof ServerLevel level) || !hasLineOfSight(target)) {
            return;
        }
        Aim.line(level, ParticleTypes.CRIT, getEyePosition(), Aim.middle(target));
        target.hurt(level.damageSources().indirectMagic(this, this), PAGE_DAMAGE);
        playSound(SoundEvents.BOOK_PAGE_TURN, 2.0F, 0.8F);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!awake) {
            return;
        }
        bossBar.setProgress(getHealth() / getMaxHealth());
        tickShield(level);
        tickRunes(level);
        LivingEntity target = getTarget();
        if (target == null) {
            return;
        }
        int phase = phase();
        if (phase == 1 && tickCount % TOME_INTERVAL == 0) {
            callTomes(level, target);
        }
        if (phase >= 2 && tickCount % CENSOR_INTERVAL == 0) {
            censor(level);
        }
        if (phase >= 2 && tickCount % RUNE_INTERVAL == 0) {
            plantRunes(level, target);
        }
        if (phase == 3) {
            darken(level);
            if (!golemsCalled) {
                golemsCalled = true;
                callGolems(level, target);
            }
        }
    }

    private void tickShield(ServerLevel level) {
        if (--shieldTimer <= 0) {
            School next = rotateShield();
            for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(ARENA_RADIUS))) {
                player.sendOverlayMessage(Component.translatable("message.grimoria.archivist.shield." + next.id()).withStyle(ChatFormatting.GOLD));
            }
            playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.0F, 0.5F);
        }
        if (tickCount % 4 == 0) {
            ParticleOptions particle = switch (shield()) {
                case FIRE -> ParticleTypes.FLAME;
                case FROST -> ParticleTypes.SNOWFLAKE;
                default -> ParticleTypes.WITCH;
            };
            for (int i = 0; i < 6; i++) {
                double angle = tickCount * 0.1 + i * Math.PI / 3.0;
                level.sendParticles(particle, getX() + Math.cos(angle) * 1.1, getY() + 1.0 + Math.sin(tickCount * 0.05 + i) * 0.8, getZ() + Math.sin(angle) * 1.1, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }

    public School rotateShield() {
        School next = CYCLE.get((CYCLE.indexOf(shield()) + 1) % CYCLE.size());
        setShield(next);
        shieldTimer = shieldInterval();
        return next;
    }

    private void updateBossName() {
        School school = shield();
        bossBar.setName(Component.translatable("entity.grimoria.archivist").append(Component.literal(" - ")).append(Component.translatable("school.grimoria." + school.id()).withStyle(style -> style.withColor(school.color()))));
    }

    private void callTomes(ServerLevel level, LivingEntity target) {
        int existing = level.getEntitiesOfClass(WanderingTome.class, getBoundingBox().inflate(ARENA_RADIUS)).size();
        for (int i = 0; i < 2 && existing + i < TOME_CAP; i++) {
            WanderingTome tome = ModEntities.WANDERING_TOME.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            if (tome == null) {
                continue;
            }
            tome.snapTo(getX() + (i == 0 ? 1.5 : -1.5), getY() + 2.0, getZ(), getYRot(), 0.0F);
            tome.finalizeSpawn(level, level.getCurrentDifficultyAt(blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
            level.addFreshEntity(tome);
            level.sendParticles(ParticleTypes.ENCHANT, tome.getX(), tome.getY(), tome.getZ(), 15, 0.3, 0.3, 0.3, 0.2);
        }
        playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 2.0F, 1.0F);
    }

    private void callGolems(ServerLevel level, LivingEntity target) {
        for (int i = 0; i < GOLEMS_IN_PHASE_THREE; i++) {
            InkGolem golem = ModEntities.INK_GOLEM.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            if (golem == null) {
                continue;
            }
            golem.snapTo(getX() + (i == 0 ? 3.0 : -3.0), getY(), getZ(), getYRot(), 0.0F);
            golem.finalizeSpawn(level, level.getCurrentDifficultyAt(blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
            golem.setTarget(target);
            level.addFreshEntity(golem);
            level.sendParticles(ParticleTypes.SQUID_INK, golem.getX(), golem.getY() + 1.0, golem.getZ(), 30, 0.5, 1.0, 0.5, 0.05);
        }
        playSound(SoundEvents.WITHER_SPAWN, 1.0F, 1.6F);
    }

    private void darken(ServerLevel level) {
        if (tickCount % 40 != 0) {
            return;
        }
        for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(ARENA_RADIUS), p -> !p.isSpectator() && !p.isCreative())) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false), this);
        }
    }

    public void censor(ServerLevel level) {
        int seconds = GrimoriaConfig.get().archivistSilenceSeconds();
        for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(ARENA_RADIUS), p -> !p.isSpectator() && !p.isCreative())) {
            if (!(player instanceof ServerPlayer serverPlayer)) {
                continue;
            }
            ItemStack wand = serverPlayer.getMainHandItem();
            Optional<Spell> selected = wand.getItem() instanceof WandItem ? WandItem.selectedSpell(wand) : Optional.empty();
            selected.ifPresent(spell -> {
                Censorship.silence(serverPlayer, spell.id(), level.getGameTime() + seconds * 20L);
                serverPlayer.sendOverlayMessage(Component.translatable("message.grimoria.archivist.censored", spell.coloredName(), seconds).withStyle(ChatFormatting.RED));
                level.sendParticles(ParticleTypes.SQUID_INK, serverPlayer.getX(), serverPlayer.getY() + 1.0, serverPlayer.getZ(), 20, 0.4, 0.6, 0.4, 0.02);
            });
        }
    }

    private void plantRunes(ServerLevel level, LivingEntity target) {
        for (int i = 0; i < 3; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double distance = i == 0 ? 0.0 : 1.5 + random.nextDouble() * 3.0;
            runes.add(new Rune(new Vec3(target.getX() + Math.cos(angle) * distance, target.getY(), target.getZ() + Math.sin(angle) * distance)));
        }
    }

    private void tickRunes(ServerLevel level) {
        Iterator<Rune> iterator = runes.iterator();
        while (iterator.hasNext()) {
            Rune rune = iterator.next();
            if (rune.fuse % 4 == 0) {
                for (int i = 0; i < 8; i++) {
                    double angle = i * Math.PI / 4.0;
                    level.sendParticles(ParticleTypes.ENCHANT, rune.center.x + Math.cos(angle) * RUNE_RADIUS, rune.center.y + 0.1, rune.center.z + Math.sin(angle) * RUNE_RADIUS, 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
            if (--rune.fuse > 0) {
                continue;
            }
            iterator.remove();
            level.sendParticles(ParticleTypes.EXPLOSION, rune.center.x, rune.center.y + 0.3, rune.center.z, 1, 0.0, 0.0, 0.0, 0.0);
            level.playSound(null, rune.center.x, rune.center.y, rune.center.z, SoundEvents.AMETHYST_BLOCK_RESONATE, getSoundSource(), 2.0F, 0.6F);
            for (Player player : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(rune.center, rune.center).inflate(RUNE_RADIUS, 1.5, RUNE_RADIUS), p -> !p.isSpectator() && !p.isCreative())) {
                player.hurt(level.damageSources().indirectMagic(this, this), RUNE_DAMAGE);
            }
        }
    }

    public int runeCount() {
        return runes.size();
    }

    public boolean showsBarTo(ServerPlayer player) {
        return bossBar.isVisible() && bossBar.getPlayers().contains(player);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(AWAKE, awake);
        tag.putBoolean(GOLEMS, golemsCalled);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        awake = tag.getBooleanOr(AWAKE, false);
        golemsCalled = tag.getBooleanOr(GOLEMS, false);
        setNoAi(!awake);
        bossBar.setVisible(awake);
        shieldTimer = shieldInterval();
        updateBossName();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return awake ? SoundEvents.EVOKER_AMBIENT : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.EVOKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }
}
