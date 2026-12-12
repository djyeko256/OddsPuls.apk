package com.example.model

enum class OddsTarget(
    val targetOdds: Double,
    val label: String,
    val badgeTitle: String,
    val subtitle: String
) {
    ODD_5(
        targetOdds = 5.0,
        label = "ODD 5",
        badgeTitle = "5.00x Safe Edge",
        subtitle = "3–4 high-probability legs"
    ),
    ODD_10(
        targetOdds = 10.0,
        label = "ODD 10",
        badgeTitle = "10.00x Value Surge",
        subtitle = "5–6 balanced value legs"
    )
}

enum class SportFilter(val label: String) {
    ALL("All Sports"),
    FOOTBALL("Football"),
    BASKETBALL("Basketball"),
    TENNIS("Tennis")
}

enum class SlipStatus(val label: String) {
    PENDING("Pending"),
    WON("Won"),
    LOST("Lost")
}

data class BetLeg(
    val id: String,
    val sport: String,
    val league: String,
    val matchTitle: String,
    val kickoffTime: String,
    val pickMarket: String,
    val odds: Double,
    val confidencePercent: Int,
    val aiRationale: String,
    val recentForm: String
)

data class DailyBetSlip(
    val id: String,
    val dateKey: String,
    val displayDate: String,
    val oddsTarget: OddsTarget,
    val sportFilter: SportFilter,
    val title: String,
    val combinedOdds: Double,
    val averageConfidence: Int,
    val riskTier: String,
    val aiSummary: String,
    val legs: List<BetLeg>,
    val status: SlipStatus = SlipStatus.PENDING,
    val isSaved: Boolean = false,
    val isSampleMode: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)
