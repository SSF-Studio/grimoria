package io.github.santiagosantofimio.grimoria;

import net.minecraft.nbt.CompoundTag;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import io.github.santiagosantofimio.grimoria.item.CoreType;
import io.github.santiagosantofimio.grimoria.item.WandTier;
import io.github.santiagosantofimio.grimoria.school.School;
import io.github.santiagosantofimio.grimoria.spell.Combos;
import io.github.santiagosantofimio.grimoria.spell.Element;
import io.github.santiagosantofimio.grimoria.spell.SpellCaster;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.NbtOps;
import io.github.santiagosantofimio.grimoria.item.MageArmorItem;
import io.github.santiagosantofimio.grimoria.ritual.Rituals;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import io.github.santiagosantofimio.grimoria.entity.WardenSummoning;
import io.github.santiagosantofimio.grimoria.entity.GrimoireWarden;
import io.github.santiagosantofimio.grimoria.block.ManaObeliskBlock;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.item.SpellTomeItem;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class GrimoriaScenarios {

    private GrimoriaScenarios() {
    }

    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 2.0, 1.5)));
        player.setYRot(0.0F);
        player.setXRot(0.0F);
        return player;
    }

    private static ServerPlayer armed(GameTestHelper helper, Item wandItem, String... spells) {
        ServerPlayer player = player(helper);
        ItemStack wand = new ItemStack(wandItem);
        wand.set(ModRegistries.IMBUED_SPELLS.get(), List.of(spells));
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        for (String spell : spells) {
            book.learn(player, spell);
        }
        return player;
    }

    private static void cast(GameTestHelper helper, ServerPlayer player) {
        player.getMainHandItem().getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
    }

    private static double mana(GameTestHelper helper, ServerPlayer player) {
        return ManaStorage.get(helper.getLevel()).poolOf(player).mana();
    }

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
    }

    public static void fireDartDamagesAndIgnitesTarget(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 6));
        float before = zombie.getHealth();
        cast(helper, player);
        helper.assertTrue(zombie.getHealth() < before, "zombie should have been damaged");
        helper.assertTrue(zombie.getRemainingFireTicks() > 0, "zombie should be on fire");
        helper.assertTrue(Math.abs(mana(helper, player) - 88.0) < 0.5, "mana should drop by 12");
        helper.assertTrue(player.getCooldowns().isOnCooldown(new ItemStack(ModRegistries.APPRENTICE_WAND.get())), "wand should be on cooldown");
        helper.succeed();
    }

    public static void castFailsWithoutMana(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 6));
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(ManaPool.DEFAULT_MAX, helper.getLevel().getGameTime());
        float before = zombie.getHealth();
        cast(helper, player);
        helper.assertTrue(zombie.getHealth() == before, "zombie must be untouched without mana");
        helper.assertTrue(!player.getCooldowns().isOnCooldown(new ItemStack(ModRegistries.APPRENTICE_WAND.get())), "no cooldown without a cast");
        helper.succeed();
    }

    public static void castFailsWhenSpellNotLearned(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        SpellbookStorage.get(helper.getLevel()).forget(player, "fire_dart");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 6));
        float before = zombie.getHealth();
        cast(helper, player);
        helper.assertTrue(zombie.getHealth() == before, "unlearned spell must not fire");
        helper.assertTrue(Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "no mana spent");
        helper.succeed();
    }

    public static void emptyWandDoesNothing(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get());
        cast(helper, player);
        helper.assertTrue(Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "no mana spent by an empty wand");
        helper.succeed();
    }

    public static void sneakingCyclesSpell(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart", "remedy");
        ItemStack wand = player.getMainHandItem();
        helper.assertTrue(WandItem.selectedSpell(wand).orElseThrow().id().equals("fire_dart"), "starts on fire dart");
        player.setShiftKeyDown(true);
        cast(helper, player);
        helper.assertTrue(WandItem.selectedSpell(wand).orElseThrow().id().equals("remedy"), "sneak use selects remedy");
        helper.assertTrue(Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "cycling costs no mana");
        helper.succeed();
    }

    public static void remedyHealsAndCharges(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        player.setHealth(6.0F);
        cast(helper, player);
        helper.assertTrue(player.getHealth() > 13.5F && player.getHealth() < 14.5F, "remedy should heal 8");
        helper.assertTrue(Math.abs(mana(helper, player) - 80.0) < 0.5, "remedy costs 20 mana");
        helper.succeed();
    }

    public static void remedyAtFullHealthIsFree(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        cast(helper, player);
        helper.assertTrue(Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "no mana spent at full health");
        helper.assertTrue(!player.getCooldowns().isOnCooldown(new ItemStack(ModRegistries.APPRENTICE_WAND.get())), "no cooldown");
        helper.succeed();
    }

    public static void frostNovaSlowsNearbyMobs(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "frost_nova");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
        cast(helper, player);
        helper.assertTrue(zombie.hasEffect(MobEffects.SLOWNESS), "zombie should be slowed");
        helper.assertTrue(Math.abs(mana(helper, player) - 75.0) < 0.5, "frost nova costs 25 mana");
        helper.succeed();
    }

    public static void gustPushesMobsInFront(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "gust");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
        cast(helper, player);
        helper.assertTrue(zombie.getDeltaMovement().z > 0.5, "zombie should be pushed away");
        helper.succeed();
    }

    public static void aegisGrantsAbsorption(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "aegis");
        cast(helper, player);
        helper.assertTrue(player.hasEffect(MobEffects.ABSORPTION), "player should have absorption");
        helper.assertTrue(Math.abs(mana(helper, player) - 70.0) < 0.5, "aegis costs 30 mana");
        helper.succeed();
    }

    public static void arcaneLeapMovesPlayerForward(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "arcane_leap");
        double before = player.getZ();
        cast(helper, player);
        helper.assertTrue(player.getZ() > before + 3.0, "player should have leapt forward");
        helper.succeed();
    }

    public static void adeptWandIsCheaperThanApprentice(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.ADEPT_WAND.get(), "remedy");
        player.setHealth(6.0F);
        cast(helper, player);
        helper.assertTrue(Math.abs(mana(helper, player) - 83.0) < 0.5, "adept wand reduces remedy cost to 17");
        helper.succeed();
    }

    public static void masteryLevelsUpWithUse(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        helper.assertTrue(book.level(player, "remedy") == 1, "starts at level 1");
        for (int i = 0; i < 25; i++) {
            book.addUse(player, "remedy");
        }
        helper.assertTrue(book.level(player, "remedy") == 2, "25 uses reach level 2");
        player.setHealth(6.0F);
        cast(helper, player);
        helper.assertTrue(Math.abs(mana(helper, player) - 82.0) < 0.5, "level 2 reduces cost by 10 percent");
        helper.succeed();
    }

    private static ItemStack tome(String spell) {
        ItemStack tome = new ItemStack(ModRegistries.SPELL_TOME.get());
        tome.set(ModRegistries.TOME_SPELL.get(), spell);
        return tome;
    }

    public static void altarStudyConsumesTomeAndLearns(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.TOME_SLOT).set(tome("gust"));
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        helper.assertTrue(!book.isLearned(player, "gust"), "not known before studying");
        menu.clickMenuButton(player, AltarMenu.STUDY_BUTTON);
        helper.assertTrue(book.isLearned(player, "gust"), "studying teaches the spell");
        helper.assertTrue(menu.getSlot(AltarMenu.TOME_SLOT).getItem().isEmpty(), "tome is consumed");
        helper.succeed();
    }

    public static void altarImbuesUpToCapacity(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        book.learn(player, "fire_dart");
        book.learn(player, "remedy");
        book.learn(player, "gust");
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.WAND_SLOT).set(new ItemStack(ModRegistries.APPRENTICE_WAND.get()));
        menu.clickMenuButton(player, 1);
        menu.clickMenuButton(player, 4);
        menu.clickMenuButton(player, 5);
        List<String> imbued = WandItem.imbuedSpells(menu.getSlot(AltarMenu.WAND_SLOT).getItem());
        helper.assertTrue(imbued.size() == 2, "apprentice wand holds only 2 spells, got " + imbued.size());
        helper.assertTrue(imbued.contains("fire_dart") && imbued.contains("remedy"), "first two spells imbued");
        helper.succeed();
    }

    public static void altarRefusesUnlearnedSpells(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.WAND_SLOT).set(new ItemStack(ModRegistries.APPRENTICE_WAND.get()));
        menu.clickMenuButton(player, 1);
        helper.assertTrue(WandItem.imbuedSpells(menu.getSlot(AltarMenu.WAND_SLOT).getItem()).isEmpty(), "unlearned spell is not imbued");
        helper.succeed();
    }

    public static void altarStudyImbuesTheWandWaiting(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.TOME_SLOT).set(tome("aegis"));
        menu.getSlot(AltarMenu.WAND_SLOT).set(new ItemStack(ModRegistries.APPRENTICE_WAND.get()));
        menu.clickMenuButton(player, AltarMenu.STUDY_BUTTON);
        ItemStack wand = menu.getSlot(AltarMenu.WAND_SLOT).getItem();
        helper.assertTrue(WandItem.imbuedSpells(wand).equals(List.of("aegis")), "studied spell goes into the wand");
        helper.succeed();
    }

    public static void cycleKeyChangesHeldWandOnly(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart", "remedy");
        helper.assertTrue(WandItem.cycleHeld(player), "held wand cycles");
        helper.assertTrue(WandItem.selectedSpell(player.getMainHandItem()).orElseThrow().id().equals("remedy"), "moved to remedy");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertTrue(!WandItem.cycleHeld(player), "nothing to cycle without a wand");
        helper.succeed();
    }

    public static void everySpellHasATomeRecipe(GameTestHelper helper) {
        for (Spell spell : Spells.ALL) {
            ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, Constants.id("tome_" + spell.id()));
            Optional<RecipeHolder<?>> found = helper.getLevel().getServer().getRecipeManager().byKey(key);
            helper.assertTrue(found.isPresent(), "missing tome recipe for " + spell.id());
            ItemStack result = ((CraftingRecipe) found.orElseThrow().value()).assemble(CraftingInput.EMPTY);
            helper.assertTrue(SpellTomeItem.spellId(result).equals(spell.id()), "tome recipe must carry " + spell.id());
        }
        helper.succeed();
    }

    public static void elixirRestoresMana(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(80.0, helper.getLevel().getGameTime());
        ItemStack elixir = new ItemStack(ModContent.MANA_ELIXIR.get());
        elixir.getItem().finishUsingItem(elixir, helper.getLevel(), player);
        helper.assertTrue(Math.abs(mana(helper, player) - 70.0) < 0.5, "elixir restores 50 mana");
        helper.succeed();
    }

    public static void robesRaiseMaximumMana(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModContent.MAGE_HOOD.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModContent.MAGE_ROBE.get()));
        double max = ManaStorage.get(helper.getLevel()).poolOf(player).max();
        helper.assertTrue(Math.abs(max - 150.0) < 0.5, "two pieces add 50 max mana, got " + max);
        helper.succeed();
    }

    public static void familiarSummonsOnlyOneWisp(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "familiar");
        cast(helper, player);
        player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(player.getMainHandItem()));
        cast(helper, player);
        List<Wisp> wisps = helper.getLevel().getEntitiesOfClass(Wisp.class, player.getBoundingBox().inflate(8.0), wisp -> wisp.isOwnedBy(player.getUUID()));
        helper.assertTrue(wisps.size() == 1, "one familiar per caster, got " + wisps.size());
        helper.assertTrue(Math.abs(mana(helper, player) - 55.0) < 1.0, "only the first cast is paid");
        wisps.forEach(Wisp::discard);
        helper.succeed();
    }

    public static void chainLightningJumpsBetweenMobs(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "chain_lightning");
        Zombie first = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 5));
        Zombie second = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(6, 2, 6));
        float before = second.getHealth();
        cast(helper, player);
        helper.assertTrue(first.getHealth() < first.getMaxHealth(), "aimed zombie is struck");
        helper.assertTrue(second.getHealth() < before, "lightning jumps to the neighbour");
        helper.succeed();
    }

    public static void sealSummonsTheWarden(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper);
        BlockPos altar = new BlockPos(4, 2, 4);
        helper.setBlock(altar, ModRegistries.ARCANE_ALTAR.get());
        ItemStack seal = new ItemStack(ModContent.ARCANE_SEAL.get());
        boolean summoned = WardenSummoning.attempt(helper.getLevel(), player, helper.absolutePos(altar), seal);
        List<GrimoireWarden> wardens = helper.getLevel().getEntitiesOfClass(GrimoireWarden.class, player.getBoundingBox().inflate(16.0));
        wardens.forEach(GrimoireWarden::discard);
        helper.assertTrue(summoned && wardens.size() == 1, "seal wakes one warden");
        helper.succeed();
    }

    public static void obeliskRefillsManaOnce(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        BlockPos pos = new BlockPos(4, 2, 3);
        helper.setBlock(pos, ModContent.MANA_OBELISK.get());
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(90.0, helper.getLevel().getGameTime());
        helper.useBlock(pos, player);
        helper.assertTrue(Math.abs(mana(helper, player) - 85.0) < 0.5, "obelisk restores 75 mana");
        helper.assertTrue(!helper.getBlockState(pos).getValue(ManaObeliskBlock.CHARGED), "obelisk is spent");
        helper.succeed();
    }

    public static void buriedLibraryBuildsHallChestsAndShaft(GameTestHelper helper) {
        BlockPos base = helper.absolutePos(new BlockPos(8, 2, 8));
        BlockPos origin = new BlockPos(base.getX(), 120, base.getZ());
        net.minecraft.world.level.levelgen.feature.Feature<?> feature = ModContent.BURIED_LIBRARY.get();
        ((io.github.santiagosantofimio.grimoria.worldgen.BuriedLibraryFeature) feature).build(helper.getLevel(), helper.getLevel().getRandom(), origin, origin.getY() + 24);
        int bookshelves = 0;
        for (int x = -10; x <= 10; x++) {
            for (int y = 0; y <= 9; y++) {
                for (int z = -10; z <= 10; z++) {
                    if (helper.getLevel().getBlockState(origin.offset(x, y, z)).is(Blocks.BOOKSHELF)) {
                        bookshelves++;
                    }
                }
            }
        }
        helper.assertTrue(bookshelves > 120, "expected many bookshelves, got " + bookshelves);
        helper.assertTrue(helper.getLevel().getBlockState(origin.offset(0, 3, 0)).isAir(), "hall centre must be open");
        helper.assertTrue(helper.getLevel().getBlockState(origin.offset(0, -1, 0)).is(ModContent.CHISELED_ARCANE_BRICKS.get()), "rune circle centre missing");
        helper.assertTrue(helper.getLevel().getBlockState(origin.offset(6, 5, 0)).is(Blocks.LADDER), "shaft ladder missing");
        helper.assertTrue(helper.getLevel().getBlockState(origin.offset(5, 20, 0)).isAir(), "shaft must be open");
        helper.assertTrue(helper.getLevel().getBlockState(origin.offset(5, 24, -3)).is(Blocks.LECTERN), "surface lectern missing");
        for (int[] corner : new int[][]{{-8, -8}, {8, -8}, {-8, 8}, {8, 8}}) {
            BlockPos chest = origin.offset(corner[0], 0, corner[1]);
            helper.assertTrue(helper.getLevel().getBlockState(chest).is(Blocks.CHEST), "chest missing at " + corner[0] + "," + corner[1]);
            CompoundTag data = helper.getLevel().getBlockEntity(chest).saveWithoutMetadata(helper.getLevel().registryAccess());
            helper.assertTrue(data.contains("LootTable"), "chest without loot table at " + corner[0] + "," + corner[1]);
        }
        helper.succeed();
    }

    private static double cooldownWith(GameTestHelper helper, Item relic) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        if (relic != null) {
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(relic));
        }
        return SpellCaster.tryCast(player, helper.getLevel(), Spells.byId("fire_dart").orElseThrow(), WandTier.APPRENTICE, CoreType.NONE);
    }

    public static void quillSpeedsUpCasting(GameTestHelper helper) {
        double plain = cooldownWith(helper, null);
        double quill = cooldownWith(helper, ModContent.ARCHIVIST_QUILL.get());
        helper.assertTrue(plain > 0 && Math.abs(quill - Math.round(plain * 0.9)) <= 1, "quill cuts cooldown by 10 percent: " + plain + " vs " + quill);
        helper.succeed();
    }

    public static void quillIsIgnoredInTheMainHand(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModContent.ARCHIVIST_QUILL.get()));
        helper.assertTrue(!io.github.santiagosantofimio.grimoria.item.Relics.has(player, io.github.santiagosantofimio.grimoria.item.RelicType.QUILL), "relics only work in the off hand");
        helper.succeed();
    }

    public static void bookmarkRefundsManaOnCombo(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModContent.SILVER_BOOKMARK.get()));
        ManaPool pool = ManaStorage.get(helper.getLevel()).poolOf(player);
        pool.trySpend(50.0, helper.getLevel().getGameTime());
        double before = pool.mana();
        Zombie zombie = zombie(helper, 4, 6);
        zombie.setRemainingFireTicks(100);
        Combos.strike(player, helper.getLevel(), zombie, 5.0F, Element.FROST);
        helper.assertTrue(Math.abs(mana(helper, player) - (before + 5.0)) < 0.5, "combo refunds 5 mana, got " + (mana(helper, player) - before));
        Zombie plain = zombie(helper, 5, 6);
        double after = mana(helper, player);
        Combos.strike(player, helper.getLevel(), plain, 5.0F, Element.FROST);
        helper.assertTrue(Math.abs(mana(helper, player) - after) < 0.5, "no refund without a combo");
        helper.succeed();
    }

    public static void inkwellBoostsRegeneration(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        double plain = ManaStorage.get(helper.getLevel()).poolOf(player).regenPerTick();
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModContent.BOTTOMLESS_INKWELL.get()));
        double boosted = ManaStorage.get(helper.getLevel()).poolOf(player).regenPerTick();
        helper.assertTrue(Math.abs(boosted - plain * 1.25) < 0.0001, "inkwell adds 25 percent regen: " + plain + " vs " + boosted);
        helper.succeed();
    }

    public static void lensRevealsComboMarks(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "aegis");
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModContent.LENS_OF_TRUTH.get()));
        Zombie chilled = zombie(helper, 4, 6);
        Zombie plain = zombie(helper, 5, 6);
        Combos.chill(chilled, 200);
        cast(helper, player);
        helper.assertTrue(chilled.hasEffect(MobEffects.GLOWING), "chilled enemy glows");
        helper.assertTrue(!plain.hasEffect(MobEffects.GLOWING), "unmarked enemy does not glow");
        helper.succeed();
    }

    public static void vaultChestHoldsARelic(GameTestHelper helper) {
        for (String table : List.of("chests/buried_library_vault", "chests/relic_pool")) {
            ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, Constants.id(table));
            helper.assertTrue(helper.getLevel().getServer().reloadableRegistries().getLootTable(key) != LootTable.EMPTY, "missing loot table " + table);
        }
        helper.succeed();
    }

    private static void clearSpawnProtection(ServerPlayer player) {
        try {
            java.lang.reflect.Field field = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
            field.setAccessible(true);
            field.setInt(player, 0);
        } catch (NoSuchFieldException exception) {
            markLoaded(player);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static void markLoaded(ServerPlayer player) {
        try {
            java.lang.reflect.Method method = player.connection.getClass().getDeclaredMethod("markClientLoaded");
            method.setAccessible(true);
            method.invoke(player.connection);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public static void inkGolemSlowsWhatItHits(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
        ServerPlayer player = player(helper);
        clearSpawnProtection(player);
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        io.github.santiagosantofimio.grimoria.entity.InkGolem golem = helper.spawnWithNoFreeWill(ModEntities.INK_GOLEM.get(), new BlockPos(4, 2, 3));
        helper.assertTrue(golem.getMaxHealth() == 60.0F, "golem has 60 health");
        golem.doHurtTarget(helper.getLevel(), player);
        helper.assertTrue(player.hasEffect(MobEffects.SLOWNESS), "the golem's hit slows the target");
        helper.assertTrue(player.getHealth() < player.getMaxHealth(), "the golem's hit hurts");
        helper.succeed();
    }

    public static void wanderingTomeFiresSparks(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
        ServerPlayer player = player(helper);
        clearSpawnProtection(player);
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        io.github.santiagosantofimio.grimoria.entity.WanderingTome tome = helper.spawnWithNoFreeWill(ModEntities.WANDERING_TOME.get(), new BlockPos(4, 4, 3));
        helper.assertTrue(tome.getMaxHealth() == 6.0F, "tome has 6 health");
        tome.shoot(helper.getLevel(), player);
        helper.assertTrue(player.getHealth() == player.getMaxHealth() - 2.0F, "a spark deals 2 damage");
        helper.succeed();
    }

    public static void libraryIsGuarded(GameTestHelper helper) {
        BlockPos base = helper.absolutePos(new BlockPos(8, 2, 8));
        BlockPos origin = new BlockPos((base.getX() >> 4 << 4) + 8, 120, (base.getZ() >> 4 << 4) + 8);
        for (net.minecraft.world.entity.Entity stray : helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(origin).inflate(16, 12, 16))) {
            stray.discard();
        }
        net.minecraft.world.level.levelgen.feature.Feature<?> feature = ModContent.BURIED_LIBRARY.get();
        ((io.github.santiagosantofimio.grimoria.worldgen.BuriedLibraryFeature) feature).build(helper.getLevel(), helper.getLevel().getRandom(), origin, origin.getY() + 24);
        net.minecraft.world.phys.AABB room = new net.minecraft.world.phys.AABB(origin).inflate(12, 10, 12);
        long golems = helper.getLevel().getEntitiesOfClass(io.github.santiagosantofimio.grimoria.entity.InkGolem.class, room).size();
        long tomes = helper.getLevel().getEntitiesOfClass(io.github.santiagosantofimio.grimoria.entity.WanderingTome.class, room).size();
        helper.assertTrue(golems == 2, "expected 2 golems, got " + golems);
        helper.assertTrue(tomes == 4, "expected 4 tomes, got " + tomes);
        long bosses = helper.getLevel().getEntitiesOfClass(io.github.santiagosantofimio.grimoria.entity.Archivist.class, room).size();
        helper.assertTrue(bosses == 1, "expected the archivist, got " + bosses);
        helper.succeed();
    }

    private static io.github.santiagosantofimio.grimoria.entity.Archivist archivist(GameTestHelper helper) {
        return helper.spawnWithNoFreeWill(ModEntities.ARCHIVIST.get(), new BlockPos(4, 2, 6));
    }

    public static void archivistSleepsUntilWoken(GameTestHelper helper) {
        io.github.santiagosantofimio.grimoria.entity.Archivist boss = archivist(helper);
        helper.assertTrue(boss.getMaxHealth() == 400.0F, "boss has 400 health");
        helper.assertTrue(!boss.isAwake(), "boss starts asleep");
        float before = boss.getHealth();
        boss.hurt(helper.getLevel().damageSources().magic(), 50.0F);
        helper.assertTrue(boss.getHealth() == before, "a sleeping boss takes no damage");
        boss.wake();
        helper.assertTrue(boss.isAwake(), "wake works");
        helper.succeed();
    }

    public static void archivistBarAppearsOnWaking(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        io.github.santiagosantofimio.grimoria.entity.Archivist boss = archivist(helper);
        boss.startSeenByPlayer(player);
        helper.assertTrue(!boss.showsBarTo(player), "a sleeping boss shows no bar");
        boss.wake();
        helper.assertTrue(boss.showsBarTo(player), "waking shows the bar to players already nearby");
        boss.stopSeenByPlayer(player);
        helper.assertTrue(!boss.showsBarTo(player), "leaving hides the bar");
        helper.succeed();
    }

    public static void archivistShieldFavoursItsSchool(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        io.github.santiagosantofimio.grimoria.entity.Archivist boss = archivist(helper);
        boss.wake();
        boss.setShield(io.github.santiagosantofimio.grimoria.school.School.FIRE);
        float before = boss.getHealth();
        float fire = Combos.strike(player, helper.getLevel(), boss, 10.0F, Element.FIRE);
        helper.assertTrue(near(fire, 10.0), "matching school deals full damage, got " + fire);
        helper.assertTrue(near(before - boss.getHealth(), 10.0), "boss lost 10, lost " + (before - boss.getHealth()));
        boss.invulnerableTime = 0;
        boss.setHealth(boss.getMaxHealth());
        float frost = Combos.strike(player, helper.getLevel(), boss, 10.0F, Element.FROST);
        helper.assertTrue(near(frost, 2.0), "other school deals 20 percent, got " + frost);
        helper.assertTrue(near(boss.getMaxHealth() - boss.getHealth(), 2.0), "boss lost 2");
        boss.invulnerableTime = 0;
        boss.setHealth(boss.getMaxHealth());
        boss.hurt(helper.getLevel().damageSources().indirectMagic(player, player), 10.0F);
        helper.assertTrue(near(boss.getMaxHealth() - boss.getHealth(), 2.0), "non-spell damage deals 20 percent");
        helper.succeed();
    }

    public static void archivistShieldRotates(GameTestHelper helper) {
        io.github.santiagosantofimio.grimoria.entity.Archivist boss = archivist(helper);
        boss.wake();
        boss.setShield(io.github.santiagosantofimio.grimoria.school.School.FIRE);
        helper.assertTrue(boss.rotateShield() == io.github.santiagosantofimio.grimoria.school.School.FROST, "fire then frost");
        helper.assertTrue(boss.rotateShield() == io.github.santiagosantofimio.grimoria.school.School.ARCANE, "frost then arcane");
        helper.assertTrue(boss.rotateShield() == io.github.santiagosantofimio.grimoria.school.School.FIRE, "arcane then fire");
        helper.assertTrue(boss.shieldMultiplier(Element.LIGHTNING) == 0.2 && boss.shieldMultiplier(Element.FIRE) == 1.0, "multipliers follow the shield");
        helper.succeed();
    }

    public static void archivistPhasesFollowHealth(GameTestHelper helper) {
        io.github.santiagosantofimio.grimoria.entity.Archivist boss = archivist(helper);
        helper.assertTrue(boss.phase() == 1, "full health is phase 1");
        boss.setHealth(boss.getMaxHealth() * 0.5F);
        helper.assertTrue(boss.phase() == 2, "half health is phase 2");
        boss.setHealth(boss.getMaxHealth() * 0.2F);
        helper.assertTrue(boss.phase() == 3, "low health is phase 3");
        helper.succeed();
    }

    public static void censorshipSilencesOnlyTheChosenSpell(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart", "remedy");
        io.github.santiagosantofimio.grimoria.spell.Censorship.silence(player, "fire_dart", helper.getLevel().getGameTime() + 160);
        Zombie zombie = zombie(helper, 4, 6);
        cast(helper, player);
        helper.assertTrue(zombie.getHealth() == zombie.getMaxHealth(), "silenced spell does not fire");
        helper.assertTrue(Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "silenced cast costs nothing");
        io.github.santiagosantofimio.grimoria.spell.Censorship.clear();
        helper.succeed();
    }

    public static void lootAndRecipeDataIsLoaded(GameTestHelper helper) {
        for (String table : List.of("entities/wisp", "entities/rogue_mage", "entities/grimoire_warden", "entities/wandering_tome", "entities/ink_golem", "entities/archivist", "chests/ruined_tower", "chests/buried_library", "chests/tome_pool", "blocks/moonbloom_crop")) {
            ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, Constants.id(table));
            helper.assertTrue(helper.getLevel().getServer().reloadableRegistries().getLootTable(key) != LootTable.EMPTY, "missing loot table " + table);
        }
        long recipes = helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
                .filter(holder -> holder.id().identifier().getNamespace().equals(Constants.MOD_ID)).count();
        helper.assertTrue(recipes == 50, "expected 50 recipes, got " + recipes);
        helper.succeed();
    }

    private static final BlockPos ALTAR = new BlockPos(4, 2, 4);
    private static final List<BlockPos> PEDESTALS = List.of(new BlockPos(4, 2, 2), new BlockPos(6, 2, 4), new BlockPos(4, 2, 6), new BlockPos(2, 2, 4));

    private static void circle(GameTestHelper helper, ItemStack... offerings) {
        floor(helper);
        helper.setBlock(ALTAR, ModRegistries.ARCANE_ALTAR.get());
        for (int i = 0; i < PEDESTALS.size(); i++) {
            helper.setBlock(PEDESTALS.get(i), ModContent.ARCANE_PEDESTAL.get());
            if (i < offerings.length) {
                pedestal(helper, i).setItem(offerings[i]);
            }
        }
    }

    private static PedestalBlockEntity pedestal(GameTestHelper helper, int index) {
        return helper.getBlockEntity(PEDESTALS.get(index), PedestalBlockEntity.class);
    }

    private static boolean perform(GameTestHelper helper, ServerPlayer player) {
        return Rituals.attempt(helper.getLevel(), player, helper.absolutePos(ALTAR));
    }

    private static ItemStack of(Item item) {
        return new ItemStack(item);
    }

    public static void crystalCoreLowersCost(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        player.getMainHandItem().set(ModRegistries.WAND_CORE.get(), "crystal");
        player.setHealth(6.0F);
        cast(helper, player);
        helper.assertTrue(Math.abs(mana(helper, player) - 85.0) < 0.5, "crystal core makes remedy cost 15");
        helper.assertTrue(player.getHealth() > 12.8F && player.getHealth() < 13.6F, "crystal core heals 10 percent less");
        helper.succeed();
    }

    public static void altarKeepsTheCoreInTheWand(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.WAND_SLOT).set(of(ModRegistries.APPRENTICE_WAND.get()));
        menu.getSlot(AltarMenu.CORE_SLOT).set(of(ModContent.CRYSTAL_CORE.get()));
        ItemStack wand = menu.getSlot(AltarMenu.WAND_SLOT).getItem();
        helper.assertTrue(WandItem.core(wand) == CoreType.CRYSTAL, "socketed core is stored in the wand");
        menu.getSlot(AltarMenu.WAND_SLOT).set(ItemStack.EMPTY);
        helper.assertTrue(menu.core().isEmpty(), "core leaves with its wand");
        menu.getSlot(AltarMenu.WAND_SLOT).set(wand);
        helper.assertTrue(menu.core().is(ModContent.CRYSTAL_CORE.get()), "core shows again");
        menu.removed(player);
        helper.assertTrue(player.getInventory().countItem(ModContent.CRYSTAL_CORE.get()) == 0, "closing must not duplicate the core");
        helper.assertTrue(player.getInventory().countItem(ModRegistries.APPRENTICE_WAND.get()) == 1, "wand comes back");
        helper.succeed();
    }

    public static void shiftClickingTheWandKeepsOneCore(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.WAND_SLOT).set(of(ModRegistries.APPRENTICE_WAND.get()));
        menu.getSlot(AltarMenu.CORE_SLOT).set(of(ModContent.TIME_CORE.get()));
        menu.quickMoveStack(player, AltarMenu.WAND_SLOT);
        helper.assertTrue(menu.core().isEmpty(), "core slot is cleared");
        helper.assertTrue(player.getInventory().countItem(ModContent.TIME_CORE.get()) == 0, "no loose core");
        boolean kept = player.getInventory().getNonEquipmentItems().stream().anyMatch(stack -> WandItem.core(stack) == CoreType.TIME);
        helper.assertTrue(kept, "wand keeps the core");
        helper.succeed();
    }

    public static void takingTheCoreOutEmptiesTheWand(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        ItemStack wand = of(ModRegistries.APPRENTICE_WAND.get());
        wand.set(ModRegistries.WAND_CORE.get(), "ember");
        menu.getSlot(AltarMenu.WAND_SLOT).set(wand);
        menu.quickMoveStack(player, AltarMenu.CORE_SLOT);
        helper.assertTrue(WandItem.core(wand) == CoreType.NONE, "wand is empty after taking the core");
        helper.assertTrue(player.getInventory().countItem(ModContent.EMBER_CORE.get()) == 1, "player gets the core");
        helper.succeed();
    }

    public static void pedestalHoldsAndReturnsAnItem(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper);
        BlockPos pos = new BlockPos(4, 2, 3);
        helper.setBlock(pos, ModContent.ARCANE_PEDESTAL.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FEATHER, 3));
        helper.useBlock(pos, player);
        PedestalBlockEntity pedestal = helper.getBlockEntity(pos, PedestalBlockEntity.class);
        helper.assertTrue(pedestal.item().is(Items.FEATHER) && pedestal.item().getCount() == 1, "one feather is offered");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(pos, player);
        helper.assertTrue(pedestal.item().isEmpty(), "empty hand takes it back");
        helper.assertTrue(player.getInventory().countItem(Items.FEATHER) >= 1, "feather returns to the player");
        helper.succeed();
    }

    public static void unknownOfferingsDoNothing(GameTestHelper helper) {
        circle(helper, of(Items.DIRT), of(Items.FEATHER));
        ServerPlayer player = player(helper);
        helper.assertTrue(!perform(helper, player), "no ritual matches");
        helper.assertTrue(pedestal(helper, 0).item().is(Items.DIRT), "offering stays");
        helper.succeed();
    }

    public static void weaveRitualUpgradesTheRobe(GameTestHelper helper) {
        circle(helper, of(ModContent.MAGE_ROBE.get()), of(ModContent.ETHER_BLOCK_ITEM.get()), of(ModRegistries.ARCANE_DUST.get()), of(ModContent.WISP_ESSENCE.get()));
        ServerPlayer player = player(helper);
        helper.assertTrue(perform(helper, player), "weaving starts");
        helper.assertTrue(!pedestal(helper, 1).item().isEmpty(), "nothing is consumed at the start");
        helper.runAfterDelay(80, () -> {
            ItemStack robe = pedestal(helper, 0).item();
            helper.assertTrue(MageArmorItem.isUpgraded(robe), "robe is upgraded and stays on its pedestal");
            helper.assertTrue(pedestal(helper, 1).item().isEmpty() && pedestal(helper, 3).item().isEmpty(), "offerings are consumed");
            helper.assertTrue(mana(helper, player) < 40.0, "weaving costs 70 mana");
            player.setItemSlot(EquipmentSlot.CHEST, robe.copy());
            double max = ManaStorage.get(helper.getLevel()).poolOf(player).max();
            helper.assertTrue(Math.abs(max - 140.0) < 0.5, "woven robe adds 40 max mana, got " + max);
            helper.succeed();
        });
    }

    public static void ritualWithoutManaKeepsOfferings(GameTestHelper helper) {
        circle(helper, of(ModContent.MOONBLOOM.get()), of(Items.BONE_BLOCK), of(Items.WHEAT_SEEDS), of(ModRegistries.ARCANE_DUST.get()));
        helper.setBlock(new BlockPos(5, 1, 5), Blocks.FARMLAND);
        helper.setBlock(new BlockPos(5, 2, 5), Blocks.WHEAT);
        ServerPlayer player = player(helper);
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(ManaPool.DEFAULT_MAX, helper.getLevel().getGameTime());
        perform(helper, player);
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(pedestal(helper, 0).item().is(ModContent.MOONBLOOM.get()), "offerings stay without mana");
            helper.succeed();
        });
    }

    public static void harvestRitualGrowsCrops(GameTestHelper helper) {
        circle(helper, of(ModContent.MOONBLOOM.get()), of(Items.BONE_BLOCK), of(Items.WHEAT_SEEDS), of(ModRegistries.ARCANE_DUST.get()));
        BlockPos crop = new BlockPos(5, 2, 5);
        helper.setBlock(crop.below(), Blocks.FARMLAND);
        helper.setBlock(crop, Blocks.WHEAT);
        ServerPlayer player = player(helper);
        perform(helper, player);
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(helper.getBlockState(crop).getValue(CropBlock.AGE) >= 3, "wheat grows three stages");
            helper.assertTrue(pedestal(helper, 0).item().isEmpty(), "offerings are consumed");
            helper.succeed();
        });
    }

    public static void callingRitualBringsWisps(GameTestHelper helper) {
        circle(helper, of(ModRegistries.ARCANE_DUST.get()), of(ModRegistries.ARCANE_DUST.get()), of(ModContent.MOONBLOOM.get()), of(Items.GLOWSTONE_DUST));
        ServerPlayer player = player(helper);
        perform(helper, player);
        helper.runAfterDelay(70, () -> {
            List<Wisp> wisps = helper.getLevel().getEntitiesOfClass(Wisp.class, player.getBoundingBox().inflate(12.0), wisp -> !wisp.isFamiliar());
            int found = wisps.size();
            wisps.forEach(Wisp::discard);
            helper.assertTrue(found >= 3, "three wisps answer, got " + found);
            helper.succeed();
        });
    }

    public static void skyRitualTurnsTheWeather(GameTestHelper helper) {
        circle(helper, of(ModRegistries.ETHER_SHARD.get()), of(ModRegistries.ARCANE_DUST.get()), of(Items.INK_SAC), of(Items.FEATHER));
        ServerPlayer player = player(helper);
        helper.getLevel().getServer().setWeatherParameters(6000, 0, false, false);
        perform(helper, player);
        helper.runAfterDelay(70, () -> {
            boolean raining = helper.getLevel().getWeatherData().isRaining();
            helper.getLevel().getServer().setWeatherParameters(6000, 0, false, false);
            helper.assertTrue(raining, "rain was called");
            helper.succeed();
        });
    }

    public static void dawnRitualSkipsTheNight(GameTestHelper helper) {
        circle(helper, of(ModContent.MOONBLOOM.get()), of(ModRegistries.ETHER_SHARD.get()), of(Items.GLOWSTONE_DUST), of(Items.CLOCK));
        ServerPlayer player = player(helper);
        helper.getLevel().dimensionType().defaultClock().ifPresent(clock ->
                helper.getLevel().getServer().clockManager().setTotalTicks(clock, 18000L));
        perform(helper, player);
        helper.runAfterDelay(70, () -> {
            long time = helper.getLevel().getOverworldClockTime() % 24000L;
            helper.assertTrue(time < 200L, "it is dawn, got " + time);
            helper.succeed();
        });
    }

    private static Zombie zombie(GameTestHelper helper, int x, int z) {
        return helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(x, 2, z));
    }

    private static boolean near(double actual, double expected) {
        return Math.abs(actual - expected) < 0.3;
    }

    public static void emberBurstHitsEveryoneInTheBlast(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "ember_burst");
        Zombie aimed = zombie(helper, 4, 6);
        Zombie beside = zombie(helper, 6, 6);
        Zombie far = zombie(helper, 8, 6);
        cast(helper, player);
        helper.assertTrue(near(aimed.getMaxHealth() - aimed.getHealth(), 5.0), "aimed zombie takes 5");
        helper.assertTrue(near(beside.getMaxHealth() - beside.getHealth(), 5.0), "neighbour takes 5");
        helper.assertTrue(aimed.getRemainingFireTicks() > 0 && beside.getRemainingFireTicks() > 0, "both burn");
        helper.assertTrue(far.getHealth() == far.getMaxHealth(), "distant zombie is untouched");
        helper.assertTrue(near(mana(helper, player), 78.0), "ember burst costs 22");
        helper.succeed();
    }

    public static void emberBurstBlastsASurface(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "ember_burst");
        helper.setBlock(new BlockPos(4, 3, 6), Blocks.STONE);
        Zombie beside = zombie(helper, 5, 6);
        cast(helper, player);
        helper.assertTrue(near(beside.getMaxHealth() - beside.getHealth(), 5.0), "blast at the stone reaches the neighbour");
        helper.assertTrue(helper.getBlockState(new BlockPos(4, 3, 6)).is(Blocks.STONE), "the blast breaks no blocks");
        helper.assertTrue(near(mana(helper, player), 78.0), "ember burst costs 22");
        helper.succeed();
    }

    public static void iceLanceChillsAndSlows(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "ice_lance");
        Zombie zombie = zombie(helper, 4, 6);
        cast(helper, player);
        helper.assertTrue(near(zombie.getMaxHealth() - zombie.getHealth(), 7.0), "ice lance deals 7");
        helper.assertTrue(Combos.isChilled(zombie), "target is chilled");
        helper.assertTrue(zombie.hasEffect(MobEffects.SLOWNESS), "target is slowed");
        helper.assertTrue(near(mana(helper, player), 80.0), "ice lance costs 20");
        helper.succeed();
    }

    public static void arcanePulseHurtsAndRevealsNearbyFoes(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "arcane_pulse");
        Zombie close = zombie(helper, 4, 4);
        Zombie far = zombie(helper, 4, 10);
        cast(helper, player);
        helper.assertTrue(near(close.getMaxHealth() - close.getHealth(), 4.0), "pulse deals 4");
        helper.assertTrue(close.hasEffect(MobEffects.GLOWING), "target glows");
        helper.assertTrue(far.getHealth() == far.getMaxHealth(), "foe outside the radius is untouched");
        helper.assertTrue(near(mana(helper, player), 82.0), "pulse costs 18");
        helper.succeed();
    }

    public static void arcanePulseNeedsFoes(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "arcane_pulse");
        cast(helper, player);
        helper.assertTrue(near(mana(helper, player), ManaPool.DEFAULT_MAX), "no mana spent without foes");
        helper.succeed();
    }

    public static void hexMarkAmplifiesTheNextHit(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "hex_mark");
        Zombie zombie = zombie(helper, 4, 6);
        cast(helper, player);
        helper.assertTrue(Combos.isMarked(zombie), "target is marked");
        helper.assertTrue(zombie.getHealth() == zombie.getMaxHealth(), "the mark itself does no damage");
        helper.assertTrue(near(mana(helper, player), 86.0), "hex mark costs 14");
        float dealt = Combos.strike(player, helper.getLevel(), zombie, 6.0F, Element.ARCANE);
        helper.assertTrue(near(dealt, 8.1), "marked target takes 35 percent more, got " + dealt);
        helper.assertTrue(!Combos.isMarked(zombie), "the mark is consumed");
        helper.succeed();
    }

    public static void conductionBoostsChainLightning(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "chain_lightning");
        Zombie zombie = zombie(helper, 4, 6);
        Combos.chill(zombie, 100);
        cast(helper, player);
        helper.assertTrue(near(zombie.getMaxHealth() - zombie.getHealth(), 9.6), "chilled target takes 60 percent more, got " + (zombie.getMaxHealth() - zombie.getHealth()));
        helper.succeed();
    }

    public static void conductionExtendsTheChain(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "chain_lightning");
        Zombie first = zombie(helper, 4, 3);
        List<Zombie> chain = List.of(zombie(helper, 4, 5), zombie(helper, 5, 5), zombie(helper, 3, 5), zombie(helper, 4, 6), zombie(helper, 5, 6));
        Combos.chill(first, 100);
        cast(helper, player);
        long struck = chain.stream().filter(zombie -> zombie.getHealth() < zombie.getMaxHealth()).count();
        helper.assertTrue(struck == 5, "chilled first target extends the chain by 2: expected 5 more struck, got " + struck);
        helper.succeed();
    }

    public static void fusionMeltsChilledTargets(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        Zombie zombie = zombie(helper, 4, 6);
        Combos.chill(zombie, 100);
        cast(helper, player);
        helper.assertTrue(near(zombie.getMaxHealth() - zombie.getHealth(), 8.4), "fire on a chilled target deals 40 percent more");
        helper.assertTrue(!Combos.isChilled(zombie), "fusion consumes the chill");
        helper.succeed();
    }

    public static void thermalShockPunishesBurningTargets(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        Zombie zombie = zombie(helper, 4, 6);
        zombie.setRemainingFireTicks(100);
        float dealt = Combos.strike(player, helper.getLevel(), zombie, 5.0F, Element.FROST);
        helper.assertTrue(near(dealt, 7.0), "frost on a burning target deals 40 percent more, got " + dealt);
        helper.assertTrue(!zombie.isOnFire(), "the fire goes out");
        helper.succeed();
    }

    public static void shatterBreaksChilledTargets(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "ice_lance");
        Zombie zombie = zombie(helper, 4, 6);
        Combos.chill(zombie, 100);
        cast(helper, player);
        helper.assertTrue(near(zombie.getMaxHealth() - zombie.getHealth(), 9.1), "frost on a chilled target deals 30 percent more");
        helper.assertTrue(Combos.isChilled(zombie), "the lance chills again after shattering");
        helper.succeed();
    }

    public static void detonationConsumesTheMark(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        Zombie zombie = zombie(helper, 4, 6);
        Combos.mark(zombie, 100);
        cast(helper, player);
        helper.assertTrue(near(zombie.getMaxHealth() - zombie.getHealth(), 8.1), "marked target takes 35 percent more");
        helper.assertTrue(!Combos.isMarked(zombie), "the mark is spent");
        helper.succeed();
    }

    public static void combosExpire(GameTestHelper helper) {
        Zombie zombie = zombie(helper, 4, 6);
        Combos.chill(zombie, 10);
        Combos.mark(zombie, 10);
        helper.assertTrue(Combos.isChilled(zombie) && Combos.isMarked(zombie), "active right away");
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(!Combos.isChilled(zombie) && !Combos.isMarked(zombie), "both wear off");
            helper.succeed();
        });
    }

    public static void emblemChoosesSchoolAndIsConsumed(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.getAbilities().instabuild = false;
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModContent.FIRE_EMBLEM.get()));
        cast(helper, player);
        helper.assertTrue(SpellbookStorage.get(helper.getLevel()).school(player) == School.FIRE, "school is fire");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "emblem is consumed");
        helper.succeed();
    }

    public static void emblemOfTheSameSchoolIsKept(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        SpellbookStorage.get(helper.getLevel()).setSchool(player, School.FROST);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModContent.FROST_EMBLEM.get()));
        cast(helper, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "emblem is kept");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModContent.ARCANE_EMBLEM.get()));
        cast(helper, player);
        helper.assertTrue(SpellbookStorage.get(helper.getLevel()).school(player) == School.ARCANE, "another emblem changes the school");
        helper.succeed();
    }

    public static void fireSchoolBoostsFireSpells(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        SpellbookStorage.get(helper.getLevel()).setSchool(player, School.FIRE);
        Zombie zombie = zombie(helper, 4, 6);
        cast(helper, player);
        helper.assertTrue(near(zombie.getMaxHealth() - zombie.getHealth(), 7.2), "fire school adds 20 percent power");
        helper.assertTrue(near(mana(helper, player), 89.2), "fire school cuts the cost by 10 percent");
        helper.succeed();
    }

    public static void schoolsLeaveOtherSpellsAlone(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        SpellbookStorage.get(helper.getLevel()).setSchool(player, School.FIRE);
        player.setHealth(6.0F);
        cast(helper, player);
        helper.assertTrue(near(mana(helper, player), 80.0), "a spell of another school keeps its normal cost");
        helper.assertTrue(player.getHealth() > 13.5F && player.getHealth() < 14.5F, "and its normal power");
        helper.succeed();
    }

    public static void frostSchoolShortensCooldowns(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        book.learn(player, "ice_lance");
        zombie(helper, 4, 6);
        Spell lance = Spells.byId("ice_lance").orElseThrow();
        int plain = SpellCaster.tryCast(player, helper.getLevel(), lance, WandTier.APPRENTICE, CoreType.NONE);
        book.setSchool(player, School.FROST);
        int trained = SpellCaster.tryCast(player, helper.getLevel(), lance, WandTier.APPRENTICE, CoreType.NONE);
        helper.assertTrue(plain == 40, "plain cooldown is 40, got " + plain);
        helper.assertTrue(trained == 34, "frost school cooldown is 34, got " + trained);
        helper.succeed();
    }

    public static void arcaneSchoolRegeneratesFaster(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        double plain = ManaStorage.get(helper.getLevel()).poolOf(player).regenPerTick();
        SpellbookStorage.get(helper.getLevel()).setSchool(player, School.ARCANE);
        double trained = ManaStorage.get(helper.getLevel()).poolOf(player).regenPerTick();
        helper.assertTrue(near(plain, 0.1) && near(trained, 0.12) && trained > plain, "regen goes from " + plain + " to " + trained);
        helper.succeed();
    }

    public static void arcaneSchoolReachesFarther(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "arcane_pulse");
        Zombie edge = zombie(helper, 4, 9);
        SpellbookStorage.get(helper.getLevel()).setSchool(player, School.ARCANE);
        cast(helper, player);
        helper.assertTrue(edge.getHealth() < edge.getMaxHealth(), "arcane school stretches the pulse from 7 to 8.4 blocks");
        helper.succeed();
    }

    public static void schoolCommandChangesSchool(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        helper.getLevel().getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER), "grimoria school @s frost");
        helper.assertTrue(SpellbookStorage.get(helper.getLevel()).school(player) == School.FROST, "command sets frost");
        helper.getLevel().getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER), "grimoria school @s none");
        helper.assertTrue(SpellbookStorage.get(helper.getLevel()).school(player) == School.NONE, "command clears the school");
        helper.succeed();
    }

    public static void schoolIsSaved(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        book.setSchool(player, School.FROST);
        Codec<SpellbookStorage> codec = codec();
        SpellbookStorage restored = codec.parse(NbtOps.INSTANCE, codec.encodeStart(NbtOps.INSTANCE, book).getOrThrow()).getOrThrow();
        boolean found = restored.school(player) == School.FROST;
        helper.assertTrue(found, "the school is written to the save data");
        helper.succeed();
    }

    private static Codec<SpellbookStorage> codec() {
        try {
            java.lang.reflect.Field field = SpellbookStorage.class.getDeclaredField("CODEC");
            field.setAccessible(true);
            return (Codec<SpellbookStorage>) field.get(null);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
