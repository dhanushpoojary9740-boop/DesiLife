package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.random.Random

object DesiRoyalDynasty {

    private data class RoyalHouse(
        val id: String,
        val emoji: String,
        val houseName: String,
        val palaceName: String,
        val baseTrustInr: Long,
        val annualGrantInr: Int
    )

    private val HOUSES = listOf(
        RoyalHouse("mysuru", "🐘", "Royal House of Mysuru", "Amba Vilas Heritage Wing", 6_50_00_000L, 28_00_000),
        RoyalHouse("jaipur", "🏰", "Kachwaha House of Jaipur", "City Palace Chandra Mahal", 8_00_00_000L, 35_00_000),
        RoyalHouse("udaipur", "🌅", "Mewar Dynasty of Udaipur", "Lake Pichola Jagmandir Suite", 9_50_00_000L, 42_00_000),
        RoyalHouse("patiala", "👑", "Phulkian House of Patiala", "Qila Mubarak Royal Fort", 5_50_00_000L, 24_00_000)
    )

    fun hasRoyalTitle(save: SharedPreferences): Boolean =
        !(save.getString("kt_roy_house_id", "") ?: "").isEmpty()

    private fun getActiveHouse(save: SharedPreferences): RoyalHouse? {
        val id = save.getString("kt_roy_house_id", "") ?: ""
        return HOUSES.firstOrNull { it.id == id }
    }

    fun getHouseName(save: SharedPreferences): String =
        getActiveHouse(save)?.houseName ?: ""

    fun getRoyalTitle(save: SharedPreferences, gender: String): String {
        val h = getActiveHouse(save) ?: return "Citizen"
        val isFem = gender.equals("Female", ignoreCase = true)
        val tier = getRoyalTier(save)
        val prefix = when {
            tier >= 2 && isFem -> "👑 Maharani"
            tier >= 2 -> "👑 Maharaja"
            isFem -> "👸 Rajkumari"
            else -> "🤴 Rajkumar"
        }
        return "$prefix of ${h.houseName.substringAfterLast(" ")}"
    }

    fun getRoyalTier(save: SharedPreferences): Int =
        save.getInt("kt_roy_tier", 1).coerceIn(1, 2) // 1=Prince/Princess, 2=Maharaja/Maharani

    fun getPublicRespect(save: SharedPreferences): Int =
        save.getInt("kt_roy_respect", 72).coerceIn(0, 100)

    fun getPalaceLevel(save: SharedPreferences): Int =
        save.getInt("kt_roy_palace_lv", 1).coerceIn(1, 5)

    fun getRoyalTrustValuationInr(save: SharedPreferences): Long {
        val h = getActiveHouse(save) ?: return 0L
        return h.baseTrustInr + (getPalaceLevel(save) - 1) * 1_80_00_000L
    }

    fun getSummary(save: SharedPreferences, gender: String): String {
        if (!hasRoyalTitle(save)) return "Claim Princely Ancestry, hold Royal Durbar & restore Heritage Palaces!"
        return "${getRoyalTitle(save, gender)} • Respect ${getPublicRespect(save)}% • Palace Lv ${getPalaceLevel(save)}/5"
    }

    fun openRoyalDynastyHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Royal Princely Durbar")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "👑 Royal Princely Houses", "Royal ancestry verification & coronation unlock at age 18!")
            return
        }

        val save = engine.save
        if (!hasRoyalTitle(save)) {
            val choices = HOUSES.map { h ->
                DesiDialogChoice(
                    h.emoji,
                    "Verify Ancestry: ${h.houseName}",
                    "Archive & legal fee: ₹2,50,000 • Trust Value: ${DesiLifeProfile.formatInr(h.baseTrustInr)} • Grant: ${DesiLifeProfile.formatInr(h.annualGrantInr.toLong())}/yr"
                ) {
                    if (engine.money < 2_50_000) {
                        DesiSoundFX.alert()
                        DesiTheme.showInfoSheet(activity, "Archive Fee Needed", "Genealogy verification & royal trust registration requires ₹2,50,000 cash.")
                    } else {
                        save.edit()
                            .putString("kt_roy_house_id", h.id)
                            .putInt("kt_roy_tier", 1)
                            .putInt("kt_roy_respect", 74)
                            .putInt("kt_roy_palace_lv", 1)
                            .apply()
                        DesiWorldSync.pushBreakingHeadline(
                            save,
                            "👑 ROYAL ARCHIVES: ${engine.playerName.uppercase()} RECOGNIZED AS ${getRoyalTitle(save, engine.gender).uppercase()}!"
                        )
                        engine.applyDelta(
                            cashDelta = -2_50_000,
                            fameDelta = 16,
                            looksDelta = 4,
                            happinessDelta = 15,
                            logText = "👑 Verified royal lineage with ${h.houseName}! Crowned ${getRoyalTitle(save, engine.gender)}!",
                            celebrate = "ROYAL LINEAGE VERIFIED!"
                        )
                        onShellSync()
                        openRoyalDynastyHub(activity, engine, onShellSync)
                    }
                }
            }
            DesiTheme.showChoiceSheet(
                activity,
                "👑 INDIAN PRINCELY HOUSES & HERITAGE",
                "Verify your royal genealogy to inherit a Heritage Palace Trust & annual Privy Purse!",
                choices
            )
            return
        }

        val house = getActiveHouse(save)!!
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "👑 ${house.houseName.uppercase()}",
            subtitleProvider = {
                "${getRoyalTitle(save, engine.gender)} • ${house.palaceName} (Lv ${getPalaceLevel(save)}/5)"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("🙏 Respect", "${getPublicRespect(save)}%", DesiTheme.GOLD),
                    DesiLiveStatPill("🏰 Trust", DesiLifeProfile.formatInr(getRoyalTrustValuationInr(save)), DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("💰 Grant/yr", DesiLifeProfile.formatInr(house.annualGrantInr.toLong()), DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val tier = getRoyalTier(save)
                val respect = getPublicRespect(save)
                val palaceLv = getPalaceLevel(save)
                val durbarYr = save.getInt("kt_roy_durbar_yr", 0)
                val list = mutableListOf<DesiLiveHubAction>()

                // 1. Hold Public Jan-Durbar & Heritage Grant
                list.add(
                    DesiLiveHubAction(
                        "🪔",
                        "Hold Public Jan-Durbar & Patronage (₹75,000)",
                        if (durbarYr >= 2) "⏳ Already held 2 royal durbars this year — age up!"
                        else "Public Respect +12%, Karma +12%, Fame +5%!"
                    ) {
                        when {
                            durbarYr >= 2 -> {
                                DesiSoundFX.alert()
                                "⏳ Already held 2 Public Durbars this year. Age up!"
                            }
                            engine.money < 75_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Royal Durbar & public welfare gifts require ₹75,000 cash."
                            }
                            else -> {
                                val nr = (respect + 12).coerceAtMost(100)
                                save.edit()
                                    .putInt("kt_roy_respect", nr)
                                    .putInt("kt_roy_durbar_yr", durbarYr + 1)
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = -75_000,
                                    karmaDelta = 12,
                                    fameDelta = 5,
                                    happinessDelta = 10,
                                    logText = "🪔 Held a grand Public Jan-Durbar at ${house.palaceName} (Respect: $nr%)."
                                )
                                onShellSync()
                                "👑 Citizens showered flower petals! Public Respect rose to $nr%."
                            }
                        }
                    }
                )

                // 2. Coronation as Maharaja / Maharani
                if (tier < 2) {
                    list.add(
                        DesiLiveHubAction(
                            "👑",
                            "Grand Rajyabhishek Coronation Ceremony (₹15,00,000)",
                            "Needs Public Respect 82%+ (Current: $respect%) • Ascend to Maharaja / Maharani!"
                        ) {
                            when {
                                respect < 82 -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Build Public Respect to 82%+ via Durbars & Palace restoration first!"
                                }
                                engine.money < 15_00_000 -> {
                                    DesiSoundFX.alert()
                                    "⚠️ Royal Rajyabhishek ceremony requires ₹15,00,000 cash."
                                }
                                else -> {
                                    save.edit().putInt("kt_roy_tier", 2).apply()
                                    val crownedTitle = getRoyalTitle(save, engine.gender)
                                    DesiWorldSync.pushBreakingHeadline(
                                        save,
                                        "👑 GRAND CORONATION: ${engine.playerName.uppercase()} CROWNED $crownedTitle!"
                                    )
                                    engine.applyDelta(
                                        cashDelta = -15_00_000,
                                        fameDelta = 18,
                                        karmaDelta = 8,
                                        happinessDelta = 18,
                                        logText = "👑 Celebrated the historic Rajyabhishek Coronation — crowned $crownedTitle!",
                                        celebrate = "👑 LONG LIVE THE CROWN!"
                                    )
                                    onShellSync()
                                    "🎉 CORONATION COMPLETE! You are now $crownedTitle!"
                                }
                            }
                        }
                    )
                }

                // 3. Restore & Open Heritage Palace Museum Wing
                if (palaceLv < 5) {
                    val cost = palaceLv * 12_00_000
                    list.add(
                        DesiLiveHubAction(
                            "🏰",
                            "Restore ${house.palaceName} Wing → Lv ${palaceLv + 1}/5 (${DesiLifeProfile.formatInr(cost.toLong())})",
                            "Adds +₹1.8 Cr to Royal Trust Valuation & boosts Museum tourism income!"
                        ) {
                            if (engine.money < cost) {
                                DesiSoundFX.alert()
                                "⚠️ Heritage marble & fresco restoration requires ${DesiLifeProfile.formatInr(cost.toLong())}."
                            } else {
                                save.edit()
                                    .putInt("kt_roy_palace_lv", palaceLv + 1)
                                    .putInt("kt_roy_respect", (respect + 6).coerceAtMost(100))
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = -cost,
                                    fameDelta = 6,
                                    karmaDelta = 5,
                                    happinessDelta = 10,
                                    logText = "🏰 Restored ${house.palaceName} to Heritage Level ${palaceLv + 1}/5!"
                                )
                                onShellSync()
                                "🏰 Magnificent restoration! Palace Level ${palaceLv + 1}/5 (+₹1.8 Cr Trust Value)."
                            }
                        }
                    )
                }

                // 4. Host Royal Polo & Heritage Banquet
                list.add(
                    DesiLiveHubAction("🐎", "Host Royal Heritage Polo & Charity Gala (₹2,00,000)", "Once/yr • Fame +9%, Looks +3%, Respect +7%") {
                        when {
                            save.getBoolean("kt_roy_gala_yr", false) -> {
                                DesiSoundFX.alert()
                                "⏳ Already hosted your annual Royal Polo Gala this year!"
                            }
                            engine.money < 2_00_000 -> {
                                DesiSoundFX.alert()
                                "⚠️ Hosting the Royal Polo & Banquet Gala requires ₹2,00,000 cash."
                            }
                            else -> {
                                save.edit()
                                    .putBoolean("kt_roy_gala_yr", true)
                                    .putInt("kt_roy_respect", (respect + 7).coerceAtMost(100))
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = -2_00_000,
                                    fameDelta = 9,
                                    looksDelta = 3,
                                    happinessDelta = 11,
                                    logText = "🐎 Hosted a dazzling Royal Polo & Heritage Banquet at ${house.palaceName}!"
                                )
                                onShellSync()
                                "🥂 International press covered the gala! Fame +9%, Respect +7%."
                            }
                        }
                    }
                )

                list
            },
            onClose = { onShellSync() }
        )
    }

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_roy_durbar_yr", 0)
            .putBoolean("kt_roy_gala_yr", false)
            .apply()

        val house = getActiveHouse(save) ?: return
        val tierMult = if (getRoyalTier(save) >= 2) 1.45 else 1.0
        val palaceTourism = getPalaceLevel(save) * 4_50_000L
        val totalPayout = ((house.annualGrantInr * tierMult).toLong() + palaceTourism)
            .coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        engine.money = (engine.money.toLong() + totalPayout).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        engine.addLifeEvent("👑 ${house.houseName} Heritage Trust & Palace tourism dividend: +${DesiLifeProfile.formatInr(totalPayout.toLong())}!")
    }
}
