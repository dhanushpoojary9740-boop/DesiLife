package com.desilife.app.core

import android.app.Activity
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiTheme

object DesiTravelAndFestivals {

    private data class Trip(
        val id: String,
        val emoji: String,
        val name: String,
        val cost: Int,
        val happy: Int,
        val stress: Int,
        val karma: Int,
        val fame: Int,
        val memory: String
    )

    private val TRIPS = listOf(
        Trip("udupi_coorg", "🌴", "Udupi Beaches & Coorg Coffee Estate", 8_000, 11, -14, 3, 1, "Watched Malpe sunset & sipped estate filter coffee in Coorg!"),
        Trip("goa", "🏖️", "Goa Coastal Road Trip", 18_000, 14, -16, 0, 2, "Cruised Goa's beaches, forts & seaside shacks with friends!"),
        Trip("ladakh", "🏔️", "Manali to Leh-Ladakh Bike Expedition", 35_000, 16, -18, 2, 4, "Conquered Khardung La on a motorcycle beneath starry Himalayan skies!"),
        Trip("varanasi", "🪔", "Varanasi Ganga Aarti & Tirupati Darshan", 12_000, 12, -20, 16, 0, "Experienced divine Ganga Aarti & timeless spiritual peace."),
        Trip("udaipur", "🏰", "Udaipur Royal Lake Palace Retreat", 65_000, 16, -15, 0, 5, "Lived like royalty overlooking Lake Pichola in Udaipur!"),
        Trip("dubai", "🏙️", "Dubai Shopping & Desert Safari", 1_40_000, 16, -14, 0, 6, "Dined near Burj Khalifa & tore across golden desert dunes!"),
        Trip("maldives", "🏝️", "Maldives Overwater Villa", 2_50_000, 20, -24, 0, 8, "Woke up above crystal turquoise waters in a luxury overwater villa!"),
        Trip("europe", "🗼", "Swiss Alps & Paris Grand Tour", 3_80_000, 22, -22, 0, 10, "Rode scenic alpine trains across Switzerland & dined in Paris!")
    )

    fun getStampCount(engine: DesiEngine): Int =
        TRIPS.count { engine.save.getBoolean("kt_stamp_${it.id}", false) }

    fun openTravelPassport(activity: Activity, engine: DesiEngine, onDone: () -> Unit) {
        val stamps = getStampCount(engine)
        val choices = TRIPS.map { t ->
            val stamped = engine.save.getBoolean("kt_stamp_${t.id}", false)
            val badge = if (stamped) " ✅ STAMPED" else ""
            DesiDialogChoice(
                t.emoji,
                "${t.name}$badge",
                "Cost: ${DesiLifeProfile.formatInr(t.cost.toLong())} • Happy +${t.happy}, Stress ${t.stress}"
            ) {
                if (engine.money < t.cost) {
                    DesiTheme.showInfoSheet(activity, "Trip Budget Short", "This trip requires ${DesiLifeProfile.formatInr(t.cost.toLong())}.")
                    return@DesiDialogChoice
                }
                val firstTime = !stamped
                engine.save.edit().putBoolean("kt_stamp_${t.id}", true).apply()
                engine.applyDelta(
                    cashDelta = -t.cost,
                    happinessDelta = t.happy,
                    stressDelta = t.stress,
                    karmaDelta = t.karma,
                    fameDelta = t.fame,
                    looksDelta = 2,
                    logText = "${t.emoji} Travelled to ${t.name}: ${t.memory}",
                    celebrate = if (firstTime) "Passport Stamp: ${t.name.substringBefore(" ")}!" else null
                )
                onDone()
            }
        }
        DesiTheme.showChoiceSheet(
            activity,
            "🗺️ BHARAT & WORLD PASSPORT ($stamps/${TRIPS.size})",
            "Collect passport stamps, melt away stress & create lifelong memories",
            choices
        )
    }
}
