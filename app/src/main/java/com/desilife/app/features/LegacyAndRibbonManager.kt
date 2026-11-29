package com.desilife.app.features

import com.desilife.app.model.GameState
import com.desilife.app.model.GenerationRecord
import com.desilife.app.model.SpecialTalent
import com.desilife.app.model.WillMode
import kotlin.random.Random

object LegacyAndRibbonManager {

    data class LifeSummary(
        val ribbonTitle: String,
        val ribbonDescription: String,
        val eligibleHeirs: List<String>
    )

    @JvmStatic
    fun evaluateLifeEnd(state: GameState, causeOfDeath: String): LifeSummary {
        val (ribbon, desc) = determineRibbon(state)

        state.lineageHistory.add(
            GenerationRecord(
                generationNumber = state.generation,
                fullName = state.fullName,
                livedYears = state.age,
                peakNetWorthInr = state.peakNetWorthInr,
                ribbonEarned = ribbon,
                causeOfDeath = causeOfDeath
            )
        )

        val livingChildren = state.relationships
            .filter { it.role.equals("Child", ignoreCase = true) && it.isAlive }
            .map { "${it.name} (Age ${it.age})" }

        return LifeSummary(ribbon, desc, livingChildren)
    }

    private fun determineRibbon(state: GameState): Pair<String, String> = when {
        state.mafiaRankLevel >= 4 ->
            "Underworld Don" to "Ruled the syndicate from the shadows."
        state.electionsWon >= 2 ->
            "Kingmaker" to "Shaped Indian politics across multiple terms."
        state.peakNetWorthInr >= 100_00_00_000L ->
            "Arabpati" to "Built a ₹100 Crore+ empire."
        state.businessesFounded >= 2 && state.peakNetWorthInr >= 10_00_00_000L ->
            "Unicorn Founder" to "Turned startups into generational wealth."
        state.yearsInGovtService >= 20 && state.crimesCommitted == 0 ->
            "Sarkari Legend" to "Served the nation with an unblemished record."
        state.fame >= 85 ->
            "Superstar" to "Became a household name across the country."
        state.isNri && state.peakNetWorthInr >= 5_00_00_000L ->
            "NRI Dream" to "Built a prosperous life overseas."
        state.prisonYearsServed >= 10 ->
            "Jailbird" to "Spent a decade behind bars."
        state.karma >= 90 && state.crimesCommitted == 0 ->
            "Karmic Saint" to "Lived with rare kindness and integrity."
        state.age >= 95 ->
            "Geriatric" to "Outlived almost everyone around you."
        else ->
            "Aam Aadmi" to "Lived an ordinary, grounded life."
    }

    @JvmStatic
    fun continueAsChild(oldState: GameState, childId: String): GameState? {
        val livingChildren = oldState.relationships.filter {
            it.role.equals("Child", ignoreCase = true) && it.isAlive
        }
        val heir = livingChildren.firstOrNull { it.id == childId } ?: return null

        val estateNet = oldState.bankBalanceInr - oldState.totalDebtInr
        val inheritedAmount = when (oldState.willMode) {
            WillMode.DONATE_TO_CHARITY -> 0L
            WillMode.ALL_TO_CHOSEN_HEIR ->
                if (oldState.chosenHeirId == heir.id) estateNet else 0L
            WillMode.SPLIT_EQUALLY ->
                if (livingChildren.isNotEmpty()) estateNet / livingChildren.size else 0L
        }

        // Inherit partial genetics + carry forward lineage history
        val newState = GameState(
            slotId = oldState.slotId,
            generation = oldState.generation + 1,
            firstName = heir.name,
            lastName = oldState.lastName,
            city = oldState.city,
            country = oldState.country,
            age = heir.age,
            happiness = (oldState.happiness - 20).coerceIn(25, 85),
            health = Random.nextInt(65, 96),
            smarts = ((oldState.smarts * 0.5) + Random.nextInt(25, 55)).toInt().coerceIn(20, 100),
            looks = ((oldState.looks * 0.5) + Random.nextInt(25, 55)).toInt().coerceIn(20, 100),
            karma = Random.nextInt(45, 75),
            talent = if (Random.nextInt(100) < 35) oldState.talent else SpecialTalent.entries.random(),
            bankBalanceInr = inheritedAmount.coerceAtLeast(0L),
            totalDebtInr = if (inheritedAmount < 0L) -inheritedAmount else 0L,
            netWorthInr = inheritedAmount
        )

        newState.lineageHistory.addAll(oldState.lineageHistory)
        newState.yearlyLog.add(
            "Generation ${newState.generation} begins! Inherited ₹${newState.bankBalanceInr} from ${oldState.fullName}."
        )
        newState.clampStats()
        return newState
    }
}
