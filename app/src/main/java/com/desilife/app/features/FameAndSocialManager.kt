package com.desilife.app.features

import com.desilife.app.model.GameState
import com.desilife.app.model.SocialAccount
import com.desilife.app.model.SpecialTalent
import kotlin.math.roundToLong
import kotlin.random.Random

object FameAndSocialManager {

    data class PostOutcome(
        val message: String,
        val followerDelta: Long,
        val earningsInr: Long,
        val wentViral: Boolean
    )

    @JvmStatic
    fun createAccount(state: GameState, platform: String): String {
        if (state.age < 13) return "You must be at least 13 years old to join $platform."
        if (state.socialAccounts.any { it.platform.equals(platform, ignoreCase = true) }) {
            return "You already have a $platform account."
        }
        state.socialAccounts.add(SocialAccount(platform = platform))
        return "Created your $platform account. Time to post!"
    }

    @JvmStatic
    fun publishContent(state: GameState, platform: String, contentType: String): PostOutcome {
        val account = state.socialAccounts.firstOrNull {
            it.platform.equals(platform, ignoreCase = true) && !it.isSuspended
        } ?: return PostOutcome("No active $platform account found.", 0L, 0L, false)

        account.totalPosts++

        val talentBoost = if (state.talent == SpecialTalent.ACTING || state.talent == SpecialTalent.CRICKET) 12 else 0
        val viralThreshold = (92 - (state.looks / 10) - (state.karma / 15) - (talentBoost / 2)).coerceIn(65, 95)
        val roll = Random.nextInt(1, 101)

        // Risk of controversy on edgy posts
        if (contentType.equals("Controversial", ignoreCase = true) && roll < 22) {
            val lost = (account.followers * 0.18).roundToLong().coerceAtLeast(50L)
            account.followers = (account.followers - lost).coerceAtLeast(0L)
            state.karma -= 8
            state.happiness -= 10
            state.clampStats()
            return PostOutcome(
                message = "Your $contentType post triggered backlash on $platform! You lost $lost followers.",
                followerDelta = -lost,
                earningsInr = 0L,
                wentViral = false
            )
        }

        val wentViral = roll >= viralThreshold
        val baseGain = (25L + (account.followers * 0.04).roundToLong() + state.fame * 80L)
        val gained = if (wentViral) {
            (baseGain * Random.nextDouble(4.0, 12.0)).roundToLong()
        } else {
            (baseGain * Random.nextDouble(0.5, 1.8)).roundToLong()
        }

        account.followers += gained
        if (account.followers >= 100_000L && !account.isVerified) {
            account.isVerified = true
        }

        // Ad revenue (YouTube pays higher RPM than short-form platforms)
        val rpmFactor = if (platform.equals("YouTube", ignoreCase = true)) 0.06 else 0.015
        val adEarnings = if (account.followers >= 10_000L) (gained * rpmFactor).roundToLong() else 0L

        state.bankBalanceInr += adEarnings
        if (wentViral) {
            state.fame += Random.nextInt(4, 11)
            state.happiness += 8
        }
        state.clampStats()

        val msg = if (wentViral) {
            "Your $contentType reel went viral on $platform! +$gained followers and ₹$adEarnings earned."
        } else {
            "Posted $contentType content on $platform. +$gained followers."
        }
        return PostOutcome(msg, gained, adEarnings, wentViral)
    }

    @JvmStatic
    fun acceptBrandDeal(state: GameState): String {
        val totalFollowers = state.socialAccounts.filter { !it.isSuspended }.sumOf { it.followers }
        if (totalFollowers < 25_000L && state.fame < 25) {
            return "Brands need at least 25,000 followers or 25% Fame before offering sponsorships."
        }

        val payout = ((totalFollowers * 0.45) + (state.fame * 25_000L)).roundToLong()
            .coerceIn(15_000L, 50_00_000L)

        // Small chance the brand is a shady crypto/betting app
        if (Random.nextInt(100) < 15 && state.karma < 60) {
            state.bankBalanceInr += payout
            state.fame -= 12
            state.karma -= 10
            state.clampStats()
            return "You earned ₹$payout, but fans called you out for promoting a shady app! Fame dropped."
        }

        state.bankBalanceInr += payout
        state.fame += 3
        state.happiness += 5
        state.clampStats()
        return "Signed a brand sponsorship deal for ₹$payout!"
    }

    @JvmStatic
    fun onYearPassed(state: GameState) {
        // Fame naturally decays if you stop making headlines
        if (state.fame > 0) {
            state.fame = (state.fame - Random.nextInt(2, 6)).coerceAtLeast(0)
        }
        // Passive annual ad revenue for verified creators
        val youtube = state.socialAccounts.firstOrNull {
            it.platform.equals("YouTube", ignoreCase = true) && it.followers >= 50_000L && !it.isSuspended
        }
        if (youtube != null) {
            val passive = (youtube.followers * 0.25).roundToLong()
            state.bankBalanceInr += passive
            state.yearlyLog.add("Earned ₹$passive in passive YouTube AdSense revenue.")
        }
        state.clampStats()
    }
}
