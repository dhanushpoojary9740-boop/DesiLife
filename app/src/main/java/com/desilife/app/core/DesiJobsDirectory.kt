package com.desilife.app.core

import android.app.Activity
import android.content.SharedPreferences
import com.desilife.app.engine.DesiLifeProfile
import com.desilife.app.ui.DesiDialogChoice
import com.desilife.app.ui.DesiLiveHubAction
import com.desilife.app.ui.DesiLiveStatPill
import com.desilife.app.ui.DesiSoundFX
import com.desilife.app.ui.DesiTheme
import kotlin.math.roundToInt
import kotlin.random.Random

object DesiJobsDirectory {

    private data class JobSector(
        val id: String,
        val emoji: String,
        val name: String,
        val subtitle: String
    )

    private data class CareerDef(
        val id: String,
        val sectorId: String,
        val emoji: String,
        val baseTitle: String,
        val ladder: List<String>, // 5-tier promotion path
        val baseAnnualSalaryInr: Int,
        val reqEdu: String, // "NONE", "DEGREE", "MASTER"
        val minIntel: Int,
        val needsLicense: Boolean = false,
        val needsCleanRecord: Boolean = false
    )

    private data class FreelanceGig(
        val id: String,
        val emoji: String,
        val title: String,
        val minAge: Int,
        val payMin: Int,
        val payMax: Int,
        val stressGain: Int,
        val skillKey: String?,
        val needsLicense: Boolean = false
    )

    private val SECTORS = listOf(
        JobSector("MED", "🩺", "Medicine & Healthcare", "Doctors, Surgeons, Ayurveda, Dentists, Nurses & Vets"),
        JobSector("LAW", "⚖️", "Law, Justice & Policy", "Advocates, Judges, Forensics, Registrars & Policy"),
        JobSector("TECH", "💻", "Tech, AI & Engineering", "Android, AI/ML, Cyber, Robotics, Mechanical & Civil"),
        JobSector("FIN", "💰", "Finance, CA & Dalal Street", "CA, Investment Bankers, Brokers, Auditors & Actuaries"),
        JobSector("AVN", "✈️", "Aviation, Marine & Transport", "Airline Pilots, Merchant Navy, Loco Pilots & Drivers"),
        JobSector("TRD", "🏗️", "Skilled Trades & Crafts", "Goldsmiths, Mechanics, Electricians, Carpenters & Solar"),
        JobSector("HSP", "🍳", "Culinary, Hotels & Events", "Master Chefs, Dosa Masters, 5-Star Hotels & Weddings"),
        JobSector("ART", "🎨", "Creative, Media & Design", "Journalists, Authors, Architects, VFX & Photographers"),
        JobSector("EDU", "📚", "Education, Science & Research", "Professors, Principals, Archaeologists & Biologists"),
        JobSector("AGR", "🌾", "Agriculture, Rescue & Spiritual", "Coffee Planters, Agri-Tech, Priests, Rangers & NDRF")
    )

    // 100 Distinct Indian & Global Legal Full-Time Careers (10 per sector, each with a 5-step promotion ladder!)
    private val CAREERS = listOf(
        // 1. MEDICINE & HEALTHCARE (10)
        CareerDef("med_doc", "MED", "🩺", "Family Physician (MBBS)", listOf("Junior Resident", "Medical Officer", "Senior Physician", "Head of Medicine", "Chief Medical Director"), 9_00_000, "DEGREE", 72, needsCleanRecord = true),
        CareerDef("med_neuro", "MED", "🧠", "Neurosurgeon (MCh)", listOf("Surgical Intern", "Neuro Resident", "Consultant Surgeon", "Senior Neurosurgeon", "Director of Neurosurgery"), 22_00_000, "MASTER", 86, needsCleanRecord = true),
        CareerDef("med_cardio", "MED", "❤️", "Cardiovascular Specialist", listOf("Cardiac Tech", "Cardiology Fellow", "Interventional Specialist", "Senior Cardiologist", "Chief of Cardiac Sciences"), 15_00_000, "DEGREE", 76, needsCleanRecord = true),
        CareerDef("med_dentist", "MED", "🦷", "Dental Surgeon (BDS)", listOf("Dental Intern", "Associate Dentist", "Cosmetic Dentist", "Chief Orthodontist", "Dental Hospital Director"), 7_50_000, "DEGREE", 65),
        CareerDef("med_ayur", "MED", "🌿", "Ayurvedic Vaidya (BAMS)", listOf("Ayurveda Apprentice", "BAMS Physician", "Panchakarma Specialist", "Chief Vaidya", "Ayurveda Institute Dean"), 6_50_000, "DEGREE", 60),
        CareerDef("med_psych", "MED", "🧘", "Clinical Psychiatrist", listOf("Counseling Intern", "Mental Health Doctor", "Senior Psychiatrist", "Neuro-Psych Lead", "Chief Wellness Director"), 11_00_000, "MASTER", 76, needsCleanRecord = true),
        CareerDef("med_nurse", "MED", "🏥", "Registered Hospital Nurse", listOf("Staff Nurse", "ICU Critical Nurse", "Ward Matron", "Nursing Superintendent", "Chief Nursing Officer"), 4_20_000, "NONE", 48),
        CareerDef("med_pharm", "MED", "💊", "Clinical Pharmacist", listOf("Dispensing Pharmacist", "Hospital Pharmacist", "Pharma QA Lead", "Regulatory Manager", "VP Pharmaceutical Ops"), 5_20_000, "DEGREE", 58),
        CareerDef("med_vet", "MED", "🐾", "Veterinary Doctor", listOf("Clinic Vet", "Pet Surgeon", "Wildlife Vet Officer", "Senior Vet Specialist", "State Veterinary Director"), 6_80_000, "DEGREE", 64),
        CareerDef("med_physio", "MED", "🏃", "Sports Physiotherapist", listOf("Clinic Physio", "Rehab Specialist", "Pro Team Physio", "IPL Head Physio", "National Sports Med Chief"), 5_50_000, "DEGREE", 56),

        // 2. LAW, JUSTICE & POLICY (10)
        CareerDef("law_adv", "LAW", "⚖️", "High Court Advocate", listOf("Junior Chamber Counsel", "District Advocate", "High Court Counsel", "Senior Advocate", "Supreme Court Senior Counsel"), 8_50_000, "DEGREE", 70, needsCleanRecord = true),
        CareerDef("law_corp", "LAW", "📑", "Corporate M&A Lawyer", listOf("Legal Associate", "Senior Associate", "Principal Counsel", "Equity Partner", "Managing Law Partner"), 16_00_000, "DEGREE", 76, needsCleanRecord = true),
        CareerDef("law_judge", "LAW", "🏛️", "Judicial Magistrate / Judge", listOf("Civil Judge Jr. Div", "Chief Judicial Magistrate", "District Sessions Judge", "High Court Justice", "🇮🇳 Supreme Court Justice"), 18_00_000, "MASTER", 84, needsCleanRecord = true),
        CareerDef("law_for", "LAW", "🔬", "Forensic Crime Scientist", listOf("Lab Assistant", "Forensic Examiner", "DNA & Ballistics Lead", "Deputy Forensic Chief", "Director of Forensics"), 7_80_000, "DEGREE", 70, needsCleanRecord = true),
        CareerDef("law_reg", "LAW", "📜", "Land Registrar & Notary", listOf("Deed Writer", "Notary Public", "Sub-Registrar", "District Registrar", "Inspector General of Stamps"), 5_80_000, "NONE", 52, needsCleanRecord = true),
        CareerDef("law_para", "LAW", "📁", "Legal Clerk & Paralegal", listOf("Court Typist", "Junior Paralegal", "Litigation Coordinator", "Senior Case Manager", "Chief Court Administrator"), 3_60_000, "NONE", 45),
        CareerDef("law_ip", "LAW", "💡", "Patent & Tech IP Attorney", listOf("Patent Examiner", "IP Associate", "Tech Patent Counsel", "Global IP Director", "Chief Legal Officer"), 12_50_000, "DEGREE", 74, needsCleanRecord = true),
        CareerDef("law_hr", "LAW", "🕊️", "Human Rights Advocate", listOf("Field Legal Fellow", "PIL Counsel", "Civil Liberties Lead", "Commission Advisor", "National Rights Chairperson"), 6_50_000, "DEGREE", 66, needsCleanRecord = true),
        CareerDef("law_pol", "LAW", "📊", "Public Policy Analyst", listOf("Research Fellow", "Policy Associate", "Think-Tank Lead", "Ministry Policy Advisor", "NITI Chief Economist"), 10_50_000, "MASTER", 76),
        CareerDef("law_det", "LAW", "🔍", "Private Investigator", listOf("Field Scout", "Licensed PI", "Corporate Fraud Sleuth", "Agency Chief", "Elite Investigation Director"), 6_20_000, "NONE", 58),

        // 3. TECH, AI & ENGINEERING (10)
        CareerDef("tech_and", "TECH", "📱", "Android / Kotlin Developer", listOf("Junior Android Dev", "Mobile Engineer", "Senior Kotlin Architect", "Staff Mobile Lead", "VP of Engineering"), 11_00_000, "NONE", 62),
        CareerDef("tech_ai", "TECH", "🤖", "AI & Machine Learning Scientist", listOf("ML Engineer", "Applied AI Scientist", "LLM Research Lead", "Principal AI Architect", "Chief AI Officer"), 20_00_000, "DEGREE", 82),
        CareerDef("tech_game", "TECH", "🎮", "Video Game Developer", listOf("Gameplay Programmer", "Engine Developer", "Lead Game Designer", "Creative Director", "Studio Head"), 9_50_000, "NONE", 60),
        CareerDef("tech_cyb", "TECH", "🛡️", "Cybersecurity Architect", listOf("SOC Analyst", "Penetration Tester", "Security Architect", "Head of InfoSec", "Chief Information Security Officer"), 14_50_000, "DEGREE", 74, needsCleanRecord = true),
        CareerDef("tech_cloud", "TECH", "☁️", "Cloud & DevOps Engineer", listOf("Systems Admin", "Cloud DevOps Engineer", "Site Reliability Lead", "Principal Cloud Architect", "Chief Technology Officer"), 13_00_000, "DEGREE", 68),
        CareerDef("tech_mech", "TECH", "⚙️", "Mechanical & EV Engineer", listOf("Graduate Trainee", "Design Engineer", "EV Powertrain Lead", "Plant Chief Engineer", "VP Automotive R&D"), 8_50_000, "DEGREE", 64),
        CareerDef("tech_civil", "TECH", "🌉", "Civil & Metro Bridge Engineer", listOf("Site Junior Engineer", "Structural Engineer", "Metro Project Manager", "Chief Structural Architect", "Infra Managing Director"), 8_00_000, "DEGREE", 62),
        CareerDef("tech_chem", "TECH", "⚗️", "Chemical & Energy Engineer", listOf("Process Engineer", "Refinery Specialist", "Green Hydrogen Lead", "Operations Director", "Chief Energy Scientist"), 9_20_000, "DEGREE", 68),
        CareerDef("tech_robo", "TECH", "🦾", "Robotics & Drone Engineer", listOf("Embedded Engineer", "Drone Systems Dev", "Autonomous Lead", "Robotics Director", "DeepTech Chief Architect"), 12_50_000, "DEGREE", 74),
        CareerDef("tech_dba", "TECH", "🗄️", "Data & Cloud DBA", listOf("SQL Analyst", "Database Admin", "Data Platform Lead", "Enterprise Data Architect", "Chief Data Officer"), 9_80_000, "DEGREE", 64),

        // 4. FINANCE, CA & DALAL STREET (10)
        CareerDef("fin_ca", "FIN", "📒", "Chartered Accountant (CA)", listOf("Article Assistant", "Qualified CA", "Senior Tax Partner", "Audit Managing Partner", "Big-4 India Chairman"), 13_50_000, "DEGREE", 76, needsCleanRecord = true),
        CareerDef("fin_ib", "FIN", "🏦", "Dalal Street Investment Banker", listOf("IB Analyst", "IB Associate", "VP Investment Banking", "Executive Director", "Managing Director"), 21_00_000, "MASTER", 82, needsCleanRecord = true),
        CareerDef("fin_brk", "FIN", "📈", "Equity Stockbroker", listOf("Sub-Broker", "Registered Dealer", "Institutional Trader", "Desk Head", "Brokerage Managing Partner"), 10_00_000, "NONE", 62),
        CareerDef("fin_adv", "FIN", "💎", "Private Wealth Advisor", listOf("Relationship Manager", "Wealth Planner", "HNI Portfolio Lead", "Private Banking Head", "Chief Wealth Officer"), 9_50_000, "DEGREE", 66),
        CareerDef("fin_act", "FIN", "🧮", "Risk Actuary", listOf("Actuarial Analyst", "Pricing Specialist", "Chief Risk Modeller", "Appointed Actuary", "Chief Risk Officer"), 15_00_000, "DEGREE", 80),
        CareerDef("fin_aud", "FIN", "🔎", "Forensic & GST Auditor", listOf("Junior Auditor", "GST Compliance Officer", "Internal Audit Lead", "VP Internal Controls", "Chief Audit Executive"), 8_20_000, "DEGREE", 66, needsCleanRecord = true),
        CareerDef("fin_bnk", "FIN", "💳", "Retail Branch Banker", listOf("Bank Teller", "Loan Credit Officer", "Branch Manager", "Zonal Banking Head", "Executive Banking Director"), 6_50_000, "DEGREE", 58, needsCleanRecord = true),
        CareerDef("fin_ins", "FIN", "🛡️", "Insurance Underwriter", listOf("LIC / Policy Agent", "Claims Adjuster", "Senior Underwriter", "Regional Claims Head", "Chief Underwriting Officer"), 5_40_000, "NONE", 50),
        CareerDef("fin_quant", "FIN", "⚡", "Quantitative Algo Trader", listOf("Quant Junior", "Algo Strategist", "Senior Quant Trader", "Hedge Fund Principal", "Quant Fund Chief"), 24_00_000, "MASTER", 88),
        CareerDef("fin_fin", "FIN", "📊", "Corporate Finance Analyst", listOf("FP&A Junior", "Financial Analyst", "Finance Controller", "VP Finance", "Chief Financial Officer (CFO)"), 12_00_000, "DEGREE", 70),

        // 5. AVIATION, MARINE & TRANSPORT (10)
        CareerDef("avn_pilot", "AVN", "✈️", "Commercial Airline Pilot", listOf("Cadet Pilot", "Junior First Officer", "Senior First Officer", "Airline Captain", "Chief Fleet Examiner"), 24_00_000, "DEGREE", 74, needsLicense = true, needsCleanRecord = true),
        CareerDef("avn_crew", "AVN", "💺", "International Cabin Crew", listOf("Trainee Attendant", "Flight Attendant", "Lead Cabin Purser", "In-Flight Manager", "Director of Cabin Service"), 6_50_000, "NONE", 48),
        CareerDef("avn_atc", "AVN", "📡", "Air Traffic Controller (ATC)", listOf("ATC Trainee", "Tower Controller", "Radar Approach Lead", "Terminal ATC Chief", "National Airspace Director"), 13_50_000, "DEGREE", 78, needsCleanRecord = true),
        CareerDef("avn_navy", "AVN", "🚢", "Merchant Navy Officer", listOf("Deck Cadet", "Third Officer", "Chief Mate", "Master Mariner Captain", "Shipping Fleet Superintendent"), 18_50_000, "DEGREE", 68, needsCleanRecord = true),
        CareerDef("avn_loco", "AVN", "🚆", "Vande Bharat Loco Pilot", listOf("Assistant Loco Pilot", "Goods Loco Pilot", "Express Loco Pilot", "Vande Bharat Captain", "Chief Traction Inspector"), 8_40_000, "NONE", 58, needsCleanRecord = true),
        CareerDef("avn_truck", "AVN", "🚚", "National Highway Trucker", listOf("Helper Driver", "State Highway Trucker", "Heavy Container Driver", "Multi-Axle Fleet Lead", "Transport Logistics Boss"), 4_20_000, "NONE", 36, needsLicense = true),
        CareerDef("avn_cab", "AVN", "🚖", "City Auto & Cab Driver", listOf("Auto-Rickshaw Driver", "App Cab Partner", "Airport Executive Chauffeur", "VIP Luxury Chauffeur", "Fleet Operations Owner"), 3_40_000, "NONE", 30, needsLicense = true),
        CareerDef("avn_port", "AVN", "⚓", "Harbour & Port Logistics Officer", listOf("Dock Tally Clerk", "Container Coordinator", "Berth Operations Lead", "Port Operations Manager", "Port Trust Chairman"), 7_60_000, "DEGREE", 60),
        CareerDef("avn_ame", "AVN", "🔧", "Aircraft Maintenance Engineer", listOf("Hangar Apprentice", "Avionics Tech", "Licensed AME", "Chief Maintenance Lead", "VP Fleet Engineering"), 12_00_000, "DEGREE", 72, needsCleanRecord = true),
        CareerDef("avn_bus", "AVN", "🚌", "Volvo Intercity Bus Captain", listOf("City Bus Driver", "KSRTC Express Driver", "Airavat Volvo Captain", "Depot Safety Inspector", "Regional Transport Chief"), 4_60_000, "NONE", 40, needsLicense = true),

        // 6. SKILLED TRADES & CRAFTS (10)
        CareerDef("trd_gold", "TRD", "💎", "Master Goldsmith & Jeweller", listOf("Jewellery Apprentice", "Gold Artisan", "Diamond Setter", "Master Karigar", "Heritage Atelier Chief"), 6_40_000, "NONE", 48),
        CareerDef("trd_mech", "TRD", "🔧", "Auto & Superbike Mechanic", listOf("Garage Helper", "Two-Wheeler Mechanic", "Master Engine Tech", "Superbike Customizer", "Luxury Workshop Chief"), 4_50_000, "NONE", 42),
        CareerDef("trd_elec", "TRD", "💡", "Licensed Industrial Electrician", listOf("Wireman Helper", "Certified Electrician", "HT Substation Tech", "Electrical Contractor", "Grid Services Director"), 4_80_000, "NONE", 46, needsLicense = true),
        CareerDef("trd_carp", "TRD", "🪓", "Teakwood Master Carpenter", listOf("Woodshop Helper", "Furniture Carpenter", "Teakwood Carver", "Bespoke Interiors Artisan", "Heritage Millwork Chief"), 4_40_000, "NONE", 42),
        CareerDef("trd_plumb", "TRD", "🚿", "Plumbing & Hydro Specialist", listOf("Pipe Fitter", "Certified Plumber", "Commercial Hydro Tech", "MEP Site Supervisor", "Sanitary Engineering Head"), 4_00_000, "NONE", 38),
        CareerDef("trd_tail", "TRD", "🪡", "Bespoke Sherwani & Saree Tailor", listOf("Cutting Assistant", "Master Tailor", "Bridal Embroiderer", "Boutique Masterji", "Royal Atelier Director"), 4_60_000, "NONE", 44),
        CareerDef("trd_solar", "TRD", "☀️", "Rooftop Solar & EV Technician", listOf("Solar Installer", "Grid Inverter Tech", "Microgrid Specialist", "Clean Energy Lead", "Solar EPC Operations Head"), 5_60_000, "NONE", 52),
        CareerDef("trd_fore", "TRD", "🚧", "Construction Site Foreman", listOf("Mason / Labourer", "Site Supervisor", "Senior Site Foreman", "Projects Superintendent", "Contracting Chief"), 4_90_000, "NONE", 40),
        CareerDef("trd_smith", "TRD", "🔨", "Brass & Metalwork Artisan", listOf("Forge Helper", "Metal Blacksmith", "Temple Bell Caster", "Master Shilpi", "Heritage Craft Guild Head"), 4_30_000, "NONE", 44),
        CareerDef("trd_land", "TRD", "🌳", "Landscape & Garden Architect", listOf("Nursery Gardener", "Estate Landscaper", "Resort Grounds Designer", "Eco-Park Specialist", "Chief Landscape Director"), 4_70_000, "NONE", 46),

        // 7. CULINARY, HOTELS & EVENTS (10)
        CareerDef("hsp_chef", "HSP", "👨‍🍳", "Executive Indian Master Chef", listOf("Commis Cook", "Line Chef", "Sous Chef", "Executive Head Chef", "Michelin-Star Celebrity Chef"), 7_20_000, "NONE", 50),
        CareerDef("hsp_dosa", "HSP", "🥞", "Udupi Darshini Dosa Master", listOf("Kitchen Helper", "Tawa Cook", "Senior Dosa Master", "Head South-Indian Chef", "Culinary Chain Director"), 4_20_000, "NONE", 36),
        CareerDef("hsp_baker", "HSP", "🥐", "Artisan Baker & Mithai Halwai", listOf("Pastry Helper", "Mithai Halwai", "Head Patissier", "Artisan Bakery Master", "Luxury Confectionery Chief"), 4_60_000, "NONE", 42),
        CareerDef("hsp_hotel", "HSP", "🏨", "5-Star Luxury Hotel Manager", listOf("Front Desk Exec", "Guest Relations Lead", "Rooms Division Mgr", "General Manager", "VP Luxury Hospitality"), 9_60_000, "DEGREE", 62),
        CareerDef("hsp_bar", "HSP", "🍹", "Craft Mixologist & Bartender", listOf("Barback", "Lounge Bartender", "Head Mixologist", "Beverage Director", "Nightlife Hospitality Chief"), 5_20_000, "NONE", 44),
        CareerDef("hsp_wed", "HSP", "💐", "Big Fat Indian Wedding Planner", listOf("Event Coordinator", "Decor Stylist", "Lead Wedding Producer", "Luxury Destination Planner", "Celebrity Events Mogul"), 8_80_000, "NONE", 54),
        CareerDef("hsp_tour", "HSP", "🗺️", "Heritage & Safari Tour Guide", listOf("Local Guide", "Licensed Heritage Guide", "Luxury Tour Director", "Inbound Travel Head", "National Tourism Envoy"), 4_50_000, "NONE", 46),
        CareerDef("hsp_barista", "HSP", "☕", "Specialty Filter Kaapi Roaster", listOf("Cafe Barista", "Head Barista", "Estate Q-Grader", "Master Coffee Roaster", "Specialty Coffee Director"), 4_40_000, "NONE", 44),
        CareerDef("hsp_cater", "HSP", "🍛", "Royal Banquet Caterer", listOf("Banquet Server", "Catering Captain", "Banquet Operations Mgr", "Grand Feast Director", "Imperial Catering Chief"), 5_80_000, "NONE", 46),
        CareerDef("hsp_spa", "HSP", "💆", "Luxury Wellness Spa Therapist", listOf("Spa Trainee", "Ayurvedic Therapist", "Senior Wellness Coach", "Resort Spa Manager", "Director of Spa Retreats"), 4_80_000, "NONE", 44),

        // 8. CREATIVE, MEDIA & DESIGN (10)
        CareerDef("art_jour", "ART", "📰", "Investigative Journalist", listOf("Cub Reporter", "City Correspondent", "Investigative Editor", "Prime-Time Anchor", "Editor-in-Chief"), 7_80_000, "DEGREE", 66),
        CareerDef("art_auth", "ART", "✍️", "Bestselling Indian Author", listOf("Blog Writer", "Published Novelist", "Bestselling Author", "Literary Prize Winner", "Global Iconic Storyteller"), 6_20_000, "NONE", 64),
        CareerDef("art_arch", "ART", "🏛️", "Principal Architect", listOf("Junior Architect", "Project Architect", "Urban Design Lead", "Design Partner", "Starchitect Principal"), 10_50_000, "DEGREE", 72),
        CareerDef("art_uiux", "ART", "🎨", "Product UI/UX Designer", listOf("Graphic Junior", "UI/UX Designer", "Lead Product Designer", "Head of Design", "Chief Design Officer"), 10_20_000, "NONE", 60),
        CareerDef("art_int", "ART", "🛋️", "Luxury Interior Designer", listOf("Design Assistant", "Interior Stylist", "Villa Interior Lead", "Celebrity Homes Designer", "Boutique Design Principal"), 8_60_000, "NONE", 56),
        CareerDef("art_photo", "ART", "📸", "Wildlife & Wedding Photographer", listOf("Camera Assistant", "Pro Photographer", "Editorial Photo Artist", "National Geo Contributor", "Master Visual Director"), 6_40_000, "NONE", 50),
        CareerDef("art_vfx", "ART", "🎞️", "VFX & 3D Film Animator", listOf("Roto Artist", "3D Animator", "Senior VFX Compositor", "VFX Supervisor", "Global VFX Studio Director"), 9_00_000, "NONE", 62),
        CareerDef("art_choreo", "ART", "💃", "Bollywood Choreographer", listOf("Background Dancer", "Assistant Choreographer", "Stage Dance Director", "Film Song Choreographer", "Master Dance Icon"), 6_80_000, "NONE", 46),
        CareerDef("art_magic", "ART", "🎩", "Grand Stage Illusionist", listOf("Street Magician", "Club Illusionist", "TV Mentalist", "Arena Illusion Star", "World Grand Magician"), 5_60_000, "NONE", 54),
        CareerDef("art_dub", "ART", "🎙️", "Voiceover & Dubbing Artist", listOf("Radio Jingle Voice", "Anime & Ad Voice Artist", "Lead Film Dubbing Star", "Audiobook Icon", "Legendary Voice Director"), 5_80_000, "NONE", 48),

        // 9. EDUCATION, SCIENCE & RESEARCH (10)
        CareerDef("edu_teach", "EDU", "🏫", "School Teacher & Principal", listOf("Assistant Teacher", "Senior Subject Teacher", "Head of Department", "Vice Principal", "School Principal"), 5_20_000, "DEGREE", 60, needsCleanRecord = true),
        CareerDef("edu_prof", "EDU", "🎓", "University Professor & Dean", listOf("Guest Lecturer", "Assistant Professor", "Associate Professor", "Chair Professor", "University Vice-Chancellor"), 12_50_000, "MASTER", 80, needsCleanRecord = true),
        CareerDef("edu_arch", "EDU", "🏺", "ASI Archaeologist", listOf("Dig Field Intern", "Site Archaeologist", "Monument Conservator", "Superintending Archaeologist", "Director General ASI"), 8_40_000, "MASTER", 74),
        CareerDef("edu_mar", "EDU", "🐋", "Marine Biologist", listOf("Reef Diver Intern", "Ocean Researcher", "Coastal Marine Scientist", "Deep-Sea Lead", "Institute of Oceanography Chief"), 9_00_000, "MASTER", 76),
        CareerDef("edu_bio", "EDU", "🧬", "Biotechnologist & Vaccine Scientist", listOf("Lab Research Fellow", "Biotech Scientist", "Genomics Lead", "Clinical R&D Director", "Chief Bio-Innovation Officer"), 12_00_000, "DEGREE", 78),
        CareerDef("edu_env", "EDU", "🌍", "Climate & Environmental Scientist", listOf("Field Ecologist", "Climate Analyst", "Sustainability Lead", "UN Climate Delegate", "Chief Environmental Advisor"), 8_80_000, "DEGREE", 70),
        CareerDef("edu_mus", "EDU", "🦕", "National Museum Curator", listOf("Gallery Docent", "Exhibit Researcher", "Assistant Curator", "Chief Museum Curator", "National Heritage Director"), 6_60_000, "DEGREE", 64),
        CareerDef("edu_lib", "EDU", "📚", "Chief Archivist & Librarian", listOf("Library Clerk", "Digital Librarian", "Head Librarian", "University Chief Archivist", "National Library Director"), 5_40_000, "DEGREE", 60),
        CareerDef("edu_astro", "EDU", "🔭", "Astrophysicist (Observatory)", listOf("Telescope Fellow", "Observatory Scientist", "Radio Astronomy Lead", "Senior Astrophysicist", "Observatory Director"), 13_50_000, "MASTER", 86),
        CareerDef("edu_coach", "EDU", "📝", "IIT-JEE / UPSC Star Educator", listOf("Doubt Tutor", "Batch Faculty", "Senior Star Faculty", "Academic Director", "National Coaching Icon"), 11_50_000, "DEGREE", 74),

        // 10. AGRICULTURE, RESCUE & SPIRITUAL (10)
        CareerDef("agr_coffee", "AGR", "☕", "Estate Coffee & Spice Planter", listOf("Estate Supervisor", "Spice Cultivator", "Organic Estate Manager", "Specialty Exporter", "Western Ghats Planter Baron"), 7_40_000, "NONE", 46),
        CareerDef("agr_tech", "AGR", "🚜", "Modern Hydroponics Agri-Farmer", listOf("Farm Apprentice", "Polyhouse Farmer", "Precision Agri Specialist", "Agri-Export Cooperative Head", "National Krishi Ratna"), 6_20_000, "NONE", 48),
        CareerDef("agr_dairy", "AGR", "🐄", "Artisan A2 Dairy Farmer", listOf("Dairy Hand", "Farm Operator", "A2 Ghee Producer", "District Dairy Director", "State Dairy Federation Chief"), 5_40_000, "NONE", 42),
        CareerDef("agr_bee", "AGR", "🐝", "Wild Honey Beekeeper", listOf("Apiary Apprentice", "Forest Beekeeper", "Organic Honey Bottler", "Export Apiary Lead", "Master Apiculturist"), 4_80_000, "NONE", 42),
        CareerDef("agr_priest", "AGR", "🪔", "Temple Priest / Vedic Purohit", listOf("Vedic Pathshala Student", "Assistant Archaka", "Head Temple Purohit", "Chief Agama Scholar", "Respected Peetha Acharya"), 5_20_000, "NONE", 54, needsCleanRecord = true),
        CareerDef("agr_astro", "AGR", "🔮", "Royal Vedic Astrologer", listOf("Panchanga Reader", "Kundali Consultant", "Celebrity Jyotishi", "TV Horoscope Scholar", "Grand Vedic Acharya"), 6_50_000, "NONE", 56),
        CareerDef("agr_fire", "AGR", "🚒", "Firefighter & NDRF Rescuer", listOf("Fire Cadet", "Rescue Firefighter", "Station Fire Officer", "NDRF Disaster Commander", "Chief Fire & Rescue Officer"), 7_00_000, "NONE", 50, needsCleanRecord = true),
        CareerDef("agr_forest", "AGR", "🌲", "Forest Range Officer", listOf("Beat Forest Guard", "Forester", "Range Forest Officer", "Deputy Conservator", "Principal Chief Conservator"), 8_20_000, "DEGREE", 62, needsCleanRecord = true),
        CareerDef("agr_fish", "AGR", "🐟", "Deep-Sea Coastal Fisherman", listOf("Deckhand", "Trawler Helmsman", "Deep-Sea Boat Captain", "Seafood Export Agent", "Harbour Fisheries Chief"), 5_00_000, "NONE", 38),
        CareerDef("agr_tea", "AGR", "🍃", "Assam / Nilgiri Tea Taster", listOf("Garden Apprentice", "Leaf Quality Grader", "Master Tea Taster", "Auction House Buyer", "Tea Board Executive"), 8_60_000, "NONE", 58)
    )

    // 12 Flexible Part-Time & Freelance Gigs (Available from Age 15+ alongside School, College, or any Full-Time Job!)
    private val GIGS = listOf(
        FreelanceGig("gig_swiggy", "🛵", "Swiggy / Zomato Express Delivery", 18, 4_500, 14_000, 5, null, needsLicense = true),
        FreelanceGig("gig_tuition", "📖", "Home Tuition & Board Exam Tutor", 15, 3_500, 12_000, 3, "speaking"),
        FreelanceGig("gig_edit", "✂️", "Freelance Reels & YouTube Video Editor", 15, 6_000, 24_000, 4, "editing"),
        FreelanceGig("gig_code", "💻", "Freelance App / Website Bug Fix", 16, 10_000, 38_000, 5, "coding"),
        FreelanceGig("gig_barista", "☕", "Weekend Cafe Barista Shift", 16, 3_000, 8_500, 4, null),
        FreelanceGig("gig_pet", "🐾", "Neighbourhood Pet Walker & Groomer", 15, 2_500, 7_500, 1, null),
        FreelanceGig("gig_photo", "📸", "Wedding Candid Photographer Helper", 16, 5_500, 18_000, 4, "editing"),
        FreelanceGig("gig_emcee", "🎤", "Birthday & Sangeet Event Emcee", 17, 7_500, 26_000, 3, "speaking"),
        FreelanceGig("gig_data", "⌨️", "Remote Excel & Data Entry Sprint", 16, 4_000, 13_000, 4, "coding"),
        FreelanceGig("gig_gym", "🏋️", "Part-Time Gym Fitness Trainer", 18, 6_500, 19_000, 3, null),
        FreelanceGig("gig_cook", "🍛", "Homemade Tiffin & Cloud Kitchen Batch", 17, 5_000, 17_500, 4, "cooking"),
        FreelanceGig("gig_umpire", "🏏", "Weekend Turf Cricket Umpire & Scorer", 15, 3_000, 9_500, 2, "cricket")
    )

    // =========================================================================
    // STATE HELPERS (Synced with DesiCareerSuite & DesiEngine)
    // =========================================================================

    fun hasActiveJob(save: SharedPreferences): Boolean =
        !(save.getString("kt_dir_job_id", "") ?: "").isEmpty()

    private fun getActiveCareerDef(save: SharedPreferences): CareerDef? {
        val id = save.getString("kt_dir_job_id", "") ?: ""
        return CAREERS.firstOrNull { it.id == id }
    }

    fun getActiveJobTitle(save: SharedPreferences): String {
        val def = getActiveCareerDef(save) ?: return ""
        val tier = getActiveJobTier(save)
        return def.ladder.getOrElse(tier - 1) { def.baseTitle }
    }

    fun getActiveSectorName(save: SharedPreferences): String {
        val def = getActiveCareerDef(save) ?: return ""
        return SECTORS.firstOrNull { it.id == def.sectorId }?.name ?: def.sectorId
    }

    fun getActiveSectorId(save: SharedPreferences): String =
        getActiveCareerDef(save)?.sectorId ?: ""

    fun getActiveJobTier(save: SharedPreferences): Int =
        save.getInt("kt_dir_job_tier", 1).coerceIn(1, 5)

    fun getActiveAnnualSalary(save: SharedPreferences): Int =
        save.getInt("kt_dir_job_salary", 0).coerceAtLeast(0)

    fun getActiveMonthlySalary(save: SharedPreferences): Int =
        getActiveAnnualSalary(save) / 12

    fun getPerformance(save: SharedPreferences): Int =
        save.getInt("kt_dir_job_perf", 60).coerceIn(0, 100)

    fun getBossBond(save: SharedPreferences): Int =
        save.getInt("kt_dir_job_boss", 60).coerceIn(0, 100)

    fun getTeamBond(save: SharedPreferences): Int =
        save.getInt("kt_dir_job_team", 65).coerceIn(0, 100)

    fun getTenureYears(save: SharedPreferences): Int =
        save.getInt("kt_dir_job_years", 0).coerceAtLeast(0)

    fun getWeeklyHours(save: SharedPreferences): Int =
        save.getInt("kt_dir_job_hours", 40).coerceIn(30, 65)

    fun getTotalGigsDone(save: SharedPreferences): Int =
        save.getInt("kt_gig_total_done", 0).coerceAtLeast(0)

    fun getJobsHeldCount(save: SharedPreferences): Int =
        save.getInt("kt_dir_jobs_held_cnt", 0).coerceAtLeast(0)

    fun getHighestTierReached(save: SharedPreferences): Int =
        save.getInt("kt_dir_max_tier", 0).coerceIn(0, 5)

    fun clearActiveDirectoryJob(save: SharedPreferences) {
        save.edit()
            .putString("kt_dir_job_id", "")
            .putInt("kt_dir_job_salary", 0)
            .apply()
    }

    fun getDirectorySummary(save: SharedPreferences): String {
        val def = getActiveCareerDef(save)
        return if (def == null) {
            "100+ Legal Careers across 10 Sectors • Live Interviews, 5-Tier Ladders & Pensions!"
        } else {
            "${def.emoji} ${getActiveJobTitle(save)} (Tier ${getActiveJobTier(save)}/5) • ${DesiLifeProfile.formatInr(getActiveAnnualSalary(save).toLong())}/yr"
        }
    }

    // =========================================================================
    // 1. MAIN ENTRY: ACTIVE WORKPLACE COMMAND OR 100+ CAREERS BROWSER
    // =========================================================================

    fun openAllJobsDirectoryHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "All Legal Careers & Workplace")) return
        if (engine.age < 18) {
            DesiTheme.showInfoSheet(
                activity,
                "🌐 100+ Legal Careers",
                "Full-time legal careers unlock at age 18!\n\nTap 'Part-Time & Freelance Gigs' (Age 15+) to start earning cash right now."
            )
            return
        }

        if (hasActiveJob(engine.save)) {
            openActiveWorkplaceHub(activity, engine, onShellSync)
        } else {
            openSectorBrowser(activity, engine, onShellSync)
        }
    }

    fun openSectorBrowser(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "100+ Indian & Global Careers")) return
        val choices = SECTORS.map { sec ->
            val count = CAREERS.count { it.sectorId == sec.id }
            DesiDialogChoice(sec.emoji, "${sec.name} ($count Jobs)", sec.subtitle) {
                openJobsInSector(activity, engine, sec, onShellSync)
            }
        }
        DesiTheme.showChoiceSheet(
            activity,
            "🌐 100+ LEGAL CAREERS DIRECTORY",
            "Choose an industry sector • Interviews, 5-step promotion ladders, bosses, hours & pensions!",
            choices
        )
    }

    private fun openJobsInSector(
        activity: Activity,
        engine: DesiEngine,
        sector: JobSector,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val jobs = CAREERS.filter { it.sectorId == sector.id }
        val choices = jobs.map { job ->
            val eduOk = when (job.reqEdu) {
                "MASTER" -> engine.masterCompleted
                "DEGREE" -> engine.degreeCompleted || engine.masterCompleted
                else -> true
            }
            val intelOk = engine.intelligence >= job.minIntel
            val dlOk = !job.needsLicense || DesiDrivingAcademy.hasLicense(save)
            val recOk = !job.needsCleanRecord || !DesiWorldSync.hasCriminalRecord(save)
            val eligible = eduOk && intelOk && dlOk && recOk

            val reqParts = mutableListOf<String>()
            if (job.reqEdu == "DEGREE") reqParts.add("Degree")
            if (job.reqEdu == "MASTER") reqParts.add("Master's/PG")
            reqParts.add("Smarts ${job.minIntel}%+")
            if (job.needsLicense) reqParts.add("RTO DL")
            if (job.needsCleanRecord) reqParts.add("Clean Record")

            val estAnnual = (job.baseAnnualSalaryInr * DesiWorldSync.getEducationSalaryMultiplier(engine)).roundToInt()
            val reqText = reqParts.joinToString(", ")
            val lockTag = if (eligible) "✓" else "🔒"
            val sub = "${DesiLifeProfile.formatInr(estAnnual.toLong())}/yr • $reqText $lockTag"

            DesiDialogChoice(job.emoji, job.baseTitle, sub) {
                when {
                    !recOk -> {
                        DesiSoundFX.alert()
                        DesiTheme.showInfoSheet(activity, "🚨 Background Check Failed", "${job.baseTitle} requires a clean legal record. Clear your record at the High Court Hub first!")
                    }
                    !eduOk -> {
                        DesiSoundFX.alert()
                        val degNeeded = if (job.reqEdu == "MASTER") "a Postgraduate degree" else "an Undergraduate degree"
                        DesiTheme.showInfoSheet(activity, "🎓 Qualification Needed", "${job.baseTitle} requires completing $degNeeded first!")
                    }
                    !dlOk -> {
                        DesiSoundFX.alert()
                        DesiTheme.showInfoSheet(activity, "🪪 RTO License Needed", "${job.baseTitle} requires passing your RTO Driving Test in Highway Racing first!")
                    }
                    !intelOk -> {
                        DesiSoundFX.alert()
                        DesiTheme.showInfoSheet(activity, "🧠 More Smarts Needed", "${job.baseTitle} requires at least ${job.minIntel}% Intelligence (Current: ${engine.intelligence}%).")
                    }
                    else -> {
                        launchJobInterview(activity, engine, job, estAnnual, onShellSync)
                    }
                }
            }
        }
        DesiTheme.showChoiceSheet(
            activity,
            "${sector.emoji} ${sector.name.uppercase()}",
            "Tap any career to sit for a live Indian hiring interview!",
            choices
        )
    }

    private fun launchJobInterview(
        activity: Activity,
        engine: DesiEngine,
        job: CareerDef,
        offeredAnnualSalary: Int,
        onShellSync: () -> Unit
    ) {
        val prompts = listOf(
            "Interviewer asks: 'Why should we hire you as our new ${job.ladder.first()} ahead of 50 other applicants?'",
            "Panel asks: 'What would you do if a critical deadline in ${job.baseTitle} suddenly moved up by 48 hours?'",
            "HR asks: 'Tell us your biggest strength as a ${job.baseTitle} candidate.'"
        )
        val q = prompts.random()

        val choices = listOf(
            DesiDialogChoice("🧠", "Give a crisp, structured answer backed by real examples", "Highest success rate — scales with Intelligence & Smarts") {
                resolveInterview(activity, engine, job, offeredAnnualSalary, approachBonus = 22, onShellSync = onShellSync)
            },
            DesiDialogChoice("✨", "Charm the panel with warm confidence & team spirit", "Strong boost from Looks, Fame & Karma") {
                resolveInterview(activity, engine, job, offeredAnnualSalary, approachBonus = 14 + engine.getLooks() / 10, onShellSync = onShellSync)
            },
            DesiDialogChoice("💰", "Ask boldly for a +15% higher starting salary package", "Riskier interview, but locks +15% higher pay if hired!") {
                resolveInterview(activity, engine, job, (offeredAnnualSalary * 1.15).roundToInt(), approachBonus = -5, onShellSync = onShellSync)
            }
        )
        DesiTheme.showChoiceSheet(
            activity,
            "🎤 LIVE INTERVIEW — ${job.baseTitle.uppercase()}",
            q,
            choices
        )
    }

    private fun resolveInterview(
        activity: Activity,
        engine: DesiEngine,
        job: CareerDef,
        annualSalary: Int,
        approachBonus: Int,
        onShellSync: () -> Unit
    ) {
        val save = engine.save
        val speakLv = DesiRealismManager.getSkillLevel(save, "speaking")
        val passChance = (54 + engine.intelligence / 4 + speakLv * 3 + approachBonus).coerceIn(28, 96)

        if (Random.nextInt(100) < passChance) {
            // Cleanly clear conflicting regular jobs in DesiCareerSuite so 1 player has 1 regular full-time job!
            DesiCareerSuite.clearAllRegularJobsForSwitch(save)
            val signingBonus = (annualSalary / 12).coerceAtLeast(15_000)
            save.edit()
                .putString("kt_dir_job_id", job.id)
                .putInt("kt_dir_job_tier", 1)
                .putInt("kt_dir_job_salary", annualSalary)
                .putInt("kt_dir_job_perf", 66)
                .putInt("kt_dir_job_boss", 64)
                .putInt("kt_dir_job_team", 68)
                .putInt("kt_dir_job_years", 0)
                .putInt("kt_dir_job_hours", 40)
                .putInt("kt_dir_jobs_held_cnt", getJobsHeldCount(save) + 1)
                .putInt("kt_dir_max_tier", maxOf(getHighestTierReached(save), 1))
                .apply()

            engine.applyDelta(
                cashDelta = signingBonus,
                happinessDelta = 12,
                fameDelta = if (annualSalary >= 15_00_000) 4 else 1,
                logText = "${job.emoji} Aced the interview! Hired as ${job.ladder.first()} (${job.baseTitle}) at ${DesiLifeProfile.formatInr(annualSalary.toLong())}/yr!",
                celebrate = "OFFER LETTER SIGNED!"
            )
            onShellSync()
            openActiveWorkplaceHub(activity, engine, onShellSync)
        } else {
            DesiSoundFX.alert()
            engine.applyDelta(
                happinessDelta = -3,
                stressDelta = 3,
                logText = "📝 Interviewed for ${job.baseTitle} — didn't make the final shortlist this round."
            )
            DesiTheme.showInfoSheet(
                activity,
                "Interview Feedback",
                "Tough competition for ${job.baseTitle}! Boost your Speaking skill or Smarts and reapply anytime."
            )
            onShellSync()
        }
    }

    // =========================================================================
    // 2. DEEP ACTIVE WORKPLACE HUB (Hours, Boss, Coworkers, Raises, Promotions, Leave, Pension!)
    // =========================================================================

    fun openActiveWorkplaceHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        val save = engine.save
        val def = getActiveCareerDef(save) ?: run {
            openSectorBrowser(activity, engine, onShellSync)
            return
        }

        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "${def.emoji} ${getActiveJobTitle(save).uppercase()}",
            subtitleProvider = {
                val tier = getActiveJobTier(save)
                "${getActiveSectorName(save)} • Tier $tier/5 • Tenure: ${getTenureYears(save)}y • Schedule: ${getWeeklyHours(save)}h/wk"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("💰 Pay/yr", DesiLifeProfile.formatInr(getActiveAnnualSalary(save).toLong()), DesiTheme.GOLD),
                    DesiLiveStatPill("📈 Perf", "${getPerformance(save)}%", if (getPerformance(save) >= 75) DesiTheme.STAT_HAPPY else DesiTheme.STAT_SMARTS),
                    DesiLiveStatPill("🤝 Boss/Team", "${getBossBond(save)}/${getTeamBond(save)}", DesiTheme.STAT_LOOKS)
                )
            },
            actionsProvider = {
                val tier = getActiveJobTier(save)
                val sal = getActiveAnnualSalary(save)
                val perf = getPerformance(save)
                val boss = getBossBond(save)
                val team = getTeamBond(save)
                val hrs = getWeeklyHours(save)
                val tenure = getTenureYears(save)
                val list = mutableListOf<DesiLiveHubAction>()

                // 1. Adjust Weekly Work Hours
                val nextHrs = when (hrs) {
                    30 -> 40
                    40 -> 55
                    55 -> 65
                    else -> 30
                }
                val hrsNote = when (hrs) {
                    30 -> "Chill Mode (Stress -6/yr, slower promotions)"
                    40 -> "Balanced Standard Week"
                    55 -> "Hustle Mode (+10 Perf/yr, Stress +5/yr)"
                    else -> "Extreme Grind (+18 Perf/yr, Stress +11/yr)"
                }
                list.add(
                    DesiLiveHubAction("⏱️", "Weekly Hours: ${hrs}h/wk → Tap for ${nextHrs}h/wk", hrsNote) {
                        save.edit().putInt("kt_dir_job_hours", nextHrs).apply()
                        "⏱️ Work schedule updated to ${nextHrs}h/week!"
                    }
                )

                // 2. Work Harder & Lead Initiative
                list.add(
                    DesiLiveHubAction(
                        "🔥",
                        "Work Harder & Lead High-Priority Task",
                        "Perf +14%, Boss +6%, Stress +6% • Chance of Spot Bonus! (${2 - save.getInt("kt_dir_hard_yr", 0)}/2 left)"
                    ) {
                        val used = save.getInt("kt_dir_hard_yr", 0)
                        if (used >= 2) {
                            DesiSoundFX.alert()
                            "⏳ Already pushed 2 overtime initiatives this year. Rest up!"
                        } else {
                            val np = (perf + 14).coerceAtMost(100)
                            val nb = (boss + 6).coerceAtMost(100)
                            save.edit()
                                .putInt("kt_dir_job_perf", np)
                                .putInt("kt_dir_job_boss", nb)
                                .putInt("kt_dir_hard_yr", used + 1)
                                .apply()
                            val spotBonus = if (Random.nextInt(100) < 48) (sal / 18).coerceIn(5_000, 1_20_000) else 0
                            val bonusNote = if (spotBonus > 0) ", Spot Bonus: +${DesiLifeProfile.formatInr(spotBonus.toLong())}" else ""
                            val projLog = "🔥 Led a flagship project as ${getActiveJobTitle(save)} (Perf: $np%$bonusNote)."
                            engine.applyDelta(
                                cashDelta = spotBonus,
                                stressDelta = 6,
                                happinessDelta = 4,
                                logText = projLog
                            )
                            onShellSync()
                            if (spotBonus > 0) "🔥 Outstanding! Spot Bonus +${DesiLifeProfile.formatInr(spotBonus.toLong())} • Perf $np%!"
                            else "🔥 Management noticed your grit! Performance rose to $np%."
                        }
                    }
                )

                // 3. Coworker Chai & Bonding
                list.add(
                    DesiLiveHubAction("☕", "Chai Break & Lunch with Coworkers (₹500)", "Team Bond +14%, Happy +6%, Stress -7%") {
                        if (engine.money < 500) {
                            DesiSoundFX.alert()
                            "⚠️ Office lunch & filter coffee costs ₹500 cash."
                        } else {
                            val nt = (team + 14).coerceAtMost(100)
                            save.edit().putInt("kt_dir_job_team", nt).apply()
                            engine.applyDelta(cashDelta = -500, happinessDelta = 6, stressDelta = -7, logText = "☕ Bonded with coworkers at work (Team Bond: $nt%).")
                            onShellSync()
                            "☕ Great office camaraderie! Team Bond rose to $nt%."
                        }
                    }
                )

                // 4. Meet Boss & Pitch Ideas
                list.add(
                    DesiLiveHubAction("🤝", "1-on-1 Review & Pitch Ideas to Boss", "Boss Bond +12% (requires decent Performance)") {
                        if (save.getBoolean("kt_dir_boss_yr", false)) {
                            DesiSoundFX.alert()
                            "⏳ Already met your boss for this year's review!"
                        } else {
                            save.edit().putBoolean("kt_dir_boss_yr", true).apply()
                            if (perf >= 40) {
                                val nb = (boss + 14).coerceAtMost(100)
                                save.edit().putInt("kt_dir_job_boss", nb).apply()
                                engine.applyDelta(happinessDelta = 5, logText = "🤝 Impressed your manager with sharp ideas (Boss Bond: $nb%).")
                                onShellSync()
                                "🤝 Your boss loved your roadmap! Boss Bond jumped to $nb%."
                            } else {
                                val nb = (boss - 8).coerceAtLeast(10)
                                save.edit().putInt("kt_dir_job_boss", nb).apply()
                                engine.applyDelta(stressDelta = 5, logText = "😬 Boss asked you to fix low performance before pitching new ideas.")
                                onShellSync()
                                "😬 Boss pointed at your low Performance ($perf%). Work harder first!"
                            }
                        }
                    }
                )

                // 5. Negotiate Raise (+15%)
                list.add(
                    DesiLiveHubAction(
                        "💰",
                        "Negotiate Annual Salary Raise (+15%)",
                        if (save.getBoolean("kt_dir_raise_yr", false)) "⏳ Already negotiated pay this year"
                        else "Needs Perf 70%+ & Boss Bond 60%+ (Current: $perf% / $boss%)"
                    ) {
                        when {
                            save.getBoolean("kt_dir_raise_yr", false) -> {
                                DesiSoundFX.alert()
                                "⏳ Already negotiated your salary this year. Age up!"
                            }
                            perf < 70 || boss < 60 -> {
                                DesiSoundFX.alert()
                                "⚠️ Reach 70%+ Performance and 60%+ Boss Bond before asking for a raise!"
                            }
                            else -> {
                                val newSal = (sal * 1.15).roundToInt().coerceAtMost(5_00_00_000)
                                save.edit()
                                    .putInt("kt_dir_job_salary", newSal)
                                    .putBoolean("kt_dir_raise_yr", true)
                                    .apply()
                                engine.applyDelta(
                                    happinessDelta = 10,
                                    logText = "💰 Negotiated a +15% salary hike as ${getActiveJobTitle(save)}! New package: ${DesiLifeProfile.formatInr(newSal.toLong())}/yr.",
                                    celebrate = "+15% SALARY HIKE!"
                                )
                                onShellSync()
                                "🎉 Raise Approved! New annual pay: ${DesiLifeProfile.formatInr(newSal.toLong())}/yr!"
                            }
                        }
                    }
                )

                // 6. Apply for Promotion (5-Tier Ladder!)
                if (tier < 5) {
                    val nextTitle = def.ladder.getOrElse(tier) { "Senior Lead" }
                    list.add(
                        DesiLiveHubAction(
                            "📈",
                            "Apply for Promotion → $nextTitle (Tier ${tier + 1}/5)",
                            "Needs Perf 80%+ & Boss 55%+ • +35% Pay Jump!"
                        ) {
                            if (perf < 80 || boss < 55) {
                                DesiSoundFX.alert()
                                "⚠️ Promotion to $nextTitle needs 80%+ Performance & 55%+ Boss Bond!"
                            } else {
                                val newTier = tier + 1
                                val newSal = (sal * 1.35).roundToInt().coerceAtMost(8_00_00_000)
                                save.edit()
                                    .putInt("kt_dir_job_tier", newTier)
                                    .putInt("kt_dir_job_salary", newSal)
                                    .putInt("kt_dir_job_perf", 65)
                                    .putInt("kt_dir_max_tier", maxOf(getHighestTierReached(save), newTier))
                                    .apply()
                                if (newTier == 5) {
                                    DesiWorldSync.pushBreakingHeadline(
                                        save,
                                        "🏆 CAREER PINNACLE: ${engine.playerName.uppercase()} APPOINTED ${nextTitle.uppercase()}!"
                                    )
                                }
                                engine.applyDelta(
                                    cashDelta = newSal / 12,
                                    fameDelta = if (newTier == 5) 14 else 4,
                                    happinessDelta = 15,
                                    logText = "📈 PROMOTED to $nextTitle (Tier $newTier/5 • ${DesiLifeProfile.formatInr(newSal.toLong())}/yr)!",
                                    celebrate = if (newTier == 5) "👑 EXECUTIVE PINNACLE!" else "PROMOTED!"
                                )
                                onShellSync()
                                "🎉 PROMOTED to $nextTitle at ${DesiLifeProfile.formatInr(newSal.toLong())}/yr!"
                            }
                        }
                    )
                }

                // 7. Professional Workshop (₹8,000 strict cash check!)
                list.add(
                    DesiLiveHubAction("📚", "Industry Certification Workshop (₹8,000)", "Perf +10%, Boss +6%, Smarts +4%") {
                        if (engine.money < 8_000) {
                            DesiSoundFX.alert()
                            "⚠️ Professional certification workshop costs ₹8,000 cash."
                        } else {
                            val np = (perf + 10).coerceAtMost(100)
                            val nb = (boss + 6).coerceAtMost(100)
                            save.edit().putInt("kt_dir_job_perf", np).putInt("kt_dir_job_boss", nb).apply()
                            engine.applyDelta(cashDelta = -8_000, intelDelta = 4, logText = "📚 Earned an advanced ${getActiveSectorName(save)} certification.")
                            onShellSync()
                            "📚 Certified! Performance $np%, Smarts +4%."
                        }
                    }
                )

                // 8. Paid Annual Leave
                list.add(
                    DesiLiveHubAction("🌴", "Take Paid Annual Leave / Wellness Break (Free)", "Once/yr • Stress -18%, Health +6%, Happy +10%") {
                        if (save.getBoolean("kt_dir_leave_yr", false)) {
                            DesiSoundFX.alert()
                            "⏳ Already used this year's paid annual leave!"
                        } else {
                            save.edit().putBoolean("kt_dir_leave_yr", true).apply()
                            engine.applyDelta(stressDelta = -18, healthDelta = 6, happinessDelta = 10, logText = "🌴 Took refreshing paid annual leave from ${getActiveJobTitle(save)}.")
                            onShellSync()
                            "🌴 Fully recharged! Stress -18%, Health +6%, Happy +10%."
                        }
                    }
                )

                // 9. Whistleblow / Ethics Report
                list.add(
                    DesiLiveHubAction("⚖️", "Audit & Report Workplace Misconduct (1/yr)", "Karma +14%, Fame +5%, chance of whistleblower reward!") {
                        if (save.getBoolean("kt_dir_ethics_yr", false)) {
                            DesiSoundFX.alert()
                            "⏳ Already completed your annual workplace ethics audit."
                        } else {
                            save.edit().putBoolean("kt_dir_ethics_yr", true).apply()
                            val reward = if (Random.nextInt(100) < 42) Random.nextInt(50_000, 2_20_000) else 0
                            val rewardNote = if (reward > 0) " (Whistleblower Award: +${DesiLifeProfile.formatInr(reward.toLong())})" else ""
                            val ethLog = "⚖️ Exposed workplace irregularities cleanly$rewardNote!"
                            engine.applyDelta(
                                cashDelta = reward,
                                karmaDelta = 14,
                                fameDelta = 5,
                                happinessDelta = 6,
                                logText = ethLog
                            )
                            onShellSync()
                            if (reward > 0) "⚖️ Honoured for integrity! Awarded ${DesiLifeProfile.formatInr(reward.toLong())} & Karma +14."
                            else "⚖️ Clean ethical stand! Karma +14, Fame +5."
                        }
                    }
                )

                // 10. Browse Other 100+ Careers
                list.add(
                    DesiLiveHubAction("🌐", "Browse All 100+ Legal Careers (Switch Path)", "Explore Medicine, Law, Tech, Aviation, Trades & more") {
                        openSectorBrowser(activity, engine, onShellSync)
                        "🌐 Opening 100+ Indian & Global Careers Directory..."
                    }
                )

                // 11. Retire with Pension or Resign
                if (tenure >= 10 || engine.age >= 58) {
                    val pension = (sal * 0.45).roundToInt().coerceAtLeast(1_80_000)
                    list.add(
                        DesiLiveHubAction("🏖️", "Retire with Lifetime Pension (${DesiLifeProfile.formatInr(pension.toLong())}/yr)", "Earned after $tenure yr(s) of dedicated service!") {
                            val prevPen = save.getInt("kt_dir_pension_yr", 0)
                            save.edit()
                                .putInt("kt_dir_pension_yr", maxOf(prevPen, pension))
                                .apply()
                            clearActiveDirectoryJob(save)
                            engine.applyDelta(
                                happinessDelta = 16,
                                stressDelta = -22,
                                karmaDelta = 6,
                                logText = "🏖️ Retired honourably from ${def.baseTitle} with a ${DesiLifeProfile.formatInr(pension.toLong())}/yr lifetime pension!",
                                celebrate = "HAPPY RETIREMENT!"
                            )
                            onShellSync()
                            "🏖️ Golden retirement! Lifetime pension of ${DesiLifeProfile.formatInr(pension.toLong())}/yr locked in."
                        }
                    )
                } else {
                    list.add(
                        DesiLiveHubAction("🚪", "Resign from ${getActiveJobTitle(save)}", "Leave cleanly (Retire with Pension unlocks at 10 yrs tenure or Age 58)") {
                            clearActiveDirectoryJob(save)
                            engine.applyDelta(stressDelta = -10, logText = "🚪 Resigned from ${def.baseTitle}.")
                            onShellSync()
                            "Resigned cleanly from ${def.baseTitle}."
                        }
                    )
                }

                list
            },
            onClose = { onShellSync() }
        )
    }

    // =========================================================================
    // 3. PART-TIME & FREELANCE GIGS HUB (Age 15+, Stackable alongside School/College/Jobs!)
    // =========================================================================

    fun openPartTimeAndFreelanceHub(activity: Activity, engine: DesiEngine, onShellSync: () -> Unit) {
        if (!DesiWorldSync.guardFreeCitizen(activity, engine, "Part-Time & Freelance Gigs")) return
        if (engine.age < 15) {
            DesiTheme.showInfoSheet(activity, "⚡ Part-Time & Freelance Gigs", "Part-time jobs & freelance gigs unlock at age 15!")
            return
        }

        val save = engine.save
        DesiTheme.showLiveActionHub(
            activity = activity,
            title = "⚡ PART-TIME & FREELANCE GIGS",
            subtitleProvider = {
                "Earn extra cash alongside school, college or any job • Gigs yr: ${save.getInt("kt_gig_yr_cnt", 0)}/4"
            },
            statsProvider = {
                listOf(
                    DesiLiveStatPill("⚡ Gigs", "${getTotalGigsDone(save)} Done", DesiTheme.GOLD),
                    DesiLiveStatPill("💰 Cash", DesiLifeProfile.formatInr(engine.money.toLong()), DesiTheme.STAT_HAPPY),
                    DesiLiveStatPill("🌿 Stress", "${engine.getStress()}%", DesiTheme.SAFFRON)
                )
            },
            actionsProvider = {
                val yrCnt = save.getInt("kt_gig_yr_cnt", 0)
                GIGS.map { gig ->
                    val ageOk = engine.age >= gig.minAge
                    val dlOk = !gig.needsLicense || DesiDrivingAcademy.hasLicense(save)
                    val skillLv = gig.skillKey?.let { DesiRealismManager.getSkillLevel(save, it) } ?: 0
                    val mult = (1.0 + skillLv * 0.14) * DesiEconomyNewsEngine.getPhase(save).hustleMultiplier
                    val estMax = (gig.payMax * mult).roundToInt()
                    val sub = when {
                        !ageOk -> "🔒 Unlocks at Age ${gig.minAge}"
                        !dlOk -> "🔒 Requires RTO Driving License (Highway Racing)"
                        yrCnt >= 4 -> "⏳ Max 4 freelance gigs per year — age up!"
                        else -> "Pay: up to ${DesiLifeProfile.formatInr(estMax.toLong())} • Stress +${gig.stressGain}%"
                    }
                    DesiLiveHubAction(gig.emoji, gig.title, sub) {
                        when {
                            !ageOk -> {
                                DesiSoundFX.alert()
                                "🔒 ${gig.title} unlocks at Age ${gig.minAge}."
                            }
                            !dlOk -> {
                                DesiSoundFX.alert()
                                "🪪 Pass the RTO Driving Test in Highway Racing first!"
                            }
                            yrCnt >= 4 -> {
                                DesiSoundFX.alert()
                                "⏳ Already worked 4 part-time/freelance gigs this year. Age up!"
                            }
                            else -> {
                                val raw = Random.nextInt(gig.payMin, gig.payMax + 1)
                                val earned = (raw * mult).roundToInt()
                                save.edit()
                                    .putInt("kt_gig_yr_cnt", yrCnt + 1)
                                    .putInt("kt_gig_total_done", getTotalGigsDone(save) + 1)
                                    .apply()
                                engine.applyDelta(
                                    cashDelta = earned,
                                    stressDelta = gig.stressGain,
                                    intelDelta = if (gig.skillKey != null) 1 else 0,
                                    happinessDelta = 3,
                                    logText = "${gig.emoji} Completed gig: ${gig.title} (+${DesiLifeProfile.formatInr(earned.toLong())})."
                                )
                                onShellSync()
                                "💰 Gig paid +${DesiLifeProfile.formatInr(earned.toLong())}!"
                            }
                        }
                    }
                }
            },
            onClose = { onShellSync() }
        )
    }

    // =========================================================================
    // 4. ANNUAL BIRTHDAY UPDATE (Salary, Hours Stress/Perf Effect, Tenure & Pension!)
    // =========================================================================

    fun onAnnualUpdate(engine: DesiEngine) {
        val save = engine.save
        save.edit()
            .putInt("kt_dir_hard_yr", 0)
            .putBoolean("kt_dir_boss_yr", false)
            .putBoolean("kt_dir_raise_yr", false)
            .putBoolean("kt_dir_leave_yr", false)
            .putBoolean("kt_dir_ethics_yr", false)
            .putInt("kt_gig_yr_cnt", 0)
            .apply()

        val pension = save.getInt("kt_dir_pension_yr", 0)
        if (pension > 0) {
            engine.money = (engine.money.toLong() + pension).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("🏖️ Career retirement pension credited: +${DesiLifeProfile.formatInr(pension.toLong())}.")
        }

        if (!hasActiveJob(save) || DesiWorldSync.isJailed(save)) return
        val def = getActiveCareerDef(save) ?: return

        val sal = getActiveAnnualSalary(save)
        val hrs = getWeeklyHours(save)
        val perfDelta = when (hrs) {
            30 -> -4
            40 -> 3
            55 -> 10
            else -> 17
        }
        val stressDelta = when (hrs) {
            30 -> -6
            40 -> 0
            55 -> 5
            else -> 11
        }
        val newPerf = (getPerformance(save) + perfDelta).coerceIn(10, 100)
        val newYears = getTenureYears(save) + 1

        save.edit()
            .putInt("kt_dir_job_perf", newPerf)
            .putInt("kt_dir_job_years", newYears)
            .putInt("kt_cibil_score", (DesiBankingVault.getCibil(save) + 5).coerceAtMost(900))
            .apply()

        if (stressDelta != 0) engine.setStress(engine.getStress() + stressDelta)

        if (sal > 0) {
            engine.money = (engine.money.toLong() + sal).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            engine.addLifeEvent("${def.emoji} Annual salary (${getActiveJobTitle(save)} • ${hrs}h/wk): +${DesiLifeProfile.formatInr(sal.toLong())}.")
        }
    }
}
