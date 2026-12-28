package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import io.github.santiagosantofimio.grimoria.entity.Familiar;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarStorage;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import io.github.santiagosantofimio.grimoria.familiar.Familiars;
import io.github.santiagosantofimio.grimoria.item.StackData;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.ritual.Rituals;
import io.github.santiagosantofimio.grimoria.spell.Combos;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import io.github.santiagosantofimio.grimoria.spell.Targeting;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FamiliarScenarios {

    private static final BlockPos ALTAR = new BlockPos(4, 2, 4);
    private static final List<BlockPos> PEDESTALS = List.of(new BlockPos(4, 2, 2), new BlockPos(6, 2, 4), new BlockPos(4, 2, 6), new BlockPos(2, 2, 4));

    private FamiliarScenarios() {
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }

    private static ServerPlayer join(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        ServerPlayer player = new ServerPlayer(server, helper.getLevel(), new GameProfile(UUID.randomUUID(), "grimoria-test"));
        player.connection = new ServerGamePacketListenerImpl(server, new Connection(PacketFlow.SERVERBOUND), player);
        helper.getLevel().addNewPlayer(player);
        PlayerList online = server.getPlayerList();
        online.getPlayers().add(player);
        playersById(online).put(player.getUUID(), player);
        return player;
    }

    private static Map<UUID, ServerPlayer> playersById(PlayerList online) {
        try {
            Field field = PlayerList.class.getDeclaredField("playersByUUID");
            field.setAccessible(true);
            return (Map<UUID, ServerPlayer>) field.get(online);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static ServerPlayer player(GameTestHelper helper) {
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        ServerPlayer player = join(helper);
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 1.5)));
        player.setYRot(0.0F);
        player.setXRot(0.0F);
        return player;
    }

    private static Familiar bound(GameTestHelper helper, ServerPlayer player, FamiliarType type, int points) {
        Familiars.bind(player, type);
        Familiars.setPoints(player, type, points);
        Familiar familiar = Familiars.companion(player);
        check(helper, familiar != null && familiar.kind() == type, type + " should be out");
        return familiar;
    }

    private static Mob husk(GameTestHelper helper, int x, int z) {
        return helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(x, 2, z));
    }

    private static List<Familiar> companions(GameTestHelper helper, ServerPlayer player) {
        return helper.getLevel().getEntitiesOfClass(Familiar.class, player.getBoundingBox().inflate(32.0), familiar -> familiar.isAlive() && familiar.isOwnedBy(player.getUUID()));
    }

    private static ManaPool pool(GameTestHelper helper, ServerPlayer player) {
        return ManaStorage.get(helper.getLevel()).poolOf(player);
    }

    private static void finish(GameTestHelper helper, ServerPlayer player) {
        if (Familiars.keeper(player).isPresent()) {
            Familiars.toggle(player);
        }
        helper.succeed();
    }

    private static void bindingRitual(GameTestHelper helper, FamiliarType type, Item second, Item third, double manaCost) {
        ServerPlayer player = player(helper);
        helper.setBlock(ALTAR, ModRegistries.ARCANE_ALTAR.get());
        List<Item> offerings = List.of(ModContent.BINDING_SEAL.get(), second, third, ModRegistries.ARCANE_DUST.get());
        offer(helper, offerings);
        check(helper, Rituals.attempt(helper.getLevel(), player, helper.absolutePos(ALTAR)), "binding starts");
        helper.runAfterDelay(75, () -> {
            check(helper, Familiars.isBound(player, type), "the familiar is bound");
            check(helper, Familiars.companion(player) != null && Familiars.companion(player).kind() == type, "the familiar appears");
            check(helper, pedestal(helper, 0).item().isEmpty(), "the seal is consumed");
            double mana = pool(helper, player).mana();
            check(helper, mana >= 99.0 - manaCost && mana < 106.0 - manaCost, "the ritual costs " + manaCost + ", left " + mana);
            offer(helper, offerings);
            pool(helper, player).restore(100.0);
            Rituals.attempt(helper.getLevel(), player, helper.absolutePos(ALTAR));
            helper.runAfterDelay(75, () -> {
                check(helper, !pedestal(helper, 0).item().isEmpty(), "a second binding is refused");
                finish(helper, player);
            });
        });
    }

    private static void offer(GameTestHelper helper, List<Item> offerings) {
        for (int i = 0; i < PEDESTALS.size(); i++) {
            helper.setBlock(PEDESTALS.get(i), ModContent.ARCANE_PEDESTAL.get());
            pedestal(helper, i).setItem(new ItemStack(offerings.get(i)));
        }
    }

    private static PedestalBlockEntity pedestal(GameTestHelper helper, int index) {
        return (PedestalBlockEntity) helper.getBlockEntity(PEDESTALS.get(index));
    }

    public static void ritualBindsTheWisp(GameTestHelper helper) {
        bindingRitual(helper, FamiliarType.WISP, ModContent.WISP_ESSENCE.get(), ModContent.MOONBLOOM.get(), 60.0);
    }

    public static void ritualBindsTheTome(GameTestHelper helper) {
        bindingRitual(helper, FamiliarType.TOME, ModContent.LIVING_PAGE.get(), Items.BOOK, 60.0);
    }

    public static void ritualBindsTheGolem(GameTestHelper helper) {
        bindingRitual(helper, FamiliarType.GOLEM, ModContent.LIVING_INK.get(), ModContent.ETHER_BLOCK_ITEM.get(), 80.0);
    }

    public static void onlyOneFamiliarWalksAtOnce(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        bound(helper, player, FamiliarType.WISP, 0);
        bound(helper, player, FamiliarType.TOME, 0);
        check(helper, companions(helper, player).size() == 1, "one familiar after binding two");
        Familiars.cycle(player);
        check(helper, companions(helper, player).size() == 1, "one familiar after switching");
        check(helper, Familiars.companion(player).kind() == FamiliarType.WISP, "switching calls the other one");
        finish(helper, player);
    }

    public static void stowedFamiliarKeepsItsWounds(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        bound(helper, player, FamiliarType.GOLEM, 0).setHealth(11.0F);
        Familiars.toggle(player);
        check(helper, companions(helper, player).isEmpty(), "dismissed familiar leaves");
        Familiars.toggle(player);
        check(helper, Math.abs(Familiars.companion(player).getHealth() - 11.0F) < 0.1F, "calling it back does not heal it");
        finish(helper, player);
    }

    public static void wispFamiliarStrikesOnlyMonsters(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Mob husk = husk(helper, 4, 6);
        Mob cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(6, 2, 3));
        Mob enderman = helper.spawnWithNoFreeWill(EntityType.ENDERMAN, new BlockPos(2, 2, 3));
        bound(helper, player, FamiliarType.WISP, 0);
        helper.runAfterDelay(50, () -> {
            float lost = husk.getMaxHealth() - husk.getHealth();
            check(helper, lost > 1.0F && lost < 5.0F, "husk takes one or two light hits, lost " + lost);
            check(helper, cow.getHealth() == cow.getMaxHealth(), "animals are safe");
            check(helper, enderman.getHealth() == enderman.getMaxHealth(), "calm neutral mobs are safe");
            check(helper, !Combos.isMarked(husk), "no mark below level three");
            finish(helper, player);
        });
    }

    public static void masterWispMarksItsTarget(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Mob husk = husk(helper, 4, 5);
        bound(helper, player, FamiliarType.WISP, 150);
        helper.runAfterDelay(30, () -> {
            check(helper, Combos.isMarked(husk), "level three marks for combos");
            finish(helper, player);
        });
    }

    public static void tomeFamiliarAddsToTheInkwell(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        double base = pool(helper, player).regenPerTick();
        bound(helper, player, FamiliarType.TOME, 0);
        check(helper, Math.abs(pool(helper, player).regenPerTick() - base * 1.10) < 1.0E-6, "level one adds 10 percent");
        Familiars.setPoints(player, FamiliarType.TOME, 150);
        check(helper, Math.abs(pool(helper, player).regenPerTick() - base * 1.20) < 1.0E-6, "level three adds 20 percent");
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModContent.BOTTOMLESS_INKWELL.get()));
        check(helper, Math.abs(pool(helper, player).regenPerTick() - base * 1.45) < 1.0E-6, "inkwell and tome add up");
        Familiars.toggle(player);
        check(helper, Math.abs(pool(helper, player).regenPerTick() - base * 1.25) < 1.0E-6, "the bonus leaves with the tome");
        helper.succeed();
    }

    public static void masterTomeHalvesOneSpell(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        arm(helper, player, "remedy");
        bound(helper, player, FamiliarType.TOME, 150);
        player.setHealth(4.0F);
        cast(helper, player);
        double first = pool(helper, player).mana();
        check(helper, Math.abs(first - 90.0) < 0.5, "remedy costs 10 instead of 20, left " + first);
        player.getCooldowns().removeCooldown(ModRegistries.APPRENTICE_WAND.get());
        player.setHealth(4.0F);
        cast(helper, player);
        double second = pool(helper, player).mana();
        check(helper, Math.abs(second - 70.0) < 0.5, "the next one is paid in full, left " + second);
        finish(helper, player);
    }

    public static void golemFamiliarDrawsAndSlowsEnemies(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Mob husk = husk(helper, 4, 4);
        husk.setTarget(player);
        Familiar golem = bound(helper, player, FamiliarType.GOLEM, 40);
        helper.runAfterDelay(80, () -> {
            check(helper, husk.getTarget() == golem, "the enemy turns to the golem");
            check(helper, husk.getHealth() < husk.getMaxHealth(), "the golem hits back");
            check(helper, husk.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "level two slows");
            finish(helper, player);
        });
    }

    public static void golemKillsCountOnce(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Mob husk = husk(helper, 4, 3);
        husk.setHealth(1.0F);
        husk.setTarget(player);
        bound(helper, player, FamiliarType.GOLEM, 0);
        helper.runAfterDelay(80, () -> {
            int points = Familiars.keeper(player).bond(FamiliarType.GOLEM).points();
            check(helper, !husk.isAlive(), "the golem finishes the husk");
            check(helper, points == 1, "one kill is one point, got " + points);
            finish(helper, player);
        });
    }

    public static void masterGolemSharesYourDamage(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Familiar golem = bound(helper, player, FamiliarType.GOLEM, 150);
        helper.runAfterDelay(5, () -> {
            float before = golem.getHealth();
            player.setHealth(player.getHealth() - 10.0F);
            helper.runAfterDelay(3, () -> {
                check(helper, Math.abs(player.getHealth() - 12.0F) < 0.6F, "two of the ten points come back, health " + player.getHealth());
                check(helper, Math.abs(before - golem.getHealth() - 2.0F) < 0.6F, "the golem pays for them");
                finish(helper, player);
            });
        });
    }

    public static void killsRaiseTheFamiliar(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Familiar tome = bound(helper, player, FamiliarType.TOME, 39);
        Mob husk = husk(helper, 4, 6);
        Mob cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(6, 2, 6));
        cow.hurt(DamageSource.playerAttack(player), 100.0F);
        Familiars.watch(player);
        check(helper, Familiars.level(player, FamiliarType.TOME) == 1, "animals give no points");
        husk.hurt(DamageSource.playerAttack(player), 100.0F);
        Familiars.watch(player);
        check(helper, Familiars.level(player, FamiliarType.TOME) == 2, "the fortieth monster gives level two");
        check(helper, tome.getMaxHealth() == 14.0F, "level two raises its health");
        finish(helper, player);
    }

    public static void fallenFamiliarComesBack(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Familiar golem = bound(helper, player, FamiliarType.GOLEM, 40);
        golem.hurt(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
        FamiliarStorage.Bond bond = Familiars.keeper(player).bond(FamiliarType.GOLEM);
        check(helper, bond.isDown(), "it rests after falling");
        check(helper, bond.points() == 40, "it keeps its points");
        Familiars.toggle(player);
        check(helper, companions(helper, player).isEmpty(), "it cannot be called while resting");
        bond.restUntil(helper.getLevel().getGameTime());
        Familiars.watch(player);
        Familiar back = Familiars.companion(player);
        check(helper, back != null && back.getHealth() == 40.0F, "it returns whole");
        finish(helper, player);
    }

    public static void familiarIsSafeFromPlayersAndFalls(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Familiar golem = bound(helper, player, FamiliarType.GOLEM, 0);
        ServerPlayer stranger = join(helper);
        check(helper, !Targeting.canHarm(player, golem) && !Targeting.canHarm(stranger, golem), "no spell targets it");
        golem.hurt(DamageSource.playerAttack(player), 5.0F);
        golem.hurt(DamageSource.playerAttack(stranger), 5.0F);
        golem.hurt(DamageSource.FALL, 5.0F);
        check(helper, golem.getHealth() == golem.getMaxHealth(), "players and falls do not wound it");
        Mob husk = husk(helper, 7, 7);
        golem.hurt(DamageSource.mobAttack(husk), 5.0F);
        check(helper, golem.getHealth() < golem.getMaxHealth(), "monsters do");
        finish(helper, player);
    }

    public static void familiarSpellSpursTheBoundOne(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        arm(helper, player, "familiar");
        double base = pool(helper, player).regenPerTick();
        Familiar tome = bound(helper, player, FamiliarType.TOME, 0);
        tome.setHealth(2.0F);
        cast(helper, player);
        check(helper, tome.getHealth() == tome.getMaxHealth() && tome.isBoosted(), "the spell heals and spurs it");
        check(helper, Math.abs(pool(helper, player).regenPerTick() - base * 1.20) < 1.0E-6, "a spurred tome gives twice as much");
        int loose = helper.getLevel().getEntitiesOfClass(Wisp.class, player.getBoundingBox().inflate(8.0), wisp -> wisp.isOwnedBy(player.getUUID())).size();
        check(helper, loose == 0, "no extra wisp is called");
        finish(helper, player);
    }

    public static void lostFamiliarReturnsToItsOwner(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Familiar golem = bound(helper, player, FamiliarType.GOLEM, 0);
        golem.moveTo(player.getX() + 30.0, player.getY() + 5.0, player.getZ());
        Familiars.watch(player);
        check(helper, golem.distanceTo(player) < 5.0F, "a distant familiar jumps back");
        golem.discard();
        Familiars.watch(player);
        check(helper, companions(helper, player).size() == 1, "a vanished familiar is called again");
        finish(helper, player);
    }

    public static void familiarsAreSaved(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        bound(helper, player, FamiliarType.WISP, 12);
        bound(helper, player, FamiliarType.GOLEM, 77);
        CompoundTag saved = FamiliarStorage.get(helper.getLevel()).save(new CompoundTag());
        FamiliarStorage.Keeper loaded = FamiliarStorage.load(saved).keeper(player.getUUID());
        check(helper, loaded.active() == FamiliarType.GOLEM && loaded.isOut(), "the active familiar is saved");
        check(helper, loaded.bond(FamiliarType.WISP).points() == 12 && loaded.bond(FamiliarType.GOLEM).points() == 77, "points are saved");
        check(helper, !loaded.isBound(FamiliarType.TOME), "nothing else is bound");
        finish(helper, player);
    }

    private static void arm(GameTestHelper helper, ServerPlayer player, String spell) {
        ItemStack wand = new ItemStack(ModRegistries.APPRENTICE_WAND.get());
        StackData.setImbuedSpells(wand, List.of(spell));
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        SpellbookStorage.get(helper.getLevel()).learn(player, spell);
    }

    private static void cast(GameTestHelper helper, ServerPlayer player) {
        player.getMainHandItem().getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
    }
}
