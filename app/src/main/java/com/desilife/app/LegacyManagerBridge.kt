package com.desilife.app

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.core.DesiEngine

class LegacyManagerBridge(
    private val activity: Activity,
    private val engine: DesiEngine,
    private val onReturnToShell: () -> Unit,
    private val onRefreshShell: () -> Unit,
    private val onLeavingShell: () -> Unit
) {

    private var financeManager: FinanceManager? = null

    fun resetCachedManagers() {
        financeManager = null
    }

    private val save: SharedPreferences
        get() = engine.save

    private fun createFinanceManager(): FinanceManager {
        val manager = FinanceManager(
            activity,
            engine.money.toLong()
        ) { newMoney ->
            engine.money = newMoney.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
            engine.saveGame()
        }

        manager.setTransactionListener { category, amount, balance ->
            engine.money = balance.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
            engine.recordFinancialTransaction(category, amount, balance)
        }

        manager.setAssetEventListener { category, change, details ->
            engine.recordFinancialAssetEvent(category, change, details)
        }

        return manager
    }

    // --- MONTHLY & ANNUAL TICKS FOR LEGACY JAVA MANAGERS ---

    fun runMonthlyFinanceAndEmployment(gameMonth: Int) {
        if (engine.age < 18) return

        val employment = EmploymentManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
        }
        employment.setMoney(engine.money)
        val salaryPaid = employment.processMonthlySalary(gameMonth)
        if (salaryPaid > 0) {
            engine.money = employment.getMoney().coerceAtLeast(0)
            engine.recordFinancialTransaction(
                "Monthly salary - ${employment.getJobName()}",
                salaryPaid.toLong(),
                engine.money.toLong()
            )
        }

        if (financeManager == null) {
            financeManager = createFinanceManager()
        }
        financeManager?.let { fm ->
            fm.setCash(engine.money.toLong())
            fm.applyMonthlyFinance(false)
            engine.money = fm.getCash().coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
        }
    }

    fun runAnnualAssetsAndFinance() {
        val before = engine.money
        engine.money = AssetsManager.applyAnnualFinances(save, engine.money)
        val delta = engine.money.toLong() - before.toLong()
        if (delta != 0L) {
            engine.recordFinancialTransaction(
                "Annual asset income and expenses",
                delta,
                engine.money.toLong()
            )
        }

        if (engine.age >= 18) {
            if (financeManager == null) {
                financeManager = createFinanceManager()
            }
            financeManager?.let { fm ->
                fm.setCash(engine.money.toLong())
                fm.getInsuranceManager().applyAnnualPremiums()
                engine.money = fm.getInsuranceManager().getCash()
                    .coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
                fm.setCash(engine.money.toLong())
            }
            runAnnualCareerProgression()
        }
    }

    private fun runAnnualCareerProgression() {
        if (engine.age < 18) return

        val govtExams = GovernmentExamManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
        }
        govtExams.applyAnnualUpdate()

        val department = save.getString("department", "") ?: ""
        val company = save.getString("company", "") ?: ""

        if (department.isNotEmpty() && company.isEmpty()) {
            val publicService = PublicServiceManager(
                activity, save, engine.age, engine.money, engine.health, engine.happiness
            ) { newMoney, newHealth, newHappiness, description ->
                engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            }
            publicService.applyAnnualUpdate()
        } else if (company.isNotEmpty() && department.isEmpty()) {
            val privateCareer = PrivateCareerManager(
                activity, save, engine.age, engine.money, engine.health, engine.happiness
            ) { newMoney, newHealth, newHappiness, description ->
                engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            }
            privateCareer.applyAnnualUpdate()
        }

        val employment = EmploymentManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
        }
        employment.applyAnnualEmploymentUpdate()

        val political = PoliticalManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
        }
        political.applyAnnualUpdate()

        val career = CareerManager(
            activity,
            save,
            engine.age,
            engine.intelligence,
            "${engine.educationStatus} ${engine.degreeCourse}",
            engine.degreeCompleted,
            engine.money
        ) { newMoney ->
            engine.money = newMoney.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
            engine.saveGame()
        }
        career.applyAnnualSalary()
    }

    fun runAnnualHealthAndMentalCheck(onDone: () -> Unit) {
        val healthManager = HealthManager(
            activity, save, engine.age, engine.money, engine.health
        ) { newMoney, newHealth, _, description ->
            engine.applyExternalDelta(newMoney, newHealth, engine.happiness, null, description)
            val mentalManager = MentalHealthManager(
                activity, save, engine.age, engine.money, engine.health, engine.happiness
            ) { mMoney, mHealth, mHappiness, _, _, mDesc ->
                engine.applyExternalDelta(mMoney, mHealth, mHappiness, null, mDesc)
                onDone()
            }
            mentalManager.applyAnnualMentalUpdate()
        }
        healthManager.applyAnnualHealthUpdate()
    }

    fun runLegacyRandomLifeEvent(onDone: () -> Unit) {
        if (engine.age < 5) {
            onDone()
            return
        }
        val eventsManager = LifeEventsManager(
            activity,
            save,
            engine.age,
            engine.ageMonths,
            engine.money,
            engine.health,
            engine.happiness,
            engine.intelligence
        ) { newMoney, newHealth, newHappiness, newIntel, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, newIntel, description)
            onDone()
        }
        eventsManager.triggerRandomEvent()
    }

    // --- LAUNCHERS FOR ALL EXISTING JAVA MANAGERS ---

    fun openCareerDashboard() {
        onLeavingShell()
        val dashboard = CareerDashboardManager(
            activity, save, engine.age, engine.money,
            object : CareerDashboardManager.CareerActions {
                override fun generalCareer() = openGeneralCareer()
                override fun governmentExams() = openGovernmentExams()
                override fun governmentService() = openPublicService()
                override fun privateCareer() = openPrivateCareer()
                override fun employment() = openGeneralEmployment()
                override fun politics() = openPolitics()
                override fun back() = onReturnToShell()
            }
        )
        dashboard.open()
    }

    fun openGeneralCareer() {
        onLeavingShell()
        val career = CareerManager(
            activity,
            save,
            engine.age,
            engine.intelligence,
            "${engine.educationStatus} ${engine.degreeCourse}",
            engine.degreeCompleted,
            engine.money
        ) { newMoney ->
            engine.money = newMoney.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("💼 Made a general career decision.")
            engine.saveGame()
        }
        career.open()
    }

    fun openGovernmentExams() {
        onLeavingShell()
        val manager = GovernmentExamManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onReturnToShell()
        }
        manager.open()
    }

    fun openPublicService() {
        onLeavingShell()
        val manager = PublicServiceManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onReturnToShell()
        }
        manager.open()
    }

    fun openPrivateCareer() {
        onLeavingShell()
        val manager = PrivateCareerManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onReturnToShell()
        }
        manager.open()
    }

    fun openGeneralEmployment() {
        onLeavingShell()
        val manager = EmploymentManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onReturnToShell()
        }
        manager.open()
    }

    fun openPolitics() {
        onLeavingShell()
        val manager = PoliticalManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onRefreshShell()
        }
        manager.open()
    }

    fun openRelations() {
        onLeavingShell()
        val social = SocialManager(
            activity, save, engine.money, engine.age, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, "❤️ Made a relationship decision.")
        }
        social.open()
    }

    fun openActivities() {
        onLeavingShell()
        val social = SocialManager(
            activity, save, engine.money, engine.age, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, "🎯 Completed a lifestyle activity.")
        }
        social.showActivities()
    }

    fun openAssets() {
        onLeavingShell()
        val assets = AssetsManager(
            activity, save, engine.money
        ) { amount ->
            engine.money = amount.coerceAtLeast(0)
            engine.addLifeEvent("💰 Updated personal assets.")
            engine.saveGame()
        }
        assets.open()
    }

    fun openFinance() {
        if (financeManager == null) {
            financeManager = createFinanceManager()
        } else {
            financeManager?.setCash(engine.money.toLong())
        }
        financeManager?.show()
    }

    fun openFamily() {
        onLeavingShell()
        val fm = FamilyManager(
            activity, save, engine.money, engine.age, engine.happiness
        ) { newMoney, newHappiness ->
            engine.applyExternalDelta(newMoney, engine.health, newHappiness, null, "👨‍👩‍👧 Made a family decision.")
            onReturnToShell()
        }
        fm.open()
    }

    fun openHealth() {
        onLeavingShell()
        val hm = HealthManager(
            activity, save, engine.age, engine.money, engine.health
        ) { newMoney, newHealth, _, description ->
            engine.applyExternalDelta(newMoney, newHealth, engine.happiness, null, description)
            onReturnToShell()
        }
        hm.open()
    }

    fun openMentalHealth() {
        onLeavingShell()
        val mm = MentalHealthManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, _, _, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onReturnToShell()
        }
        mm.open()
    }

    fun openCrime() {
        onLeavingShell()
        val cm = CrimeManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onReturnToShell()
        }
        cm.open()
    }

    fun openMafiaEmpire() {
        onLeavingShell()
        val mm = MafiaManager(
            activity, save, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onRefreshShell()
        }
        mm.open()
    }

    fun openVehicle() {
        onLeavingShell()
        val vm = VehicleManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onReturnToShell()
        }
        vm.open()
    }

    fun openProperty() {
        onLeavingShell()
        val pm = PropertyManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onReturnToShell()
        }
        pm.setFinancialEventListener { category, amount, details, cashMovement ->
            if (cashMovement) {
                engine.money = (engine.money.toLong() + amount)
                    .coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
                engine.recordFinancialTransaction(category, amount, engine.money.toLong())
            } else {
                engine.recordFinancialAssetEvent(category, amount, details)
            }
        }
        pm.open()
    }

    fun openBusiness() {
        onLeavingShell()
        val bm = BusinessManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onReturnToShell()
        }
        bm.setFinancialEventListener { category, amount, details, cashMovement ->
            if (cashMovement) {
                engine.money = (engine.money.toLong() + amount)
                    .coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
                engine.recordFinancialTransaction(category, amount, engine.money.toLong())
            } else {
                engine.recordFinancialAssetEvent(category, amount, details)
            }
        }
        bm.open()
    }

    fun openStockMarket() {
        onLeavingShell()
        val sm = StockMarketManager(
            activity, save, engine.age, engine.money, engine.health, engine.happiness
        ) { newMoney, newHealth, newHappiness, description ->
            engine.applyExternalDelta(newMoney, newHealth, newHappiness, null, description)
            onReturnToShell()
        }
        sm.open()
    }
}
