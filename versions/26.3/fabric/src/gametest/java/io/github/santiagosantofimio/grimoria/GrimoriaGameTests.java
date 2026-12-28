package io.github.santiagosantofimio.grimoria;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class GrimoriaGameTests {

    @GameTest
    public void fireDartDamagesAndIgnitesTarget(GameTestHelper helper) {
        GrimoriaScenarios.fireDartDamagesAndIgnitesTarget(helper);
    }

    @GameTest
    public void castFailsWithoutMana(GameTestHelper helper) {
        GrimoriaScenarios.castFailsWithoutMana(helper);
    }

    @GameTest
    public void castFailsWhenSpellNotLearned(GameTestHelper helper) {
        GrimoriaScenarios.castFailsWhenSpellNotLearned(helper);
    }

    @GameTest
    public void emptyWandDoesNothing(GameTestHelper helper) {
        GrimoriaScenarios.emptyWandDoesNothing(helper);
    }

    @GameTest
    public void sneakingCyclesSpell(GameTestHelper helper) {
        GrimoriaScenarios.sneakingCyclesSpell(helper);
    }

    @GameTest
    public void remedyHealsAndCharges(GameTestHelper helper) {
        GrimoriaScenarios.remedyHealsAndCharges(helper);
    }

    @GameTest
    public void remedyAtFullHealthIsFree(GameTestHelper helper) {
        GrimoriaScenarios.remedyAtFullHealthIsFree(helper);
    }

    @GameTest
    public void frostNovaSlowsNearbyMobs(GameTestHelper helper) {
        GrimoriaScenarios.frostNovaSlowsNearbyMobs(helper);
    }

    @GameTest
    public void gustPushesMobsInFront(GameTestHelper helper) {
        GrimoriaScenarios.gustPushesMobsInFront(helper);
    }

    @GameTest
    public void aegisGrantsAbsorption(GameTestHelper helper) {
        GrimoriaScenarios.aegisGrantsAbsorption(helper);
    }

    @GameTest
    public void arcaneLeapMovesPlayerForward(GameTestHelper helper) {
        GrimoriaScenarios.arcaneLeapMovesPlayerForward(helper);
    }

    @GameTest
    public void adeptWandIsCheaperThanApprentice(GameTestHelper helper) {
        GrimoriaScenarios.adeptWandIsCheaperThanApprentice(helper);
    }

    @GameTest
    public void masteryLevelsUpWithUse(GameTestHelper helper) {
        GrimoriaScenarios.masteryLevelsUpWithUse(helper);
    }

    @GameTest
    public void altarStudyConsumesTomeAndLearns(GameTestHelper helper) {
        GrimoriaScenarios.altarStudyConsumesTomeAndLearns(helper);
    }

    @GameTest
    public void altarImbuesUpToCapacity(GameTestHelper helper) {
        GrimoriaScenarios.altarImbuesUpToCapacity(helper);
    }

    @GameTest
    public void altarRefusesUnlearnedSpells(GameTestHelper helper) {
        GrimoriaScenarios.altarRefusesUnlearnedSpells(helper);
    }

    @GameTest
    public void altarStudyImbuesTheWandWaiting(GameTestHelper helper) {
        GrimoriaScenarios.altarStudyImbuesTheWandWaiting(helper);
    }

    @GameTest
    public void cycleKeyChangesHeldWandOnly(GameTestHelper helper) {
        GrimoriaScenarios.cycleKeyChangesHeldWandOnly(helper);
    }

    @GameTest
    public void everySpellHasATomeRecipe(GameTestHelper helper) {
        GrimoriaScenarios.everySpellHasATomeRecipe(helper);
    }

    @GameTest
    public void elixirRestoresMana(GameTestHelper helper) {
        GrimoriaScenarios.elixirRestoresMana(helper);
    }

    @GameTest
    public void robesRaiseMaximumMana(GameTestHelper helper) {
        GrimoriaScenarios.robesRaiseMaximumMana(helper);
    }

    @GameTest
    public void familiarSummonsOnlyOneWisp(GameTestHelper helper) {
        GrimoriaScenarios.familiarSummonsOnlyOneWisp(helper);
    }

    @GameTest
    public void chainLightningJumpsBetweenMobs(GameTestHelper helper) {
        GrimoriaScenarios.chainLightningJumpsBetweenMobs(helper);
    }

    @GameTest
    public void sealSummonsTheWarden(GameTestHelper helper) {
        GrimoriaScenarios.sealSummonsTheWarden(helper);
    }

    @GameTest
    public void obeliskRefillsManaOnce(GameTestHelper helper) {
        GrimoriaScenarios.obeliskRefillsManaOnce(helper);
    }

    @GameTest
    public void buriedLibraryBuildsHallChestsAndShaft(GameTestHelper helper) {
        GrimoriaScenarios.buriedLibraryBuildsHallChestsAndShaft(helper);
    }

    @GameTest
    public void quillSpeedsUpCasting(GameTestHelper helper) {
        GrimoriaScenarios.quillSpeedsUpCasting(helper);
    }

    @GameTest
    public void quillIsIgnoredInTheMainHand(GameTestHelper helper) {
        GrimoriaScenarios.quillIsIgnoredInTheMainHand(helper);
    }

    @GameTest
    public void bookmarkRefundsManaOnCombo(GameTestHelper helper) {
        GrimoriaScenarios.bookmarkRefundsManaOnCombo(helper);
    }

    @GameTest
    public void inkwellBoostsRegeneration(GameTestHelper helper) {
        GrimoriaScenarios.inkwellBoostsRegeneration(helper);
    }

    @GameTest
    public void lensRevealsComboMarks(GameTestHelper helper) {
        GrimoriaScenarios.lensRevealsComboMarks(helper);
    }

    @GameTest
    public void vaultChestHoldsARelic(GameTestHelper helper) {
        GrimoriaScenarios.vaultChestHoldsARelic(helper);
    }

    @GameTest
    public void inkGolemSlowsWhatItHits(GameTestHelper helper) {
        GrimoriaScenarios.inkGolemSlowsWhatItHits(helper);
    }

    @GameTest
    public void wanderingTomeFiresSparks(GameTestHelper helper) {
        GrimoriaScenarios.wanderingTomeFiresSparks(helper);
    }

    @GameTest
    public void libraryIsGuarded(GameTestHelper helper) {
        GrimoriaScenarios.libraryIsGuarded(helper);
    }

    @GameTest
    public void archivistSleepsUntilWoken(GameTestHelper helper) {
        GrimoriaScenarios.archivistSleepsUntilWoken(helper);
    }

    @GameTest
    public void archivistBarAppearsOnWaking(GameTestHelper helper) {
        GrimoriaScenarios.archivistBarAppearsOnWaking(helper);
    }

    @GameTest
    public void archivistShieldFavoursItsSchool(GameTestHelper helper) {
        GrimoriaScenarios.archivistShieldFavoursItsSchool(helper);
    }

    @GameTest
    public void archivistShieldRotates(GameTestHelper helper) {
        GrimoriaScenarios.archivistShieldRotates(helper);
    }

    @GameTest
    public void archivistPhasesFollowHealth(GameTestHelper helper) {
        GrimoriaScenarios.archivistPhasesFollowHealth(helper);
    }

    @GameTest
    public void censorshipSilencesOnlyTheChosenSpell(GameTestHelper helper) {
        GrimoriaScenarios.censorshipSilencesOnlyTheChosenSpell(helper);
    }

    @GameTest
    public void lootAndRecipeDataIsLoaded(GameTestHelper helper) {
        GrimoriaScenarios.lootAndRecipeDataIsLoaded(helper);
    }

    @GameTest
    public void crystalCoreLowersCost(GameTestHelper helper) {
        GrimoriaScenarios.crystalCoreLowersCost(helper);
    }

    @GameTest
    public void altarKeepsTheCoreInTheWand(GameTestHelper helper) {
        GrimoriaScenarios.altarKeepsTheCoreInTheWand(helper);
    }

    @GameTest
    public void shiftClickingTheWandKeepsOneCore(GameTestHelper helper) {
        GrimoriaScenarios.shiftClickingTheWandKeepsOneCore(helper);
    }

    @GameTest
    public void takingTheCoreOutEmptiesTheWand(GameTestHelper helper) {
        GrimoriaScenarios.takingTheCoreOutEmptiesTheWand(helper);
    }

    @GameTest
    public void pedestalHoldsAndReturnsAnItem(GameTestHelper helper) {
        GrimoriaScenarios.pedestalHoldsAndReturnsAnItem(helper);
    }

    @GameTest
    public void unknownOfferingsDoNothing(GameTestHelper helper) {
        GrimoriaScenarios.unknownOfferingsDoNothing(helper);
    }

    @GameTest(maxTicks = 120)
    public void weaveRitualUpgradesTheRobe(GameTestHelper helper) {
        GrimoriaScenarios.weaveRitualUpgradesTheRobe(helper);
    }

    @GameTest(maxTicks = 120)
    public void ritualWithoutManaKeepsOfferings(GameTestHelper helper) {
        GrimoriaScenarios.ritualWithoutManaKeepsOfferings(helper);
    }

    @GameTest(maxTicks = 120)
    public void harvestRitualGrowsCrops(GameTestHelper helper) {
        GrimoriaScenarios.harvestRitualGrowsCrops(helper);
    }

    @GameTest(maxTicks = 120)
    public void callingRitualBringsWisps(GameTestHelper helper) {
        GrimoriaScenarios.callingRitualBringsWisps(helper);
    }

    @GameTest(maxTicks = 120)
    public void skyRitualTurnsTheWeather(GameTestHelper helper) {
        GrimoriaScenarios.skyRitualTurnsTheWeather(helper);
    }

    @GameTest(maxTicks = 120)
    public void dawnRitualSkipsTheNight(GameTestHelper helper) {
        GrimoriaScenarios.dawnRitualSkipsTheNight(helper);
    }

    @GameTest
    public void emberBurstHitsEveryoneInTheBlast(GameTestHelper helper) {
        GrimoriaScenarios.emberBurstHitsEveryoneInTheBlast(helper);
    }

    @GameTest
    public void emberBurstBlastsASurface(GameTestHelper helper) {
        GrimoriaScenarios.emberBurstBlastsASurface(helper);
    }

    @GameTest
    public void iceLanceChillsAndSlows(GameTestHelper helper) {
        GrimoriaScenarios.iceLanceChillsAndSlows(helper);
    }

    @GameTest
    public void arcanePulseHurtsAndRevealsNearbyFoes(GameTestHelper helper) {
        GrimoriaScenarios.arcanePulseHurtsAndRevealsNearbyFoes(helper);
    }

    @GameTest
    public void arcanePulseNeedsFoes(GameTestHelper helper) {
        GrimoriaScenarios.arcanePulseNeedsFoes(helper);
    }

    @GameTest
    public void hexMarkAmplifiesTheNextHit(GameTestHelper helper) {
        GrimoriaScenarios.hexMarkAmplifiesTheNextHit(helper);
    }

    @GameTest
    public void conductionBoostsChainLightning(GameTestHelper helper) {
        GrimoriaScenarios.conductionBoostsChainLightning(helper);
    }

    @GameTest
    public void conductionExtendsTheChain(GameTestHelper helper) {
        GrimoriaScenarios.conductionExtendsTheChain(helper);
    }

    @GameTest
    public void fusionMeltsChilledTargets(GameTestHelper helper) {
        GrimoriaScenarios.fusionMeltsChilledTargets(helper);
    }

    @GameTest
    public void thermalShockPunishesBurningTargets(GameTestHelper helper) {
        GrimoriaScenarios.thermalShockPunishesBurningTargets(helper);
    }

    @GameTest
    public void shatterBreaksChilledTargets(GameTestHelper helper) {
        GrimoriaScenarios.shatterBreaksChilledTargets(helper);
    }

    @GameTest
    public void detonationConsumesTheMark(GameTestHelper helper) {
        GrimoriaScenarios.detonationConsumesTheMark(helper);
    }

    @GameTest
    public void combosExpire(GameTestHelper helper) {
        GrimoriaScenarios.combosExpire(helper);
    }

    @GameTest
    public void emblemChoosesSchoolAndIsConsumed(GameTestHelper helper) {
        GrimoriaScenarios.emblemChoosesSchoolAndIsConsumed(helper);
    }

    @GameTest
    public void emblemOfTheSameSchoolIsKept(GameTestHelper helper) {
        GrimoriaScenarios.emblemOfTheSameSchoolIsKept(helper);
    }

    @GameTest
    public void fireSchoolBoostsFireSpells(GameTestHelper helper) {
        GrimoriaScenarios.fireSchoolBoostsFireSpells(helper);
    }

    @GameTest
    public void schoolsLeaveOtherSpellsAlone(GameTestHelper helper) {
        GrimoriaScenarios.schoolsLeaveOtherSpellsAlone(helper);
    }

    @GameTest
    public void frostSchoolShortensCooldowns(GameTestHelper helper) {
        GrimoriaScenarios.frostSchoolShortensCooldowns(helper);
    }

    @GameTest
    public void arcaneSchoolRegeneratesFaster(GameTestHelper helper) {
        GrimoriaScenarios.arcaneSchoolRegeneratesFaster(helper);
    }

    @GameTest
    public void arcaneSchoolReachesFarther(GameTestHelper helper) {
        GrimoriaScenarios.arcaneSchoolReachesFarther(helper);
    }

    @GameTest
    public void schoolCommandChangesSchool(GameTestHelper helper) {
        GrimoriaScenarios.schoolCommandChangesSchool(helper);
    }

    @GameTest
    public void schoolIsSaved(GameTestHelper helper) {
        GrimoriaScenarios.schoolIsSaved(helper);
    }

    @GameTest(maxTicks = 200)
    public void ritualBindsTheWisp(GameTestHelper helper) {
        FamiliarScenarios.ritualBindsTheWisp(helper);
    }

    @GameTest(maxTicks = 200)
    public void ritualBindsTheTome(GameTestHelper helper) {
        FamiliarScenarios.ritualBindsTheTome(helper);
    }

    @GameTest(maxTicks = 200)
    public void ritualBindsTheGolem(GameTestHelper helper) {
        FamiliarScenarios.ritualBindsTheGolem(helper);
    }

    @GameTest
    public void onlyOneFamiliarWalksAtOnce(GameTestHelper helper) {
        FamiliarScenarios.onlyOneFamiliarWalksAtOnce(helper);
    }

    @GameTest
    public void stowedFamiliarKeepsItsWounds(GameTestHelper helper) {
        FamiliarScenarios.stowedFamiliarKeepsItsWounds(helper);
    }

    @GameTest(maxTicks = 120)
    public void wispFamiliarStrikesOnlyMonsters(GameTestHelper helper) {
        FamiliarScenarios.wispFamiliarStrikesOnlyMonsters(helper);
    }

    @GameTest(maxTicks = 120)
    public void masterWispMarksItsTarget(GameTestHelper helper) {
        FamiliarScenarios.masterWispMarksItsTarget(helper);
    }

    @GameTest
    public void tomeFamiliarAddsToTheInkwell(GameTestHelper helper) {
        FamiliarScenarios.tomeFamiliarAddsToTheInkwell(helper);
    }

    @GameTest
    public void masterTomeHalvesOneSpell(GameTestHelper helper) {
        FamiliarScenarios.masterTomeHalvesOneSpell(helper);
    }

    @GameTest(maxTicks = 120)
    public void golemFamiliarDrawsAndSlowsEnemies(GameTestHelper helper) {
        FamiliarScenarios.golemFamiliarDrawsAndSlowsEnemies(helper);
    }

    @GameTest(maxTicks = 120)
    public void golemKillsCountOnce(GameTestHelper helper) {
        FamiliarScenarios.golemKillsCountOnce(helper);
    }

    @GameTest
    public void masterGolemSharesYourDamage(GameTestHelper helper) {
        FamiliarScenarios.masterGolemSharesYourDamage(helper);
    }

    @GameTest
    public void killsRaiseTheFamiliar(GameTestHelper helper) {
        FamiliarScenarios.killsRaiseTheFamiliar(helper);
    }

    @GameTest
    public void fallenFamiliarComesBack(GameTestHelper helper) {
        FamiliarScenarios.fallenFamiliarComesBack(helper);
    }

    @GameTest
    public void familiarIsSafeFromPlayersAndFalls(GameTestHelper helper) {
        FamiliarScenarios.familiarIsSafeFromPlayersAndFalls(helper);
    }

    @GameTest
    public void familiarSpellSpursTheBoundOne(GameTestHelper helper) {
        FamiliarScenarios.familiarSpellSpursTheBoundOne(helper);
    }

    @GameTest
    public void lostFamiliarReturnsToItsOwner(GameTestHelper helper) {
        FamiliarScenarios.lostFamiliarReturnsToItsOwner(helper);
    }

    @GameTest
    public void familiarsAreSaved(GameTestHelper helper) {
        FamiliarScenarios.familiarsAreSaved(helper);
    }
}
