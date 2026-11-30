package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.engine.SpecialTalent
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToInt
import kotlin.random.Random

object DesiCareerSuite {

    // =========================================================================
    // 1. UNIFIED CAREER COMMAND CENTER (Replaces boring CareerDashboardManager)
    // =========================================================================

    fun getPrimaryOccupationTitle(save: SharedPreferences): String {
        if (DesiJobsDirectory.hasActiveJob(save)) {
            return "${DesiJobsDirectory.getActiveJobTitle(save)} (${DesiJobsDirectory.getActiveSectorName(save)})"
        }
        val empJob = save.getString("employment_job_name", "") ?: ""
        if (empJob.isNotBlank()) return empJob
        val dept = save.getString("department", "") ?: ""
        val psJob = save.getString("job", "") ?: ""
        if (dept.isNotBlank() && psJob.isNotBlank()) return "$psJob ($dept)"
        val comp = save.getString("company", "") ?: ""
        if (comp.isNotBlank() && psJob.isNotBlank()) return "$psJob @ $comp"
        if (DesiUnderworldJobs.hasIllegalJob(save)) {
            return "🕶️ ${DesiUnderworldJobs.getRankTitle(save)}"
        }
        val legacy = save.getString("jobTitle", "") ?: ""
        if (legacy.isNotBlank()) return legacy
        return "Unemployed / Seeking Role"
    }

    fun getPrimaryMonthlySalary(save: SharedPreferences): Int {
        if (DesiJobsDirectory.hasActiveJob(save)) {
            return DesiJobsDirectory.getActiveMonthlySalary(save)
        }
        val empSal = save.getInt("employment_salary", 0)
        if (empSal > 0) return empSal
        val sal = save.getInt("salary", 0)
        if (sal > 0) return sal
        return save.getInt("monthlySalary", 0)
    }

    fun clearAllRegularJobsForSwitch(save: SharedPreferences) {
        clearConflictingJobs(save, "DIRECTORY")
    }

    private fun clearConflictingJobs(save: SharedPreferences, keep: String) {
        if (keep != "DIRECTORY") {
            DesiJobsDirectory.clearActiveDirectoryJob(save)
        }
        val ed = save.edit()
        if (keep != "PUBLIC") ed.putString("department", "")
        if (keep != "PRIVATE") ed.putString("company", "")
        if (keep != "PUBLIC" && keep != "PRIVATE") {
            ed.putString("job", "").putInt("salary", 0)
        }
        if (keep != "EMPLOYMENT") {
            ed.putBoolean("employment_employed", false)
                .putString("employment_job_name", "")
                .putInt("employment_salary", 0)
        }
        ed.apply()
    }

    fun openCareerCommandCenter(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Career & Profession Command")) return
        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "💼 CAREER & PROFESSION COMMAND",
            subtitleProvider = {
                "Role: ${getPrimaryOccupationTitle(save)} • Qualification: ${engine.educationStatus}"
            },
            statsProvider = {
                val monthly = getPrimaryMonthlySalary(save)
                val perf = maxOf(
                    if (DesiJobsDirectory.hasActiveJob(save)) DesiJobsDirectory.getPerformance(save) else 0,
                    save.getInt("employment_performance", 0),
                    save.getInt("performance", 0)
                )
                val exp = maxOf(
                    DesiJobsDirectory.getTenureYears(save),
                    save.getInt("employment_experience", 0),
                    save.getInt("experience", 0)
                )
                listOf(
                    DesiLiveStatPill("💰 Monthly", if (monthly > 0) DesiLifeProfile.formatInr(monthly.toLong()) else "₹0", DesiTheme.GOLD),
                    DesiLiveStatPill("📈 Perf.", "$perf%", if (perf >= 70) DesiTheme.STAT_HAPPY else DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("⏳ Exp.", "${exp}y", DesiTheme.STAT_LOOKS)
                )
            },
            actionsProvider = {
                listOf(
                    DesiLiveHubAction(
                        "🌐",
                        "100+ Legal Careers & Workplace Command",
                        DesiJobsDirectory.getDirectorySummary(save)
                    ) {
                        DesiJobsDirectory.openAllJobsDirectoryHub(activity, engine, onShellSync)
                        "🌐 Opening 100+ Legal Careers Directory..."
                    },
                    DesiLiveHubAction(
                        "⚡",
                        "Part-Time & Freelance Gigs (Age 15+)",
                        "12 flexible Indian gigs: Swiggy/Zomato, Coding, Editing, Tuition & more"
                    ) {
                        DesiJobsDirectory.openPartTimeAndFreelanceHub(activity, engine, onShellSync)
                        "⚡ Opening Part-Time & Freelance Gig Board..."
                    },
                    DesiLiveHubAction(
                        "🕶️",
                        "12 Underground & Illegal Careers",
                        DesiUnderworldJobs.getSummary(save)
                    ) {
                        DesiUnderworldJobs.openUnderworldJobsHub(activity, engine, onShellSync)
                        "🕶️ Entering Underground Careers Network..."
                    },
                    DesiLiveHubAction(
                        "🏛️",
                        "Karnataka & Central Govt Service",
                        "Sarkari departments, Pay-Matrix grades, transfers & pension"
                    ) {
                        openPublicServiceStudio(activity, engine, onShellSync)
                        "🏛️ Opening Public Service Secretariat..."
                    },
                    DesiLiveHubAction(
                        "🏢",
                        "Private Corporate MNC Careers",
                        "Bengaluru/Mumbai tech, consulting, finance, CTC hikes & ESOPs"
                    ) {
                        openPrivateCorporateStudio(activity, engine, onShellSync)
                        "🏢 Opening Corporate Career Portal..."
                    },
                    DesiLiveHubAction(
                        "🛠️",
                        "Employment & Salaried Jobs Studio",
                        "Live job board, overtime, appraisals, reputation & promotions"
                    ) {
                        openEmploymentStudio(activity, engine, onShellSync)
                        "🛠️ Opening Employment & Career Studio..."
                    },
                    DesiLiveHubAction(
                        "📝",
                        "UPSC, KPSC, SSC & Banking Exams",
                        "Prepare with coaching, attempt live exams & unlock Group-A posts"
                    ) {
                        openGovtExamsStudio(activity, engine, onShellSync)
                        "📝 Opening Competitive Exam Portal..."
                    },
                    DesiLiveHubAction(
                        "🗳️",
                        "Bharat Election Arena (LIVE EVM)",
                        DesiElectionArena.getSummary(save)
                    ) {
                        DesiElectionArena.openElectionArenaHub(activity, engine, onShellSync)
                        "🗳️ Launching Bharat Election Arena..."
                    }
                )
            },
            onClose = { onShellSync() }
        )
    }

    // =========================================================================
    // 2. PUBLIC SERVICE CAREER STUDIO (Replaces boring PublicServiceManager)
    // =========================================================================

    private data class GovtDept(
        val emoji: String,
        val dept: String,
        val entryPost: String,
        val seniorPost: String,
        val monthlyPay: Int,
        val minIntel: Int
    )

    private val GOVT_DEPTS = listOf(
        GovtDept("🗺️", "Revenue & Land Survey Dept", "Data Entry / Survey Assistant", "Assistant Director (ADLR)", 38_000, 45),
        GovtDept("🚆", "Indian Railways", "Station Controller", "Divisional Railway Manager", 52_000, 55),
        GovtDept("🚓", "Karnataka State Police", "Sub-Inspector (PSI)", "Superintendent of Police (IPS)", 64_000, 58),
        GovtDept("🏦", "Public Sector Bank (SBI)", "Probationary Officer (PO)", "Chief General Manager", 72_000, 62),
        GovtDept("🏛️", "State Secretariat (KAS)", "Tahsildar / KAS Officer", "Principal Secretary", 92_000, 72),
        GovtDept("🇮🇳", "Indian Administrative Service", "IAS Sub-Collector", "Cabinet Secretary of India", 1_45_000, 82)
    )

    fun openPublicServiceStudio(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Public Service Secretariat")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🏛️ Public Service Career", "Karnataka & Central Government service opens at age 18!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🏛️ PUBLIC SERVICE SECRETARIAT",
            subtitleProvider = {
                val dept = save.getString("department", "") ?: ""
                val post = save.getString("job", "") ?: ""
                val loc = save.getString("location", engine.city.substringBefore(",")) ?: "Bengaluru"
                if (dept.isEmpty()) "Karnataka & Central Govt Pay-Matrix • Select a department to serve Bharat"
                else "$post • $dept • Posting: $loc"
            },
            statsProvider = {
                val dept = save.getString("department", "") ?: ""
                val lv = save.getInt("level", 1)
                val perf = save.getInt("performance", 60)
                val sal = if (dept.isNotEmpty()) save.getInt("salary", 0) else 0
                listOf(
                    DesiLiveStatPill("🎖️ Grade", if (dept.isEmpty()) "None" else "Pay Lv $lv", DesiTheme.GOLD),
                    DesiLiveStatPill("📈 Appraisal", "$perf%", if (perf >= 75) DesiTheme.STAT_HAPPY else DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("💰 Pay/mo", if (sal > 0) DesiLifeProfile.formatInr(sal.toLong()) else "₹0", DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val dept = save.getString("department", "") ?: ""
                val list = mutableListOf<DesiLiveHubAction>()

                if (dept.isEmpty()) {
                    GOVT_DEPTS.forEach { d ->
                        val clearedExam = save.getBoolean("civil_services_exam_cleared", false)
                        val eligible = engine.intelligence >= d.minIntel || (d.dept.contains("IAS") && clearedExam)
                        list.add(
                            DesiLiveHubAction(
                                d.emoji,
                                "${d.dept} — ${d.entryPost}",
                                "Pay: ${DesiLifeProfile.formatInr(d.monthlyPay.toLong())}/mo • Needs Smarts ${d.minIntel}%+ ${if (eligible) "✓" else "🔒"}"
                            ) {
                                if (DesiWorldSync.hasCriminalRecord(save)) {
                                    DesiSoundFX.alert()
                                    "🚨 Police Verification Failed! Expunge your criminal record at the High Court Hub first."
                                } else if (!eligible) {
                                    DesiSoundFX.alert()
                                    "⚠️ Requires ${d.minIntel}%+ Smarts (or clear UPSC/KPSC in Competitive Exams)."
                                } else {
                                    val pay = (d.monthlyPay * DesiWorldSync.getEducationSalaryMultiplier(engine)).roundToInt()
                                    clearConflictingJobs(save, "PUBLIC")
                                    save.edit()
                                        .putString("department", d.dept)
                                        .putString("company", "")
                                        .putString("job", d.entryPost)
                                        .putInt("salary", pay)
                                        .putInt("level", 1)
                                        .putInt("performance", 68)
                                        .putString("location", engine.city.substringBefore(","))
                                        .putString("status", "Active")
                                        .apply()
                                    engine.applyDelta(
                                        cashDelta = pay,
                                        happinessDelta = 12,
                                        fameDelta = 4,
                                        karmaDelta = 5,
                                        logText = "🏛️ Appointed as ${d.entryPost} in ${d.dept} (${DesiLifeProfile.formatInr(pay.toLong())}/mo)!",
                                        celebrate = "SARKARI APPOINTMENT!"
                                    )
                                    onShellSync()
                                    "🎉 Appointment Letter Issued at ${DesiLifeProfile.formatInr(pay.toLong())}/mo! Welcome to ${d.dept}!"
                                }
                            }
                        )
                    }
                } else {
                    val lv = save.getInt("level", 1)
                    val perf = save.getInt("performance", 65)
                    val sal = save.getInt("salary", 40_000)

                    list.add(
                        DesiLiveHubAction("📋", "Clear Pending Public Files & Field Inspections", "Appraisal +12%, Karma +5, Bonus ₹8,000 (2/yr)") {
                            val ops = save.getInt("kt_ps_ops_year", 0)
                            if (ops >= 2) {
                                DesiSoundFX.alert()
                                "⏳ Already completed 2 major departmental drives this year!"
                            } else {
                                val np = (perf + 12).coerceAtMost(100)
                                save.edit().putInt("performance", np).putInt("kt_ps_ops_year", ops + 1).apply()
                                engine.applyDelta(
                                    cashDelta = 8_000,
                                    karmaDelta = 5,
                                    stressDelta = 4,
                                    happinessDelta = 4,
                                    logText = "📋 Cleared citizen land & service files in $dept (Appraisal: $np%)."
                                )
                                onShellSync()
                                "✅ Citizens praised your speed! Appraisal rose to $np% (+₹8,000 DA allowance)."
                            }
                        }
                    )

                    list.add(
                        DesiLiveHubAction("🎖️", "Departmental Promotion Board (Pay Lv ${lv + 1})", "Requires Appraisal 80%+ • +30% Pay Commission Hike!") {
                            if (perf < 80) {
                                DesiSoundFX.alert()
                                "⚠️ Boost Appraisal to 80%+ before appearing for the DPC Promotion Board (Current: $perf%)."
                            } else {
                                val newLv = lv + 1
                                val newSal = (sal * 1.30).roundToInt()
                                val matchDept = GOVT_DEPTS.firstOrNull { it.dept == dept }
                                val newTitle = if (newLv >= 3 && matchDept != null) matchDept.seniorPost else "Senior ${save.getString("job", "Officer")}"
                                save.edit()
                                    .putInt("level", newLv)
                                    .putInt("salary", newSal)
                                    .putInt("performance", 65)
                                    .putString("job", newTitle)
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = newSal,
                                    fameDelta = 6,
                                    happinessDelta = 14,
                                    logText = "🎖️ Promoted to $newTitle (Pay Level $newLv, ${DesiLifeProfile.formatInr(newSal.toLong())}/mo)!",
                                    celebrate = "PAY LEVEL $newLv!"
                                )
                                onShellSync()
                                "🎉 PROMOTED! Now $newTitle at ${DesiLifeProfile.formatInr(newSal.toLong())}/mo!"
                            }
                        }
                    )

                    list.add(
                        DesiLiveHubAction("🗺️", "Request Inter-District Transfer Posting", "Move posting between Bengaluru, Udupi, Mysuru, Mangaluru & Delhi") {
                            val cities = listOf("Bengaluru", "Udupi", "Mangaluru", "Mysuru", "New Delhi", "Mumbai")
                            val nextCity = cities.filter { it != save.getString("location", "") }.random()
                            save.edit().putString("location", nextCity).apply()
                            engine.applyDelta(happinessDelta = 5, stressDelta = -6, logText = "🗺️ Transferred to $nextCity division in $dept.")
                            onShellSync()
                            "🗺️ Official Transfer Order issued for $nextCity!"
                        }
                    )

                    list.add(
                        DesiLiveHubAction("🎁", "Claim Annual DA Hike & Govt Quarters Allowance", "Once per year • Instant ₹35,000–₹95,000 benefit credit") {
                            if (save.getBoolean("kt_ps_da_year", false)) {
                                DesiSoundFX.alert()
                                "⏳ Already claimed this year's DA & HRA arrears!"
                            } else {
                                save.edit().putBoolean("kt_ps_da_year", true).apply()
                                val da = (sal * 0.85).roundToInt().coerceIn(25_000, 1_50_000)
                                engine.applyDelta(
                                    cashDelta = da,
                                    happinessDelta = 6,
                                    logText = "🏛️ Credited annual DA arrears & Govt Quarters benefit (+${DesiLifeProfile.formatInr(da.toLong())})."
                                )
                                onShellSync()
                                "💰 Credited ${DesiLifeProfile.formatInr(da.toLong())} DA & HRA arrears!"
                            }
                        }
                    )

                    list.add(
                        DesiLiveHubAction("🚪", "Resign / Take VRS from $dept", "Switch departments or explore private/startup paths") {
                            save.edit().putString("department", "").putString("job", "").putInt("salary", 0).apply()
                            engine.applyDelta(stressDelta = -10, logText = "🚪 Took Voluntary Retirement / resigned from $dept.")
                            onShellSync()
                            "Resigned cleanly from $dept."
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    // =========================================================================
    // 3. EMPLOYMENT & CAREER STUDIO (Replaces boring EmploymentManager)
    // =========================================================================

    private data class JobOpening(
        val emoji: String,
        val title: String,
        val sector: String,
        val monthlySalary: Int,
        val minIntel: Int
    )

    private val JOB_OPENINGS = listOf(
        JobOpening("🖥️", "Junior Data & Office Operator", "Operations", 22_000, 35),
        JobOpening("🛒", "Retail Store Supervisor", "Commerce", 30_000, 40),
        JobOpening("📊", "Accounts & GST Executive", "Finance", 45_000, 50),
        JobOpening("💻", "Full-Stack Android / Kotlin Dev", "Tech", 85_000, 62),
        JobOpening("📈", "Investment Equity Analyst", "FinTech", 1_15_000, 70),
        JobOpening("🧠", "AI Lead Architect", "DeepTech", 1_85_000, 80)
    )

    fun openEmploymentStudio(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Employment & Salaried Jobs")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🛠️ Employment & Career Studio", "Full-time salaried employment unlocks at age 18!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🛠️ EMPLOYMENT & CAREER STUDIO",
            subtitleProvider = {
                val job = save.getString("employment_job_name", "") ?: ""
                val sector = save.getString("employment_job_sector", "None") ?: "None"
                if (job.isEmpty()) "Unemployed • Browse live Indian salaried job openings below"
                else "$job ($sector) • Exp: ${save.getInt("employment_experience", 0)}y • Promos: ${save.getInt("employment_promotions", 0)}"
            },
            statsProvider = {
                val sal = save.getInt("employment_salary", 0)
                val perf = save.getInt("employment_performance", 50)
                val rep = save.getInt("employment_reputation", 50)
                listOf(
                    DesiLiveStatPill("💰 Salary/mo", DesiLifeProfile.formatInr(sal.toLong()), DesiTheme.GOLD),
                    DesiLiveStatPill("⚡ Perf.", "$perf%", if (perf >= 75) DesiTheme.STAT_HAPPY else DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("🌟 Rep.", "$rep%", DesiTheme.STAT_LOOKS)
                )
            },
            actionsProvider = {
                val curJob = save.getString("employment_job_name", "") ?: ""
                val list = mutableListOf<DesiLiveHubAction>()

                if (curJob.isEmpty()) {
                    JOB_OPENINGS.forEach { j ->
                        val ok = engine.intelligence >= j.minIntel
                        list.add(
                            DesiLiveHubAction(
                                j.emoji,
                                "${j.title} (${j.sector})",
                                "Pay: ${DesiLifeProfile.formatInr(j.monthlySalary.toLong())}/mo • Needs Smarts ${j.minIntel}%+ ${if (ok) "✓" else "🔒"}"
                            ) {
                                if (!ok) {
                                    DesiSoundFX.alert()
                                    "⚠️ Requires ${j.minIntel}%+ Smarts! Study or train Skills first."
                                } else {
                                    val pay = (j.monthlySalary * DesiWorldSync.getEducationSalaryMultiplier(engine)).roundToInt()
                                    clearConflictingJobs(save, "EMPLOYMENT")
                                    save.edit()
                                        .putBoolean("employment_employed", true)
                                        .putString("employment_job_name", j.title)
                                        .putString("employment_job_sector", j.sector)
                                        .putString("employment_job_level", "Level 1")
                                        .putInt("employment_salary", pay)
                                        .putInt("employment_performance", 65)
                                        .putInt("employment_reputation", 60)
                                        .putInt("employment_unemployment_years", 0)
                                        .apply()
                                    engine.applyDelta(
                                        cashDelta = pay,
                                        happinessDelta = 10,
                                        logText = "💼 Hired as ${j.title} (${j.sector}) at ${DesiLifeProfile.formatInr(pay.toLong())}/month!",
                                        celebrate = "YOU'RE HIRED!"
                                    )
                                    onShellSync()
                                    "🎉 Offer Accepted! First month salary ${DesiLifeProfile.formatInr(pay.toLong())} credited!"
                                }
                            }
                        )
                    }
                } else {
                    val sal = save.getInt("employment_salary", 25_000)
                    val perf = save.getInt("employment_performance", 60)
                    val rep = save.getInt("employment_reputation", 60)
                    val promos = save.getInt("employment_promotions", 0)

                    list.add(
                        DesiLiveHubAction("🔥", "Deliver High-Impact Sprint / Overtime", "Performance +14%, Reputation +8%, Spot Bonus! (3/yr)") {
                            val ops = save.getInt("kt_emp_ops_year", 0)
                            if (ops >= 3) {
                                DesiSoundFX.alert()
                                "⏳ Avoid burnout — max 3 overtime sprints per year!"
                            } else {
                                val bonus = (sal * 0.45).roundToInt()
                                val np = (perf + 14).coerceAtMost(100)
                                val nr = (rep + 8).coerceAtMost(100)
                                save.edit()
                                    .putInt("employment_performance", np)
                                    .putInt("employment_reputation", nr)
                                    .putInt("kt_emp_ops_year", ops + 1)
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = bonus,
                                    stressDelta = 6,
                                    happinessDelta = 4,
                                    logText = "🔥 Delivered a standout sprint as $curJob (Bonus: +${DesiLifeProfile.formatInr(bonus.toLong())})."
                                )
                                onShellSync()
                                "🔥 Spot Bonus +${DesiLifeProfile.formatInr(bonus.toLong())}! Perf: $np%, Rep: $nr%."
                            }
                        }
                    )

                    list.add(
                        DesiLiveHubAction("📈", "Pitch for Promotion & Salary Hike (+28%)", "Needs Performance 80%+ (Current: $perf%)") {
                            if (perf < 80) {
                                DesiSoundFX.alert()
                                "⚠️ Reach 80%+ Work Performance first to unlock your promotion!"
                            } else {
                                val newSal = (sal * 1.28).roundToInt()
                                val newPromos = promos + 1
                                val nextTitle = if (curJob.startsWith("Senior")) "Lead ${curJob.removePrefix("Senior ")}" else "Senior $curJob"
                                save.edit()
                                    .putString("employment_job_name", nextTitle)
                                    .putString("employment_job_level", "Level ${newPromos + 1}")
                                    .putInt("employment_salary", newSal)
                                    .putInt("employment_promotions", newPromos)
                                    .putInt("employment_performance", 62)
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = newSal / 2,
                                    happinessDelta = 14,
                                    fameDelta = 2,
                                    logText = "📈 Promoted to $nextTitle! New monthly salary: ${DesiLifeProfile.formatInr(newSal.toLong())}.",
                                    celebrate = "PROMOTED!"
                                )
                                onShellSync()
                                "🎉 PROMOTED to $nextTitle at ${DesiLifeProfile.formatInr(newSal.toLong())}/mo!"
                            }
                        }
                    )

                    list.add(
                        DesiLiveHubAction("📚", "Upskill & Certifications (₹4,000)", "Smarts +5%, Reputation +10%, boosts switch offers") {
                            if (engine.money < 4_000) {
                                DesiSoundFX.alert()
                                "⚠️ Certification course costs ₹4,000."
                            } else {
                                val nr = (rep + 10).coerceAtMost(100)
                                save.edit().putInt("employment_reputation", nr).apply()
                                engine.applyDelta(cashDelta = -4_000, intelDelta = 5, logText = "📚 Completed industry certification (Reputation: $nr%).")
                                onShellSync()
                                "✅ Certified! Smarts +5%, Professional Reputation $nr%."
                            }
                        }
                    )

                    list.add(
                        DesiLiveHubAction("🚪", "Resign & Explore Better Offers", "Leave $curJob to apply for higher-tier roles") {
                            save.edit()
                                .putBoolean("employment_employed", false)
                                .putString("employment_job_name", "")
                                .putInt("employment_salary", 0)
                                .apply()
                            engine.applyDelta(stressDelta = -10, logText = "🚪 Resigned from $curJob to chase bigger opportunities.")
                            onShellSync()
                            "Resigned from $curJob. Ready to apply for new roles!"
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    // =========================================================================
    // 4. PRIVATE CORPORATE MNC STUDIO (Replaces boring PrivateCareerManager)
    // =========================================================================

    private data class CorpCompany(
        val emoji: String,
        val company: String,
        val city: String,
        val role: String,
        val annualCtcInr: Int,
        val minIntel: Int
    )

    private val CORPS = listOf(
        CorpCompany("💻", "Bengaluru IT Services Giant", "Bengaluru", "Software Engineer", 8_50_000, 55),
        CorpCompany("💳", "Mumbai FinTech Unicorn", "Mumbai", "Product Manager", 18_00_000, 68),
        CorpCompany("☁️", "Global Big-Tech Campus", "Hyderabad", "Senior Cloud Architect", 34_00_000, 78),
        CorpCompany("🏦", "Dalal Street Investment Bank", "Mumbai", "VP Strategy & M&A", 55_00_000, 84)
    )

    fun openPrivateCorporateStudio(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Private Corporate MNCs")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "🏢 Private Corporate MNCs", "Corporate placements unlock at age 18!")
            return
        }
        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "🏢 PRIVATE CORPORATE MNC SUITE",
            subtitleProvider = {
                val comp = save.getString("company", "") ?: ""
                val role = save.getString("job", "") ?: ""
                if (comp.isEmpty()) "Apply to top Indian & Global MNCs • Negotiate LPA packages & ESOPs"
                else "$role @ $comp • Annual CTC: ${DesiLifeProfile.formatInr(save.getInt("salary", 0).toLong())}"
            },
            statsProvider = {
                val comp = save.getString("company", "") ?: ""
                val ctc = if (comp.isNotEmpty()) save.getInt("salary", 0) else 0
                val perf = save.getInt("performance", 65)
                listOf(
                    DesiLiveStatPill("💼 CTC/yr", if (ctc > 0) DesiLifeProfile.formatInr(ctc.toLong()) else "₹0", DesiTheme.GOLD),
                    DesiLiveStatPill("⭐ Rating", "$perf%", DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🧠 Smarts", "${engine.intelligence}%", DesiTheme.STAT_SMARTS)
                )
            },
            actionsProvider = {
                val comp = save.getString("company", "") ?: ""
                val list = mutableListOf<DesiLiveHubAction>()
                if (comp.isEmpty()) {
                    CORPS.forEach { c ->
                        val ok = engine.intelligence >= c.minIntel
                        list.add(
                            DesiLiveHubAction(
                                c.emoji,
                                "${c.company} — ${c.role}",
                                "${c.city} • Package: ${DesiLifeProfile.formatInr(c.annualCtcInr.toLong())} CTC • Smarts ${c.minIntel}%+ ${if (ok) "✓" else "🔒"}"
                            ) {
                                if (!ok) {
                                    DesiSoundFX.alert()
                                    "⚠️ Requires ${c.minIntel}%+ Smarts to crack the interview rounds."
                                } else {
                                    val adjCtc = (c.annualCtcInr * DesiWorldSync.getEducationSalaryMultiplier(engine)).roundToInt()
                                    val joiningBonus = (adjCtc * 0.15).roundToInt()
                                    clearConflictingJobs(save, "PRIVATE")
                                    save.edit()
                                        .putString("company", c.company)
                                        .putString("department", "")
                                        .putString("job", c.role)
                                        .putInt("salary", adjCtc)
                                        .putInt("performance", 72)
                                        .putString("status", "Active")
                                        .apply()
                                    engine.applyDelta(
                                        cashDelta = joiningBonus,
                                        happinessDelta = 12,
                                        fameDelta = 3,
                                        logText = "🏢 Cracked interview at ${c.company} as ${c.role} (${DesiLifeProfile.formatInr(adjCtc.toLong())} CTC, Joining Bonus: ${DesiLifeProfile.formatInr(joiningBonus.toLong())})!",
                                        celebrate = "MNC OFFER CRACKED!"
                                    )
                                    onShellSync()
                                    "🎉 Joined ${c.company}! Signing bonus +${DesiLifeProfile.formatInr(joiningBonus.toLong())} credited!"
                                }
                            }
                        )
                    }
                } else {
                    val ctc = save.getInt("salary", 10_00_000)
                    val perf = save.getInt("performance", 70)
                    list.add(
                        DesiLiveHubAction("🚀", "Ship Quarterly OKRs & Claim ESOP Vesting", "Once/yr • Vest ₹ ESOPs + Appraisal +15%!") {
                            if (save.getBoolean("kt_corp_esop_year", false)) {
                                DesiSoundFX.alert()
                                "⏳ Already vested this year's ESOP tranche. Age up!"
                            } else {
                                save.edit()
                                    .putBoolean("kt_corp_esop_year", true)
                                    .putInt("performance", (perf + 15).coerceAtMost(100))
                                    .apply()
                                val esop = (ctc * 0.25).roundToInt()
                                engine.applyDelta(
                                    cashDelta = esop,
                                    stressDelta = 7,
                                    happinessDelta = 8,
                                    logText = "🚀 Vested ${DesiLifeProfile.formatInr(esop.toLong())} ESOPs at $comp!",
                                    celebrate = "ESOP VESTED!"
                                )
                                onShellSync()
                                "💰 ESOP tranche vested: +${DesiLifeProfile.formatInr(esop.toLong())}!"
                            }
                        }
                    )
                    list.add(
                        DesiLiveHubAction("💎", "Job-Hop / Counter-Offer Negotiation (+35% CTC)", "Needs Appraisal 82%+ • Huge corporate salary jump!") {
                            if (perf < 82) {
                                DesiSoundFX.alert()
                                "⚠️ Deliver strong OKRs (82%+ rating) first to command a +35% counter-offer!"
                            } else {
                                val nextCtc = (ctc * 1.35).roundToInt().coerceAtMost(3_00_00_000)
                                save.edit()
                                    .putInt("salary", nextCtc)
                                    .putInt("performance", 65)
                                    .putString("job", "Director / Principal")
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = nextCtc / 6,
                                    fameDelta = 5,
                                    happinessDelta = 14,
                                    logText = "💎 Negotiated a massive +35% corporate hike! New CTC: ${DesiLifeProfile.formatInr(nextCtc.toLong())}.",
                                    celebrate = "+35% HIKE!"
                                )
                                onShellSync()
                                "🔥 Counter-offer accepted! New CTC: ${DesiLifeProfile.formatInr(nextCtc.toLong())}/yr!"
                            }
                        }
                    )
                    list.add(
                        DesiLiveHubAction("🚪", "Resign from $comp", "Leave corporate job cleanly") {
                            save.edit().putString("company", "").putString("job", "").putInt("salary", 0).apply()
                            engine.applyDelta(stressDelta = -12, logText = "🚪 Resigned from $comp.")
                            onShellSync()
                            "Resigned from $comp."
                        }
                    )
                }
                list
            },
            onClose = { onShellSync() }
        )
    }

    // =========================================================================
    // 5. GOVERNMENT COMPETITIVE EXAMS STUDIO (Replaces boring GovernmentExamManager)
    // =========================================================================

    private data class IndianExam(
        val id: String,
        val emoji: String,
        val name: String,
        val cutoff: Int,
        val fee: Int,
        val rewardRole: String,
        val rewardPay: Int
    )

    private val EXAMS = listOf(
        IndianExam("ssc", "📝", "SSC CGL (Central Ministries)", 60, 1_000, "Income Tax Inspector", 68_000),
        IndianExam("ibps", "🏦", "SBI / IBPS Banking PO", 65, 1_500, "SBI Probationary Officer", 76_000),
        IndianExam("kpsc", "🏛️", "KPSC KAS (Karnataka State)", 72, 2_500, "Assistant Commissioner (KAS)", 96_000),
        IndianExam("rbi", "💎", "RBI Grade B Officer", 78, 3_000, "RBI Manager Grade B", 1_25_000),
        IndianExam("upsc", "🇮🇳", "UPSC Civil Services (IAS / IPS)", 84, 5_000, "IAS District Collector", 1_55_000)
    )

    fun openGovtExamsStudio(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "UPSC & KPSC Competitive Exams")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(activity, "📝 Competitive Exams", "UPSC, KPSC, SSC & Banking exams unlock at age 18!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "📝 UPSC, KPSC & SARKARI EXAMS",
            subtitleProvider = {
                val prep = save.getInt("kt_exam_prep", 20)
                "Exam Prep Score: $prep/100 • Clear an exam for direct Group-A/B Sarkari appointment!"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("📚 Prep", "${save.getInt("kt_exam_prep", 20)}%", DesiTheme.GOLD),
                    DesiLiveStatPill("🧠 Smarts", "${engine.intelligence}%", DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("🏅 Cleared", "${save.getInt("kt_exams_cleared_cnt", 0)}", DesiTheme.STAT_HAPPY)
                )
            },
            actionsProvider = {
                val prep = save.getInt("kt_exam_prep", 20)
                val list = mutableListOf(
                    DesiLiveHubAction("📖", "Join Delhi / Bengaluru Test-Series Coaching (₹5,000)", "Prep +22%, Smarts +4% (Boosts UPSC/KPSC rank!)") {
                        if (engine.money < 5_000) {
                            DesiSoundFX.alert()
                            "⚠️ Coaching batch fee is ₹5,000."
                        } else {
                            val np = (prep + 22).coerceAtMost(100)
                            save.edit().putInt("kt_exam_prep", np).apply()
                            engine.applyDelta(cashDelta = -5_000, intelDelta = 4, stressDelta = 4, logText = "📖 Completed mock test-series coaching (Exam Prep: $np%).")
                            onShellSync()
                            "📚 Mock scores soaring! Exam Prep is now $np%."
                        }
                    },
                    DesiLiveHubAction("🗞️", "Self-Study Current Affairs & NCERTs (Free)", "Prep +12%, Smarts +2%") {
                        val np = (prep + 12).coerceAtMost(100)
                        save.edit().putInt("kt_exam_prep", np).apply()
                        engine.applyDelta(intelDelta = 2, stressDelta = 2, logText = "🗞️ Studied daily current affairs & Indian Polity (Prep: $np%).")
                        onShellSync()
                        "✅ Sharp revision! Exam Prep is now $np%."
                    }
                )

                EXAMS.forEach { ex ->
                    val cleared = save.getBoolean("kt_exam_cleared_${ex.id}", false)
                    list.add(
                        DesiLiveHubAction(
                            if (cleared) "✅" else ex.emoji,
                            "${ex.name} ${if (cleared) "(CLEARED ✓)" else ""}",
                            "Cutoff: ${ex.cutoff}% • Direct Post: ${ex.rewardRole} (${DesiLifeProfile.formatInr(ex.rewardPay.toLong())}/mo)"
                        ) {
                            if (DesiWorldSync.hasCriminalRecord(save)) {
                                DesiSoundFX.alert()
                                "🚨 Background Verification Blocked! Clear your criminal record at the High Court Hub first."
                            } else if (cleared) {
                                "✅ You already cracked ${ex.name}!"
                            } else if (engine.money < ex.fee) {
                                DesiSoundFX.alert()
                                "⚠️ Exam form fee is ${DesiLifeProfile.formatInr(ex.fee.toLong())}."
                            } else {
                                val score = ((engine.intelligence * 0.45) + (prep * 0.45) + Random.nextInt(4, 22)).roundToInt().coerceAtMost(100)
                                if (score >= ex.cutoff) {
                                    val air = Random.nextInt(1, 350)
                                    clearConflictingJobs(save, "PUBLIC")
                                    save.edit()
                                        .putBoolean("kt_exam_cleared_${ex.id}", true)
                                        .putBoolean("civil_services_exam_cleared", true)
                                        .putInt("kt_exams_cleared_cnt", save.getInt("kt_exams_cleared_cnt", 0) + 1)
                                        .putString("department", ex.name)
                                        .putString("company", "")
                                        .putString("job", ex.rewardRole)
                                        .putInt("salary", ex.rewardPay)
                                        .putInt("level", 2)
                                        .putInt("performance", 75)
                                        .apply()
                                    engine.applyDelta(
                                        cashDelta = ex.rewardPay - ex.fee,
                                        fameDelta = 14,
                                        happinessDelta = 18,
                                        intelDelta = 4,
                                        logText = "🏆 CRACKED ${ex.name} WITH ALL-INDIA RANK #$air (Score $score/100)! Appointed as ${ex.rewardRole}!",
                                        celebrate = "AIR #$air CRACKED!"
                                    )
                                    onShellSync()
                                    "🎉 ALL-INDIA RANK #$air! Scored $score/100 & appointed as ${ex.rewardRole}!"
                                } else {
                                    engine.applyDelta(
                                        cashDelta = -ex.fee,
                                        stressDelta = 6,
                                        happinessDelta = -3,
                                        logText = "📝 Attempted ${ex.name} — scored $score/${ex.cutoff} cutoff. Keep preparing!"
                                    )
                                    onShellSync()
                                    "📉 Scored $score% (Cutoff: ${ex.cutoff}%). Boost Prep & attempt again!"
                                }
                            }
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    /**
     * Unified, accurate annual payroll & experience progression for Public Service,
     * Private Corporate MNCs & Salaried Employment — tracks real annual income for ITR & boosts CIBIL!
     */
    fun applyAnnualCareerPayroll(engine: DesiEngine) {
        if (engine.age < 18 || DesiWorldSync.isJailed(engine.save)) return
        val save = engine.save
        val dept = save.getString("department", "") ?: ""
        val comp = save.getString("company", "") ?: ""
        val job = save.getString("job", "") ?: ""

        if (dept.isNotEmpty() && job.isNotEmpty()) {
            val monthly = save.getInt("salary", 0).coerceAtLeast(0)
            val annual = (monthly.toLong() * 12L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            if (annual > 0) {
                engine.money = (engine.money.toLong() + annual).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                DesiWorldSync.recordAnnualIncome(save, annual.toLong())
                save.edit()
                    .putInt("experience", save.getInt("experience", 0) + 1)
                    .putInt("kt_cibil_score", (DesiBankingVault.getCibil(save) + 4).coerceAtMost(900))
                    .apply()
                engine.addLifeEvent("🏛️ Annual Sarkari salary ($job, $dept): +${DesiLifeProfile.formatInr(annual.toLong())}.")
            }
        } else if (comp.isNotEmpty() && job.isNotEmpty()) {
            val annualCtc = save.getInt("salary", 0).coerceAtLeast(0)
            if (annualCtc > 0) {
                engine.money = (engine.money.toLong() + annualCtc).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                DesiWorldSync.recordAnnualIncome(save, annualCtc.toLong())
                save.edit()
                    .putInt("experience", save.getInt("experience", 0) + 1)
                    .putInt("kt_cibil_score", (DesiBankingVault.getCibil(save) + 4).coerceAtMost(900))
                    .apply()
                engine.addLifeEvent("🏢 Annual Corporate CTC ($job @ $comp): +${DesiLifeProfile.formatInr(annualCtc.toLong())}.")
            }
        }

        val empJob = save.getString("employment_job_name", "") ?: ""
        if (empJob.isNotEmpty()) {
            save.edit().putInt("employment_experience", save.getInt("employment_experience", 0) + 1).apply()
        }
    }

    fun onAnnualReset(engine: DesiEngine) {
        engine.save.edit()
            .putInt("kt_ps_ops_year", 0)
            .putBoolean("kt_ps_da_year", false)
            .putInt("kt_emp_ops_year", 0)
            .putBoolean("kt_corp_esop_year", false)
            .apply()
    }
}
