package com.desilife.app.engine

import android.app.Activity
import android.app.AlertDialog
import android.content.SharedPreferences
import kotlin.math.roundToLong
import kotlin.random.Random

object FameCreatorManager {

    fun interface FameCallback {
        fun onUpdate(newMoney: Int, newHappiness: Int, eventText: String)
    }

    private val PLATFORMS = arrayOf("Instagram", "YouTube", "X")
    private val CONTENT_TYPES = arrayOf(
        "Stand-up Comedy / Desi Reel",
        "BGMI / Gaming Stream",
        "Cricket Match Breakdown",
        "Podcast / Storytelling Clip",
        "Hot Take (Controversial)"
    )

    @JvmStatic
    fun openCreatorStudio(
        activity: Activity,
        save: SharedPreferences,
        age: Int,
        money: Int,
        happiness: Int,
        callback: FameCallback
    ) {
        if (age < 13) {
            showAlert(activity, "🎬 Fame & Creator Studio", "Creator accounts unlock at age 13.")
            return
        }

        val fame = DesiLifeProfile.getFame(save)
        val ig = save.getLong("kt_followers_Instagram", -1L)
        val yt = save.getLong("kt_followers_YouTube", -1L)
        val x = save.getLong("kt_followers_X", -1L)

        fun fmt(v: Long, unit: String): String {
            if (v < 0L) return "Not joined"
            val verified = if (v >= 100_000L) " ✓" else ""
            return "$v $unit$verified"
        }

        val statusSummary =
            "Fame: $fame%  •  Looks: ${DesiLifeProfile.getLooks(save)}%\n" +
                "Instagram: ${fmt(ig, "followers")}\n" +
                "YouTube: ${fmt(yt, "subs")}\n" +
                "X: ${fmt(x, "followers")}"

        val options = arrayOf(
            "📱 Join Social Platform",
            "🎥 Post Reel / Video / Stream",
            "🤝 Sign ₹ Brand Sponsorship Deal",
            "🎤 Host Live Show / Podcast Tour (40%+ Fame)",
            "📸 PR Shoot & Makeover (₹15,000)"
        )

        AlertDialog.Builder(activity)
            .setTitle("🎬 Fame & Creator Studio")
            .setItems(arrayOf(statusSummary) + options) { _, which ->
                when (which) {
                    1 -> showJoinPlatformDialog(activity, save, money, happiness, callback)
                    2 -> showPostContentDialog(activity, save, money, happiness, callback)
                    3 -> handleBrandDeal(activity, save, money, happiness, callback)
                    4 -> handleLiveShow(activity, save, money, happiness, callback)
                    5 -> handlePrShoot(activity, save, money, happiness, callback)
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showJoinPlatformDialog(
        activity: Activity,
        save: SharedPreferences,
        money: Int,
        happiness: Int,
        callback: FameCallback
    ) {
        AlertDialog.Builder(activity)
            .setTitle("Join a Platform")
            .setItems(PLATFORMS) { _, i ->
                val p = PLATFORMS[i]
                val key = "kt_followers_$p"
                if (save.getLong(key, -1L) >= 0L) {
                    showAlert(activity, "Already Joined", "You already have an active $p account.")
                } else {
                    save.edit().putLong(key, 15L).apply()
                    val msg = "Launched your $p creator account!"
                    callback.onUpdate(money, (happiness + 3).coerceAtMost(100), msg)
                    showAlert(activity, "Account Ready", msg)
                }
            }
            .show()
    }

    private fun showPostContentDialog(
        activity: Activity,
        save: SharedPreferences,
        money: Int,
        happiness: Int,
        callback: FameCallback
    ) {
        val active = PLATFORMS.filter { save.getLong("kt_followers_$it", -1L) >= 0L }.toTypedArray()
        if (active.isEmpty()) {
            showAlert(activity, "No Account", "Join Instagram, YouTube, or X first.")
            return
        }

        AlertDialog.Builder(activity)
            .setTitle("Choose Platform")
            .setItems(active) { _, pIdx ->
                val platform = active[pIdx]
                AlertDialog.Builder(activity)
                    .setTitle("Choose Content Style")
                    .setItems(CONTENT_TYPES) { _, cIdx ->
                        publishPost(activity, save, platform, CONTENT_TYPES[cIdx], money, happiness, callback)
                    }
                    .show()
            }
            .show()
    }

    private fun publishPost(
        activity: Activity,
        save: SharedPreferences,
        platform: String,
        contentType: String,
        money: Int,
        happiness: Int,
        callback: FameCallback
    ) {
        val postsThisYear = save.getInt("kt_posts_this_year", 0)
        if (postsThisYear >= 6) {
            showAlert(activity, "Creator Burnout", "You already posted 6 times this year. Age up to refresh audience reach.")
            return
        }
        save.edit().putInt("kt_posts_this_year", postsThisYear + 1).apply()

        val key = "kt_followers_$platform"
        val currentFollowers = save.getLong(key, 0L)
        val talent = DesiLifeProfile.getTalent(save)
        val looks = DesiLifeProfile.getLooks(save)
        val fame = DesiLifeProfile.getFame(save)
        val karma = DesiLifeProfile.getKarma(save)

        val talentBonus = if (talent == SpecialTalent.ACTING || talent == SpecialTalent.CRICKET) 12 else 0
        val roll = Random.nextInt(1, 101)

        if (contentType.contains("Controversial") && roll <= 26) {
            val lost = (currentFollowers * 0.18).roundToLong().coerceAtLeast(35L)
            val updated = (currentFollowers - lost).coerceAtLeast(0L)
            save.edit().putLong(key, updated).apply()
            DesiLifeProfile.adjustStat(save, "kt_karma", -8)
            val msg = "Your hot take on $platform sparked backlash! Lost $lost followers."
            callback.onUpdate(money, (happiness - 8).coerceAtLeast(0), msg)
            showAlert(activity, "Online Backlash!", msg)
            return
        }

        val viralThreshold = (89 - looks / 10 - karma / 20 - talentBonus / 2).coerceIn(60, 91)
        val wentViral = roll >= viralThreshold
        val baseGain = 45L + (currentFollowers * 0.055).roundToLong() + fame * 140L
        val gained = if (wentViral) {
            (baseGain * Random.nextDouble(4.5, 11.5)).roundToLong()
        } else {
            (baseGain * Random.nextDouble(0.65, 1.85)).roundToLong()
        }

        val newFollowers = currentFollowers + gained
        save.edit().putLong(key, newFollowers).apply()

        val rpm = if (platform == "YouTube") 0.08 else 0.02
        val earned = if (newFollowers >= 10_000L) (gained * rpm).roundToLong().coerceAtMost(5_00_000L).toInt() else 0
        val newMoney = (money.toLong() + earned).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

        if (wentViral) {
            DesiLifeProfile.adjustStat(save, "kt_fame", Random.nextInt(6, 14))
        } else if (newFollowers >= 50_000L) {
            DesiLifeProfile.adjustStat(save, "kt_fame", 2)
        }

        val verifiedNote = if (currentFollowers < 100_000L && newFollowers >= 100_000L) {
            " You earned the Blue Tick Verification badge!"
        } else ""

        val msg = if (wentViral) {
            "🔥 VIRAL! Your $contentType blew up on $platform (+$gained followers, +${DesiLifeProfile.formatInr(earned.toLong())}).$verifiedNote"
        } else {
            "Published $contentType on $platform (+$gained followers${if (earned > 0) ", +${DesiLifeProfile.formatInr(earned.toLong())}" else ""}).$verifiedNote"
        }

        callback.onUpdate(newMoney, (happiness + if (wentViral) 8 else 2).coerceAtMost(100), msg)
        showAlert(activity, if (wentViral) "Viral Hit!" else "Content Posted", msg)
    }

    private fun handleBrandDeal(
        activity: Activity,
        save: SharedPreferences,
        money: Int,
        happiness: Int,
        callback: FameCallback
    ) {
        if (save.getBoolean("kt_brand_deal_this_year", false)) {
            showAlert(activity, "Already Signed", "You already completed a major sponsorship deal this year.")
            return
        }

        val totalFollowers = PLATFORMS.sumOf { save.getLong("kt_followers_$it", 0L).coerceAtLeast(0L) }
        val fame = DesiLifeProfile.getFame(save)

        if (totalFollowers < 20_000L && fame < 20) {
            showAlert(activity, "Not Eligible", "Grow to 20,000 total followers or 20% Fame to unlock ₹ brand deals.")
            return
        }

        val payout = ((totalFollowers * 0.42) + (fame * 28_000L)).roundToLong()
            .coerceIn(15_000L, 45_00_000L).toInt()
        save.edit().putBoolean("kt_brand_deal_this_year", true).apply()

        val newMoney = (money.toLong() + payout).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val msg = if (Random.nextInt(100) < 16 && DesiLifeProfile.getKarma(save) < 55) {
            DesiLifeProfile.adjustStat(save, "kt_fame", -10)
            DesiLifeProfile.adjustStat(save, "kt_karma", -8)
            "Earned ${DesiLifeProfile.formatInr(payout.toLong())} promoting a shady app, but followers called you out!"
        } else {
            DesiLifeProfile.adjustStat(save, "kt_fame", 4)
            "Signed a brand sponsorship deal worth ${DesiLifeProfile.formatInr(payout.toLong())}!"
        }

        callback.onUpdate(newMoney, (happiness + 5).coerceAtMost(100), msg)
        showAlert(activity, "Brand Sponsorship", msg)
    }

    private fun handleLiveShow(
        activity: Activity,
        save: SharedPreferences,
        money: Int,
        happiness: Int,
        callback: FameCallback
    ) {
        val fame = DesiLifeProfile.getFame(save)
        if (fame < 40) {
            showAlert(activity, "More Fame Needed", "Reach at least 40% Fame to sell tickets for a live show tour.")
            return
        }
        if (save.getBoolean("kt_tour_this_year", false)) {
            showAlert(activity, "Tour Complete", "You already toured major Indian cities this year.")
            return
        }
        save.edit().putBoolean("kt_tour_this_year", true).apply()

        val ticketIncome = (fame * 18_000L + Random.nextInt(50_000, 3_50_000))
            .coerceAtMost(30_00_000L).toInt()
        val newMoney = (money.toLong() + ticketIncome).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        DesiLifeProfile.adjustStat(save, "kt_fame", Random.nextInt(4, 9))

        val msg = "Sold out live shows across Bengaluru, Mumbai & Delhi! Earned ${DesiLifeProfile.formatInr(ticketIncome.toLong())}."
        callback.onUpdate(newMoney, (happiness + 9).coerceAtMost(100), msg)
        showAlert(activity, "Sold-Out Tour!", msg)
    }

    private fun handlePrShoot(
        activity: Activity,
        save: SharedPreferences,
        money: Int,
        happiness: Int,
        callback: FameCallback
    ) {
        val cost = 15_000
        if (money < cost) {
            showAlert(activity, "Not Enough Cash", "You need ₹15,000 for a professional PR shoot & styling makeover.")
            return
        }
        DesiLifeProfile.adjustStat(save, "kt_looks", Random.nextInt(4, 10))
        DesiLifeProfile.adjustStat(save, "kt_fame", Random.nextInt(2, 6))
        val msg = "Invested ₹15,000 in a PR photoshoot & grooming makeover. Looks and Fame increased!"
        callback.onUpdate(money - cost, (happiness + 6).coerceAtMost(100), msg)
        showAlert(activity, "Glow Up!", msg)
    }

    @JvmStatic
    fun applyAnnualFameUpdate(save: SharedPreferences, currentMoney: Int): AnnualTickResult {
        save.edit()
            .putInt("kt_posts_this_year", 0)
            .putBoolean("kt_brand_deal_this_year", false)
            .putBoolean("kt_tour_this_year", false)
            .apply()

        val fame = DesiLifeProfile.getFame(save)
        if (fame > 0) {
            DesiLifeProfile.adjustStat(save, "kt_fame", -Random.nextInt(2, 5))
        }

        val ytSubs = save.getLong("kt_followers_YouTube", 0L).coerceAtLeast(0L)
        if (ytSubs >= 25_000L) {
            val adsense = (ytSubs * 0.30).roundToLong().coerceAtMost(25_00_000L).toInt()
            val updatedMoney = (currentMoney.toLong() + adsense).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            return AnnualTickResult(
                updatedMoney,
                "Earned ${DesiLifeProfile.formatInr(adsense.toLong())} in annual YouTube AdSense revenue."
            )
        }
        return AnnualTickResult(currentMoney, null)
    }

    private fun showAlert(activity: Activity, title: String, msg: String) {
        AlertDialog.Builder(activity)
            .setTitle(title)
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show()
    }
}
