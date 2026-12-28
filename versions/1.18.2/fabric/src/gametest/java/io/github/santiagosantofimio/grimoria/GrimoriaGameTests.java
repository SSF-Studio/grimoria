package io.github.santiagosantofimio.grimoria;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class GrimoriaGameTests implements FabricGameTest {

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void fireDartDamagesAndIgnitesTarget(GameTestHelper helper) {
        GrimoriaScenarios.fireDartDamagesAndIgnitesTarget(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void castFailsWithoutMana(GameTestHelper helper) {
        GrimoriaScenarios.castFailsWithoutMana(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void castFailsWhenSpellNotLearned(GameTestHelper helper) {
        GrimoriaScenarios.castFailsWhenSpellNotLearned(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void emptyWandDoesNothing(GameTestHelper helper) {
        GrimoriaScenarios.emptyWandDoesNothing(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void sneakingCyclesSpell(GameTestHelper helper) {
        GrimoriaScenarios.sneakingCyclesSpell(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void remedyHealsAndCharges(GameTestHelper helper) {
        GrimoriaScenarios.remedyHealsAndCharges(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void remedyAtFullHealthIsFree(GameTestHelper helper) {
        GrimoriaScenarios.remedyAtFullHealthIsFree(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void frostNovaSlowsNearbyMobs(GameTestHelper helper) {
        GrimoriaScenarios.frostNovaSlowsNearbyMobs(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void gustPushesMobsInFront(GameTestHelper helper) {
        GrimoriaScenarios.gustPushesMobsInFront(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void aegisGrantsAbsorption(GameTestHelper helper) {
        GrimoriaScenarios.aegisGrantsAbsorption(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void arcaneLeapMovesPlayerForward(GameTestHelper helper) {
        GrimoriaScenarios.arcaneLeapMovesPlayerForward(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void adeptWandIsCheaperThanApprentice(GameTestHelper helper) {
        GrimoriaScenarios.adeptWandIsCheaperThanApprentice(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void masteryLevelsUpWithUse(GameTestHelper helper) {
        GrimoriaScenarios.masteryLevelsUpWithUse(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void altarStudyConsumesTomeAndLearns(GameTestHelper helper) {
        GrimoriaScenarios.altarStudyConsumesTomeAndLearns(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void altarImbuesUpToCapacity(GameTestHelper helper) {
        GrimoriaScenarios.altarImbuesUpToCapacity(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void altarRefusesUnlearnedSpells(GameTestHelper helper) {
        GrimoriaScenarios.altarRefusesUnlearnedSpells(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void altarStudyImbuesTheWandWaiting(GameTestHelper helper) {
        GrimoriaScenarios.altarStudyImbuesTheWandWaiting(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void cycleKeyChangesHeldWandOnly(GameTestHelper helper) {
        GrimoriaScenarios.cycleKeyChangesHeldWandOnly(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void everySpellHasATomeRecipe(GameTestHelper helper) {
        GrimoriaScenarios.everySpellHasATomeRecipe(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void elixirRestoresMana(GameTestHelper helper) {
        GrimoriaScenarios.elixirRestoresMana(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void robesRaiseMaximumMana(GameTestHelper helper) {
        GrimoriaScenarios.robesRaiseMaximumMana(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void familiarSummonsOnlyOneWisp(GameTestHelper helper) {
        GrimoriaScenarios.familiarSummonsOnlyOneWisp(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void chainLightningJumpsBetweenMobs(GameTestHelper helper) {
        GrimoriaScenarios.chainLightningJumpsBetweenMobs(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void sealSummonsTheWarden(GameTestHelper helper) {
        GrimoriaScenarios.sealSummonsTheWarden(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void obeliskRefillsManaOnce(GameTestHelper helper) {
        GrimoriaScenarios.obeliskRefillsManaOnce(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void buriedLibraryBuildsHallChestsAndShaft(GameTestHelper helper) {
        GrimoriaScenarios.buriedLibraryBuildsHallChestsAndShaft(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void quillSpeedsUpCasting(GameTestHelper helper) {
        GrimoriaScenarios.quillSpeedsUpCasting(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void quillIsIgnoredInTheMainHand(GameTestHelper helper) {
        GrimoriaScenarios.quillIsIgnoredInTheMainHand(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void bookmarkRefundsManaOnCombo(GameTestHelper helper) {
        GrimoriaScenarios.bookmarkRefundsManaOnCombo(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void inkwellBoostsRegeneration(GameTestHelper helper) {
        GrimoriaScenarios.inkwellBoostsRegeneration(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void lensRevealsComboMarks(GameTestHelper helper) {
        GrimoriaScenarios.lensRevealsComboMarks(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void vaultChestHoldsARelic(GameTestHelper helper) {
        GrimoriaScenarios.vaultChestHoldsARelic(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void inkGolemSlowsWhatItHits(GameTestHelper helper) {
        GrimoriaScenarios.inkGolemSlowsWhatItHits(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void wanderingTomeFiresSparks(GameTestHelper helper) {
        GrimoriaScenarios.wanderingTomeFiresSparks(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void libraryIsGuarded(GameTestHelper helper) {
        GrimoriaScenarios.libraryIsGuarded(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void archivistSleepsUntilWoken(GameTestHelper helper) {
        GrimoriaScenarios.archivistSleepsUntilWoken(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void archivistBarAppearsOnWaking(GameTestHelper helper) {
        GrimoriaScenarios.archivistBarAppearsOnWaking(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void archivistShieldFavoursItsSchool(GameTestHelper helper) {
        GrimoriaScenarios.archivistShieldFavoursItsSchool(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void archivistShieldRotates(GameTestHelper helper) {
        GrimoriaScenarios.archivistShieldRotates(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void archivistPhasesFollowHealth(GameTestHelper helper) {
        GrimoriaScenarios.archivistPhasesFollowHealth(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void censorshipSilencesOnlyTheChosenSpell(GameTestHelper helper) {
        GrimoriaScenarios.censorshipSilencesOnlyTheChosenSpell(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void lootAndRecipeDataIsLoaded(GameTestHelper helper) {
        GrimoriaScenarios.lootAndRecipeDataIsLoaded(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void crystalCoreLowersCost(GameTestHelper helper) {
        GrimoriaScenarios.crystalCoreLowersCost(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void altarKeepsTheCoreInTheWand(GameTestHelper helper) {
        GrimoriaScenarios.altarKeepsTheCoreInTheWand(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void shiftClickingTheWandKeepsOneCore(GameTestHelper helper) {
        GrimoriaScenarios.shiftClickingTheWandKeepsOneCore(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void takingTheCoreOutEmptiesTheWand(GameTestHelper helper) {
        GrimoriaScenarios.takingTheCoreOutEmptiesTheWand(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void pedestalHoldsAndReturnsAnItem(GameTestHelper helper) {
        GrimoriaScenarios.pedestalHoldsAndReturnsAnItem(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void unknownOfferingsDoNothing(GameTestHelper helper) {
        GrimoriaScenarios.unknownOfferingsDoNothing(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void weaveRitualUpgradesTheRobe(GameTestHelper helper) {
        GrimoriaScenarios.weaveRitualUpgradesTheRobe(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void ritualWithoutManaKeepsOfferings(GameTestHelper helper) {
        GrimoriaScenarios.ritualWithoutManaKeepsOfferings(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void harvestRitualGrowsCrops(GameTestHelper helper) {
        GrimoriaScenarios.harvestRitualGrowsCrops(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void callingRitualBringsWisps(GameTestHelper helper) {
        GrimoriaScenarios.callingRitualBringsWisps(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void skyRitualTurnsTheWeather(GameTestHelper helper) {
        GrimoriaScenarios.skyRitualTurnsTheWeather(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void dawnRitualSkipsTheNight(GameTestHelper helper) {
        GrimoriaScenarios.dawnRitualSkipsTheNight(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void emberBurstHitsEveryoneInTheBlast(GameTestHelper helper) {
        GrimoriaScenarios.emberBurstHitsEveryoneInTheBlast(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void emberBurstBlastsASurface(GameTestHelper helper) {
        GrimoriaScenarios.emberBurstBlastsASurface(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void iceLanceChillsAndSlows(GameTestHelper helper) {
        GrimoriaScenarios.iceLanceChillsAndSlows(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void arcanePulseHurtsAndRevealsNearbyFoes(GameTestHelper helper) {
        GrimoriaScenarios.arcanePulseHurtsAndRevealsNearbyFoes(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void arcanePulseNeedsFoes(GameTestHelper helper) {
        GrimoriaScenarios.arcanePulseNeedsFoes(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void hexMarkAmplifiesTheNextHit(GameTestHelper helper) {
        GrimoriaScenarios.hexMarkAmplifiesTheNextHit(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void conductionBoostsChainLightning(GameTestHelper helper) {
        GrimoriaScenarios.conductionBoostsChainLightning(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void conductionExtendsTheChain(GameTestHelper helper) {
        GrimoriaScenarios.conductionExtendsTheChain(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void fusionMeltsChilledTargets(GameTestHelper helper) {
        GrimoriaScenarios.fusionMeltsChilledTargets(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void thermalShockPunishesBurningTargets(GameTestHelper helper) {
        GrimoriaScenarios.thermalShockPunishesBurningTargets(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void shatterBreaksChilledTargets(GameTestHelper helper) {
        GrimoriaScenarios.shatterBreaksChilledTargets(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void detonationConsumesTheMark(GameTestHelper helper) {
        GrimoriaScenarios.detonationConsumesTheMark(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void combosExpire(GameTestHelper helper) {
        GrimoriaScenarios.combosExpire(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void emblemChoosesSchoolAndIsConsumed(GameTestHelper helper) {
        GrimoriaScenarios.emblemChoosesSchoolAndIsConsumed(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void emblemOfTheSameSchoolIsKept(GameTestHelper helper) {
        GrimoriaScenarios.emblemOfTheSameSchoolIsKept(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void fireSchoolBoostsFireSpells(GameTestHelper helper) {
        GrimoriaScenarios.fireSchoolBoostsFireSpells(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void schoolsLeaveOtherSpellsAlone(GameTestHelper helper) {
        GrimoriaScenarios.schoolsLeaveOtherSpellsAlone(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void frostSchoolShortensCooldowns(GameTestHelper helper) {
        GrimoriaScenarios.frostSchoolShortensCooldowns(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void arcaneSchoolRegeneratesFaster(GameTestHelper helper) {
        GrimoriaScenarios.arcaneSchoolRegeneratesFaster(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void arcaneSchoolReachesFarther(GameTestHelper helper) {
        GrimoriaScenarios.arcaneSchoolReachesFarther(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void schoolCommandChangesSchool(GameTestHelper helper) {
        GrimoriaScenarios.schoolCommandChangesSchool(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void schoolIsSaved(GameTestHelper helper) {
        GrimoriaScenarios.schoolIsSaved(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars", timeoutTicks = 200)
    public static void ritualBindsTheWisp(GameTestHelper helper) {
        FamiliarScenarios.ritualBindsTheWisp(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars", timeoutTicks = 200)
    public static void ritualBindsTheTome(GameTestHelper helper) {
        FamiliarScenarios.ritualBindsTheTome(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars", timeoutTicks = 200)
    public static void ritualBindsTheGolem(GameTestHelper helper) {
        FamiliarScenarios.ritualBindsTheGolem(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void onlyOneFamiliarWalksAtOnce(GameTestHelper helper) {
        FamiliarScenarios.onlyOneFamiliarWalksAtOnce(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void stowedFamiliarKeepsItsWounds(GameTestHelper helper) {
        FamiliarScenarios.stowedFamiliarKeepsItsWounds(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiar_wisp")
    public static void wispFamiliarStrikesOnlyMonsters(GameTestHelper helper) {
        FamiliarScenarios.wispFamiliarStrikesOnlyMonsters(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiar_marks")
    public static void masterWispMarksItsTarget(GameTestHelper helper) {
        FamiliarScenarios.masterWispMarksItsTarget(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void tomeFamiliarAddsToTheInkwell(GameTestHelper helper) {
        FamiliarScenarios.tomeFamiliarAddsToTheInkwell(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void masterTomeHalvesOneSpell(GameTestHelper helper) {
        FamiliarScenarios.masterTomeHalvesOneSpell(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiar_golem")
    public static void golemFamiliarDrawsAndSlowsEnemies(GameTestHelper helper) {
        FamiliarScenarios.golemFamiliarDrawsAndSlowsEnemies(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiar_kills")
    public static void golemKillsCountOnce(GameTestHelper helper) {
        FamiliarScenarios.golemKillsCountOnce(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void masterGolemSharesYourDamage(GameTestHelper helper) {
        FamiliarScenarios.masterGolemSharesYourDamage(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void killsRaiseTheFamiliar(GameTestHelper helper) {
        FamiliarScenarios.killsRaiseTheFamiliar(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void fallenFamiliarComesBack(GameTestHelper helper) {
        FamiliarScenarios.fallenFamiliarComesBack(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void familiarIsSafeFromPlayersAndFalls(GameTestHelper helper) {
        FamiliarScenarios.familiarIsSafeFromPlayersAndFalls(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void familiarSpellSpursTheBoundOne(GameTestHelper helper) {
        FamiliarScenarios.familiarSpellSpursTheBoundOne(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void lostFamiliarReturnsToItsOwner(GameTestHelper helper) {
        FamiliarScenarios.lostFamiliarReturnsToItsOwner(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "familiars")
    public static void familiarsAreSaved(GameTestHelper helper) {
        FamiliarScenarios.familiarsAreSaved(helper);
    }
}
