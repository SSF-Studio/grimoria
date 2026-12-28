package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import io.github.santiagosantofimio.grimoria.entity.Familiar;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarStorage;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import io.github.santiagosantofimio.grimoria.familiar.Familiars;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.ritual.Rituals;
import io.github.santiagosantofimio.grimoria.spell.Combos;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import io.github.santiagosantofimio.grimoria.spell.Targeting;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

public final class FamiliarScenarios {

    private static final BlockPos ALTAR = new BlockPos(4, 2, 4);
    private static final List<BlockPos> PEDESTALS = List.of(new BlockPos(4, 2, 2), new BlockPos(6, 2, 4), new BlockPos(4, 2, 6), new BlockPos(2, 2, 4));

    private FamiliarScenarios() {
    }

    private static ServerPlayer player(GameTestHelper helper) {
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        return place(helper, helper.makeMockServerPlayerInLevel());
    }

    private static ServerPlayer survivor(GameTestHelper helper) {
        player(helper);
        MinecraftServer server = helper.getLevel().getServer();
        server.setDifficulty(Difficulty.NORMAL, true);
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "survivor"), false);
        ServerPlayer player = new ServerPlayer(server, helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL);
        return place(helper, player);
    }

    private static ServerPlayer place(GameTestHelper helper, ServerPlayer player) {
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 2.0, 1.5)));
        player.setYRot(0.0F);
        player.setXRot(0.0F);
        return player;
    }

    private static Familiar bound(GameTestHelper helper, ServerPlayer player, FamiliarType type, int points) {
        Familiars.bind(player, type);
        Familiars.setPoints(player, type, points);
        Familiar familiar = Familiars.companion(player);
        helper.assertTrue(familiar != null && familiar.kind() == type, type + " should be out");
        return familiar;
    }

    private static Mob husk(GameTestHelper helper, int x, int z) {
        return helper.spawnWithNoFreeWill(EntityTypes.HUSK, new BlockPos(x, 2, z));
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
        helper.assertTrue(Rituals.attempt(helper.getLevel(), player, helper.absolutePos(ALTAR)), "binding starts");
        helper.runAfterDelay(75, () -> {
            helper.assertTrue(Familiars.isBound(player, type), "the familiar is bound");
            helper.assertTrue(Familiars.companion(player) != null && Familiars.companion(player).kind() == type, "the familiar appears");
            helper.assertTrue(pedestal(helper, 0).item().isEmpty(), "the seal is consumed");
            double mana = pool(helper, player).mana();
            helper.assertTrue(mana >= 99.0 - manaCost && mana < 106.0 - manaCost, "the ritual costs " + manaCost + ", left " + mana);
            offer(helper, offerings);
            pool(helper, player).restore(100.0);
            Rituals.attempt(helper.getLevel(), player, helper.absolutePos(ALTAR));
            helper.runAfterDelay(75, () -> {
                helper.assertTrue(!pedestal(helper, 0).item().isEmpty(), "a second binding is refused");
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
        return helper.getBlockEntity(PEDESTALS.get(index), PedestalBlockEntity.class);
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
        helper.assertTrue(companions(helper, player).size() == 1, "one familiar after binding two");
        Familiars.cycle(player);
        helper.assertTrue(companions(helper, player).size() == 1, "one familiar after switching");
        helper.assertTrue(Familiars.companion(player).kind() == FamiliarType.WISP, "switching calls the other one");
        finish(helper, player);
    }

    public static void stowedFamiliarKeepsItsWounds(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        bound(helper, player, FamiliarType.GOLEM, 0).setHealth(11.0F);
        Familiars.toggle(player);
        helper.assertTrue(companions(helper, player).isEmpty(), "dismissed familiar leaves");
        Familiars.toggle(player);
        helper.assertTrue(Math.abs(Familiars.companion(player).getHealth() - 11.0F) < 0.1F, "calling it back does not heal it");
        finish(helper, player);
    }

    public static void wispFamiliarStrikesOnlyMonsters(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Mob husk = husk(helper, 4, 6);
        Mob cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(6, 2, 3));
        Mob enderman = helper.spawnWithNoFreeWill(EntityTypes.ENDERMAN, new BlockPos(2, 2, 3));
        bound(helper, player, FamiliarType.WISP, 0);
        helper.runAfterDelay(50, () -> {
            float lost = husk.getMaxHealth() - husk.getHealth();
            helper.assertTrue(lost > 1.0F && lost < 5.0F, "husk takes one or two light hits, lost " + lost);
            helper.assertTrue(cow.getHealth() == cow.getMaxHealth(), "animals are safe");
            helper.assertTrue(enderman.getHealth() == enderman.getMaxHealth(), "calm neutral mobs are safe");
            helper.assertTrue(!Combos.isMarked(husk), "no mark below level three");
            finish(helper, player);
        });
    }

    public static void masterWispMarksItsTarget(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Mob husk = husk(helper, 4, 5);
        bound(helper, player, FamiliarType.WISP, 150);
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(Combos.isMarked(husk), "level three marks for combos");
            finish(helper, player);
        });
    }

    public static void tomeFamiliarAddsToTheInkwell(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        double base = pool(helper, player).regenPerTick();
        bound(helper, player, FamiliarType.TOME, 0);
        helper.assertTrue(Math.abs(pool(helper, player).regenPerTick() - base * 1.10) < 1.0E-6, "level one adds 10 percent");
        Familiars.setPoints(player, FamiliarType.TOME, 150);
        helper.assertTrue(Math.abs(pool(helper, player).regenPerTick() - base * 1.20) < 1.0E-6, "level three adds 20 percent");
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModContent.BOTTOMLESS_INKWELL.get()));
        helper.assertTrue(Math.abs(pool(helper, player).regenPerTick() - base * 1.45) < 1.0E-6, "inkwell and tome add up");
        Familiars.toggle(player);
        helper.assertTrue(Math.abs(pool(helper, player).regenPerTick() - base * 1.25) < 1.0E-6, "the bonus leaves with the tome");
        helper.succeed();
    }

    public static void masterTomeHalvesOneSpell(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        arm(helper, player, "remedy");
        bound(helper, player, FamiliarType.TOME, 150);
        player.setHealth(4.0F);
        cast(helper, player);
        double first = pool(helper, player).mana();
        helper.assertTrue(Math.abs(first - 90.0) < 0.5, "remedy costs 10 instead of 20, left " + first);
        player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(player.getMainHandItem()));
        player.setHealth(4.0F);
        cast(helper, player);
        double second = pool(helper, player).mana();
        helper.assertTrue(Math.abs(second - 70.0) < 0.5, "the next one is paid in full, left " + second);
        finish(helper, player);
    }

    public static void golemFamiliarDrawsAndSlowsEnemies(GameTestHelper helper) {
        ServerPlayer player = survivor(helper);
        Mob husk = husk(helper, 4, 4);
        husk.setTarget(player);
        Familiar golem = bound(helper, player, FamiliarType.GOLEM, 40);
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(husk.getTarget() == golem, "the enemy turns to the golem");
            helper.assertTrue(husk.getHealth() < husk.getMaxHealth(), "the golem hits back");
            helper.assertTrue(husk.hasEffect(MobEffects.SLOWNESS), "level two slows");
            finish(helper, player);
        });
    }

    public static void golemKillsCountOnce(GameTestHelper helper) {
        ServerPlayer player = survivor(helper);
        Mob husk = husk(helper, 4, 3);
        husk.setHealth(1.0F);
        husk.setTarget(player);
        bound(helper, player, FamiliarType.GOLEM, 0);
        helper.runAfterDelay(80, () -> {
            int points = Familiars.keeper(player).bond(FamiliarType.GOLEM).points();
            helper.assertTrue(!husk.isAlive(), "the golem finishes the husk");
            helper.assertTrue(points == 1, "one kill is one point, got " + points);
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
                helper.assertTrue(Math.abs(player.getHealth() - 12.0F) < 0.6F, "two of the ten points come back, health " + player.getHealth());
                helper.assertTrue(Math.abs(before - golem.getHealth() - 2.0F) < 0.6F, "the golem pays for them");
                finish(helper, player);
            });
        });
    }

    public static void killsRaiseTheFamiliar(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Familiar tome = bound(helper, player, FamiliarType.TOME, 39);
        Mob husk = husk(helper, 4, 6);
        Mob cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(6, 2, 6));
        cow.hurt(helper.getLevel().damageSources().playerAttack(player), 100.0F);
        Familiars.watch(player);
        helper.assertTrue(Familiars.level(player, FamiliarType.TOME) == 1, "animals give no points");
        husk.hurt(helper.getLevel().damageSources().playerAttack(player), 100.0F);
        Familiars.watch(player);
        helper.assertTrue(Familiars.level(player, FamiliarType.TOME) == 2, "the fortieth monster gives level two");
        helper.assertTrue(tome.getMaxHealth() == 14.0F, "level two raises its health");
        finish(helper, player);
    }

    public static void fallenFamiliarComesBack(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Familiar golem = bound(helper, player, FamiliarType.GOLEM, 40);
        golem.hurt(helper.getLevel().damageSources().genericKill(), Float.MAX_VALUE);
        FamiliarStorage.Bond bond = Familiars.keeper(player).bond(FamiliarType.GOLEM);
        helper.assertTrue(bond.isDown(), "it rests after falling");
        helper.assertTrue(bond.points() == 40, "it keeps its points");
        Familiars.toggle(player);
        helper.assertTrue(companions(helper, player).isEmpty(), "it cannot be called while resting");
        bond.restUntil(helper.getLevel().getGameTime());
        Familiars.watch(player);
        Familiar back = Familiars.companion(player);
        helper.assertTrue(back != null && back.getHealth() == 40.0F, "it returns whole");
        finish(helper, player);
    }

    public static void familiarIsSafeFromPlayersAndFalls(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Familiar golem = bound(helper, player, FamiliarType.GOLEM, 0);
        ServerPlayer stranger = helper.makeMockServerPlayerInLevel();
        helper.assertTrue(!Targeting.canHarm(player, golem) && !Targeting.canHarm(stranger, golem), "no spell targets it");
        golem.hurt(helper.getLevel().damageSources().playerAttack(player), 5.0F);
        golem.hurt(helper.getLevel().damageSources().playerAttack(stranger), 5.0F);
        golem.hurt(helper.getLevel().damageSources().fall(), 5.0F);
        helper.assertTrue(golem.getHealth() == golem.getMaxHealth(), "players and falls do not wound it");
        Mob husk = husk(helper, 7, 7);
        golem.hurt(helper.getLevel().damageSources().mobAttack(husk), 5.0F);
        helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "monsters do");
        finish(helper, player);
    }

    public static void familiarSpellSpursTheBoundOne(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        arm(helper, player, "familiar");
        double base = pool(helper, player).regenPerTick();
        Familiar tome = bound(helper, player, FamiliarType.TOME, 0);
        tome.setHealth(2.0F);
        cast(helper, player);
        helper.assertTrue(tome.getHealth() == tome.getMaxHealth() && tome.isBoosted(), "the spell heals and spurs it");
        helper.assertTrue(Math.abs(pool(helper, player).regenPerTick() - base * 1.20) < 1.0E-6, "a spurred tome gives twice as much");
        int loose = helper.getLevel().getEntitiesOfClass(Wisp.class, player.getBoundingBox().inflate(8.0), wisp -> wisp.isOwnedBy(player.getUUID())).size();
        helper.assertTrue(loose == 0, "no extra wisp is called");
        finish(helper, player);
    }

    public static void lostFamiliarReturnsToItsOwner(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Familiar golem = bound(helper, player, FamiliarType.GOLEM, 0);
        golem.snapTo(player.getX() + 30.0, player.getY() + 5.0, player.getZ());
        Familiars.watch(player);
        helper.assertTrue(golem.distanceTo(player) < 5.0F, "a distant familiar jumps back");
        golem.discard();
        Familiars.watch(player);
        helper.assertTrue(companions(helper, player).size() == 1, "a vanished familiar is called again");
        finish(helper, player);
    }

    public static void familiarsAreSaved(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        bound(helper, player, FamiliarType.WISP, 12);
        bound(helper, player, FamiliarType.GOLEM, 77);
        Tag saved = FamiliarStorage.CODEC.encodeStart(NbtOps.INSTANCE, FamiliarStorage.get(helper.getLevel())).getOrThrow();
        FamiliarStorage.Keeper loaded = FamiliarStorage.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().keeper(player.getUUID());
        helper.assertTrue(loaded.active() == FamiliarType.GOLEM && loaded.isOut(), "the active familiar is saved");
        helper.assertTrue(loaded.bond(FamiliarType.WISP).points() == 12 && loaded.bond(FamiliarType.GOLEM).points() == 77, "points are saved");
        helper.assertTrue(!loaded.isBound(FamiliarType.TOME), "nothing else is bound");
        finish(helper, player);
    }

    private static void arm(GameTestHelper helper, ServerPlayer player, String spell) {
        ItemStack wand = new ItemStack(ModRegistries.APPRENTICE_WAND.get());
        wand.set(ModRegistries.IMBUED_SPELLS.get(), List.of(spell));
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        SpellbookStorage.get(helper.getLevel()).learn(player, spell);
    }

    private static void cast(GameTestHelper helper, ServerPlayer player) {
        player.getMainHandItem().getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
    }
}
