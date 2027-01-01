package com.example.data.panchang

import com.example.data.holidays.HolidayRecord
import com.example.localization.IndianLanguage
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class BudgetItemCategory(val label: String) {
    SAMAGRI("Samagri"),
    PRASAD("Prasad & Bhog"),
    DECOR("Decor & Lights"),
    DAKSHINA("Dakshina & Daan"),
    GIFTS("Family Gifts")
}

enum class RsvpStatus(val label: String) {
    INVITED("Invited"),
    CONFIRMED("Confirmed"),
    DECLINED("Declined");

    fun next(): RsvpStatus = when (this) {
        INVITED -> CONFIRMED
        CONFIRMED -> DECLINED
        DECLINED -> INVITED
    }
}

enum class GuestDietaryPref(val label: String) {
    SATTVIC_VEG("Sattvic Veg"),
    JAIN("Jain / No Onion-Garlic"),
    VRAT_FALAHARI("Vrat Falahari"),
    PRASAD_ONLY("Prasad Box")
}

data class BudgetLineItem(
    val id: String,
    val name: String,
    val category: BudgetItemCategory,
    val plannedInr: Int,
    val spentInr: Int,
    val assignedTo: String = "Family",
    val isPurchased: Boolean = false
)

data class GuestRsvpEntry(
    val id: String,
    val name: String,
    val contactNote: String = "",
    val guestCount: Int = 1,
    val status: RsvpStatus = RsvpStatus.INVITED,
    val dietaryPref: GuestDietaryPref = GuestDietaryPref.SATTVIC_VEG
)

data class FestivalPlanProject(
    val id: String,
    val title: String,
    val dateIso: String,
    val ceremonyType: String,
    val budgetLimitInr: Int,
    val venueOrLink: String = "Home Mandir",
    val budgetItems: List<BudgetLineItem> = emptyList(),
    val guests: List<GuestRsvpEntry> = emptyList(),
    val autoLinkedHolidayId: String? = null
) {
    val totalPlannedInr: Int get() = budgetItems.sumOf { it.plannedInr.coerceAtLeast(0) }
    val totalSpentInr: Int get() = budgetItems.sumOf { if (it.isPurchased) it.spentInr.coerceAtLeast(it.plannedInr) else it.spentInr.coerceAtLeast(0) }
    val remainingBudgetInr: Int get() = (budgetLimitInr - totalSpentInr)
    val confirmedHeadcount: Int get() = guests.filter { it.status == RsvpStatus.CONFIRMED }.sumOf { it.guestCount.coerceAtLeast(1) }
    val invitedHeadcount: Int get() = guests.filter { it.status == RsvpStatus.INVITED }.sumOf { it.guestCount.coerceAtLeast(1) }
    val purchasedCount: Int get() = budgetItems.count { it.isPurchased }
}

/**
 * Festival & Samagri Budget + Family Guest RSVP Organizer engine.
 * Auto-seeds upcoming holiday templates, tracks INR budget vs. spent, assigns Samagri shopping,
 * manages guest RSVPs + dietary counts, and generates shareable multilingual invites.
 */
object FestivalBudgetRsvpEngine {

    fun createSeededDefaults(
        upcomingHolidays: List<HolidayRecord>,
        language: IndianLanguage
    ): List<FestivalPlanProject> {
        val nextFest = upcomingHolidays.firstOrNull()
        val festProject = if (nextFest != null) {
            buildTemplateForHoliday(nextFest, language)
        } else {
            defaultSatyanarayanProject("2026-11-15")
        }
        val grihaProject = FestivalPlanProject(
            id = "plan_griha_pravesh_default",
            title = "Griha Pravesh & Vastu Shanti",
            dateIso = festProject.dateIso,
            ceremonyType = "Griha Pravesh",
            budgetLimitInr = 25000,
            venueOrLink = "New Residence · Morning Abhijit Muhurat",
            budgetItems = listOf(
                BudgetLineItem("bp_1", "Havan Kund, Samidha & Mango Wood", BudgetItemCategory.SAMAGRI, 1200, 1150, "Rohan", true),
                BudgetLineItem("bp_2", "Kalash, Nariyal, Roli & Haldi-Kumkum", BudgetItemCategory.SAMAGRI, 850, 0, "Maa", false),
                BudgetLineItem("bp_3", "Marigold Toran & Banana Leaf Decor", BudgetItemCategory.DECOR, 3200, 0, "Priya", false),
                BudgetLineItem("bp_4", "Sattvic Lunch Prasad (35 Plates)", BudgetItemCategory.PRASAD, 12500, 0, "Catering", false),
                BudgetLineItem("bp_5", "Acharya Dakshina & Vastra", BudgetItemCategory.DAKSHINA, 5100, 0, "Parents", false)
            ),
            guests = listOf(
                GuestRsvpEntry("g_1", "Sharma Ji & Family", "Bringing Kalash flowers", 4, RsvpStatus.CONFIRMED, GuestDietaryPref.SATTVIC_VEG),
                GuestRsvpEntry("g_2", "Kulkarni Aunt & Uncle", "Attending morning Havan", 2, RsvpStatus.CONFIRMED, GuestDietaryPref.JAIN),
                GuestRsvpEntry("g_3", "Vikram & Sneha", "Confirming travel", 3, RsvpStatus.INVITED, GuestDietaryPref.SATTVIC_VEG)
            )
        )
        return listOf(festProject, grihaProject)
    }

    fun buildTemplateForHoliday(
        holiday: HolidayRecord,
        language: IndianLanguage
    ): FestivalPlanProject {
        val title = holiday.localizedTitle(language.code)
        val isLightFest = holiday.id.contains("diwali", true) || holiday.id.contains("deepavali", true) || holiday.id.contains("kartik", true)
        val items = if (isLightFest) {
            listOf(
                BudgetLineItem("hi_1", "Clay Diyas, Cotton Wicks & Til Oil", BudgetItemCategory.SAMAGRI, 950, 950, "Family", true),
                BudgetLineItem("hi_2", "Lakshmi-Ganesh Puja Samagri & Lotus", BudgetItemCategory.SAMAGRI, 1400, 0, "Parents", false),
                BudgetLineItem("hi_3", "Mithai, Dry Fruits & Panchamrit Prasad", BudgetItemCategory.PRASAD, 3500, 0, "Kitchen", false),
                BudgetLineItem("hi_4", "Rangoli Colors & Marigold Strings", BudgetItemCategory.DECOR, 1200, 0, "Kids", false),
                BudgetLineItem("hi_5", "Family Mithai Gift Boxes", BudgetItemCategory.GIFTS, 4500, 0, "Self", false)
            )
        } else {
            listOf(
                BudgetLineItem("hi_1", "$title Puja Samagri Kit", BudgetItemCategory.SAMAGRI, 1100, 0, "Self", false),
                BudgetLineItem("hi_2", "Fresh Flowers & Mango Leaves Toran", BudgetItemCategory.DECOR, 800, 0, "Family", false),
                BudgetLineItem("hi_3", "Naivedyam & Panchamrit Prasad", BudgetItemCategory.PRASAD, 2200, 0, "Kitchen", false),
                BudgetLineItem("hi_4", "Charity / Anna Daan & Dakshina", BudgetItemCategory.DAKSHINA, 1100, 0, "Family", false)
            )
        }
        return FestivalPlanProject(
            id = "plan_hol_${holiday.id}_${holiday.year}",
            title = title,
            dateIso = holiday.dateIso(),
            ceremonyType = "Festival Puja",
            budgetLimitInr = items.sumOf { it.plannedInr } + 2500,
            venueOrLink = "Home Puja Room",
            budgetItems = items,
            guests = listOf(
                GuestRsvpEntry("gh_1", "Extended Family Circle", "Evening Aarti & Prasad", 5, RsvpStatus.CONFIRMED, GuestDietaryPref.SATTVIC_VEG),
                GuestRsvpEntry("gh_2", "Neighbors & Friends", "Prasad invitation", 4, RsvpStatus.INVITED, GuestDietaryPref.PRASAD_ONLY)
            ),
            autoLinkedHolidayId = holiday.id
        )
    }

    private fun defaultSatyanarayanProject(dateIso: String): FestivalPlanProject = FestivalPlanProject(
        id = "plan_satyanarayan_default",
        title = "Purnima Satyanarayan Katha",
        dateIso = dateIso,
        ceremonyType = "Puja & Katha",
        budgetLimitInr = 8500,
        venueOrLink = "Home Mandir",
        budgetItems = listOf(
            BudgetLineItem("sn_1", "Katha Book, Kalash & Supari", BudgetItemCategory.SAMAGRI, 750, 750, "Self", true),
            BudgetLineItem("sn_2", "Sapada Bhaksha (Sooji, Banana, Ghee)", BudgetItemCategory.PRASAD, 1800, 0, "Maa", false),
            BudgetLineItem("sn_3", "Pandit Dakshina & Tulsi Mala", BudgetItemCategory.DAKSHINA, 2100, 0, "Family", false)
        ),
        guests = listOf(
            GuestRsvpEntry("sg_1", "Close Relatives", "Evening Katha + Prasad", 6, RsvpStatus.CONFIRMED, GuestDietaryPref.SATTVIC_VEG)
        )
    )

    fun buildShareableInviteSummary(project: FestivalPlanProject): String = buildString {
        appendLine("🪔 *${project.title}* Invitation")
        appendLine("📅 Date: ${project.dateIso} · ${project.ceremonyType}")
        if (project.venueOrLink.isNotBlank()) {
            appendLine("📍 Venue: ${project.venueOrLink}")
        }
        appendLine("🙏 Confirmed Guests: ${project.confirmedHeadcount} | Samagri Ready: ${project.purchasedCount}/${project.budgetItems.size}")
        val pendingItems = project.budgetItems.filterNot { it.isPurchased }.take(4)
        if (pendingItems.isNotEmpty()) {
            appendLine("🛍 Pending Samagri:")
            pendingItems.forEach { appendLine("  • ${it.name} (${it.assignedTo})") }
        }
        appendLine("Kindly share your RSVP & dietary preference (Sattvic / Jain / Falahari).")
    }.trim()

    fun toJsonArrayString(projects: List<FestivalPlanProject>): String {
        val arr = JSONArray()
        projects.forEach { p ->
            val pObj = JSONObject().apply {
                put("id", p.id)
                put("title", p.title)
                put("dateIso", p.dateIso)
                put("ceremonyType", p.ceremonyType)
                put("budgetLimitInr", p.budgetLimitInr)
                put("venueOrLink", p.venueOrLink)
                put("autoLinkedHolidayId", p.autoLinkedHolidayId ?: "")
                val itemsArr = JSONArray()
                p.budgetItems.forEach { item ->
                    itemsArr.put(
                        JSONObject().apply {
                            put("id", item.id)
                            put("name", item.name)
                            put("category", item.category.name)
                            put("plannedInr", item.plannedInr)
                            put("spentInr", item.spentInr)
                            put("assignedTo", item.assignedTo)
                            put("isPurchased", item.isPurchased)
                        }
                    )
                }
                put("budgetItems", itemsArr)
                val guestsArr = JSONArray()
                p.guests.forEach { g ->
                    guestsArr.put(
                        JSONObject().apply {
                            put("id", g.id)
                            put("name", g.name)
                            put("contactNote", g.contactNote)
                            put("guestCount", g.guestCount)
                            put("status", g.status.name)
                            put("dietaryPref", g.dietaryPref.name)
                        }
                    )
                }
                put("guests", guestsArr)
            }
            arr.put(pObj)
        }
        return arr.toString()
    }

    fun fromJsonArrayString(raw: String?): List<FestivalPlanProject> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val itemsArr = obj.optJSONArray("budgetItems") ?: JSONArray()
                    val items = buildList {
                        for (j in 0 until itemsArr.length()) {
                            val iObj = itemsArr.optJSONObject(j) ?: continue
                            val cat = runCatching {
                                BudgetItemCategory.valueOf(iObj.optString("category"))
                            }.getOrDefault(BudgetItemCategory.SAMAGRI)
                            add(
                                BudgetLineItem(
                                    id = iObj.optString("id").ifBlank { UUID.randomUUID().toString() },
                                    name = iObj.optString("name"),
                                    category = cat,
                                    plannedInr = iObj.optInt("plannedInr", 0).coerceAtLeast(0),
                                    spentInr = iObj.optInt("spentInr", 0).coerceAtLeast(0),
                                    assignedTo = iObj.optString("assignedTo", "Family"),
                                    isPurchased = iObj.optBoolean("isPurchased", false)
                                )
                            )
                        }
                    }
                    val guestsArr = obj.optJSONArray("guests") ?: JSONArray()
                    val guests = buildList {
                        for (j in 0 until guestsArr.length()) {
                            val gObj = guestsArr.optJSONObject(j) ?: continue
                            val status = runCatching {
                                RsvpStatus.valueOf(gObj.optString("status"))
                            }.getOrDefault(RsvpStatus.INVITED)
                            val diet = runCatching {
                                GuestDietaryPref.valueOf(gObj.optString("dietaryPref"))
                            }.getOrDefault(GuestDietaryPref.SATTVIC_VEG)
                            add(
                                GuestRsvpEntry(
                                    id = gObj.optString("id").ifBlank { UUID.randomUUID().toString() },
                                    name = gObj.optString("name"),
                                    contactNote = gObj.optString("contactNote", ""),
                                    guestCount = gObj.optInt("guestCount", 1).coerceIn(1, 50),
                                    status = status,
                                    dietaryPref = diet
                                )
                            )
                        }
                    }
                    add(
                        FestivalPlanProject(
                            id = obj.optString("id").ifBlank { "plan_$i" },
                            title = obj.optString("title", "Festival Plan"),
                            dateIso = obj.optString("dateIso", ""),
                            ceremonyType = obj.optString("ceremonyType", "Puja"),
                            budgetLimitInr = obj.optInt("budgetLimitInr", 10000).coerceAtLeast(0),
                            venueOrLink = obj.optString("venueOrLink", ""),
                            budgetItems = items,
                            guests = guests,
                            autoLinkedHolidayId = obj.optString("autoLinkedHolidayId").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
