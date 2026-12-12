package com.example.data.ai

import com.example.model.BetLeg
import com.example.model.DailyBetSlip
import com.example.model.OddsTarget
import com.example.model.SportFilter
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Single AI prediction interface for generating daily Odd 5 and Odd 10 slips.
 * Currently backed by [SampleAiTipsRepository] because Firebase AI Logic was not enabled.
 */
interface AiTipsRepository {
    val isSampleMode: Boolean

    suspend fun generateDailySlip(
        dateKey: String,
        displayDate: String,
        oddsTarget: OddsTarget,
        sportFilter: SportFilter,
        variationSeed: Int = 0
    ): Result<DailyBetSlip>
}

class SampleAiTipsRepository : AiTipsRepository {
    override val isSampleMode: Boolean = true

    override suspend fun generateDailySlip(
        dateKey: String,
        displayDate: String,
        oddsTarget: OddsTarget,
        sportFilter: SportFilter,
        variationSeed: Int
    ): Result<DailyBetSlip> {
        delay(320L)

        val candidatePool = when (sportFilter) {
            SportFilter.ALL -> footballFixtures + basketballFixtures + tennisFixtures
            SportFilter.FOOTBALL -> footballFixtures
            SportFilter.BASKETBALL -> basketballFixtures
            SportFilter.TENNIS -> tennisFixtures
        }

        val seed = abs((dateKey + sportFilter.name).hashCode()) + variationSeed * 3
        val rotated = candidatePool.indices.map { i ->
            candidatePool[(i + seed) % candidatePool.size]
        }

        val selectedLegs = buildTargetLegs(rotated, oddsTarget)
        val combined = selectedLegs.fold(1.0) { acc, leg -> acc * leg.odds }
        val roundedOdds = (combined * 100.0).roundToInt() / 100.0
        val avgConf = selectedLegs.map { it.confidencePercent }.average().roundToInt()

        val title = if (oddsTarget == OddsTarget.ODD_5) {
            "Daily 5x Precision Slip (Sample)"
        } else {
            "Daily 10x Value Acca (Sample)"
        }

        val riskTier = if (oddsTarget == OddsTarget.ODD_5) {
            "Disciplined Edge"
        } else {
            "High-Reward Multi"
        }

        val summary = if (oddsTarget == OddsTarget.ODD_5) {
            "Sample AI portfolio built around high-probability ${sportFilter.label.lowercase()} angles targeting ~5.00x total return with balanced variance."
        } else {
            "Sample AI value accumulator combining ${selectedLegs.size} correlated form and tempo edges to reach 10.00x+ combined odds."
        }

        val slip = DailyBetSlip(
            id = "${dateKey}_${oddsTarget.name}_${sportFilter.name}_${variationSeed}_${UUID.randomUUID().toString().take(6)}",
            dateKey = dateKey,
            displayDate = displayDate,
            oddsTarget = oddsTarget,
            sportFilter = sportFilter,
            title = title,
            combinedOdds = roundedOdds,
            averageConfidence = avgConf,
            riskTier = riskTier,
            aiSummary = summary,
            legs = selectedLegs,
            isSampleMode = true
        )

        return Result.success(slip)
    }

    private fun buildTargetLegs(pool: List<BetLeg>, target: OddsTarget): List<BetLeg> {
        val targetMin = target.targetOdds
        val maxLegs = if (target == OddsTarget.ODD_5) 4 else 6
        val chosen = mutableListOf<BetLeg>()
        var product = 1.0

        for (leg in pool) {
            if (chosen.size >= maxLegs) break
            chosen.add(leg)
            product *= leg.odds
            if (product >= targetMin && chosen.size >= if (target == OddsTarget.ODD_5) 3 else 5) {
                break
            }
        }
        return chosen
    }

    private val footballFixtures = listOf(
        BetLeg(
            id = "fb_1",
            sport = "Football",
            league = "Premier League",
            matchTitle = "Arsenal vs Everton",
            kickoffTime = "15:00",
            pickMarket = "Home Win & Over 1.5 Goals",
            odds = 1.54,
            confidencePercent = 86,
            aiRationale = "Home side averages 2.3 xG at home over the last 6 fixtures while conceding 0.7 xGA.",
            recentForm = "W-W-W-D-W"
        ),
        BetLeg(
            id = "fb_2",
            sport = "Football",
            league = "La Liga",
            matchTitle = "Real Madrid vs Sevilla",
            kickoffTime = "20:00",
            pickMarket = "Home Win or Draw & Over 1.5",
            odds = 1.46,
            confidencePercent = 88,
            aiRationale = "Strong transition dominance at Bernabeu; last 7 home league matches cleared 1.5 total goals.",
            recentForm = "W-D-W-W-W"
        ),
        BetLeg(
            id = "fb_3",
            sport = "Football",
            league = "Bundesliga",
            matchTitle = "Bayer Leverkusen vs Augsburg",
            kickoffTime = "14:30",
            pickMarket = "Over 2.5 Match Goals",
            odds = 1.58,
            confidencePercent = 83,
            aiRationale = "High-tempo wingback progression creates 16+ box entries per match; 80% of H2H cleared 2.5 goals.",
            recentForm = "W-W-D-W-W"
        ),
        BetLeg(
            id = "fb_4",
            sport = "Football",
            league = "Serie A",
            matchTitle = "Inter Milan vs Udinese",
            kickoffTime = "18:45",
            pickMarket = "Inter Milan Win",
            odds = 1.45,
            confidencePercent = 87,
            aiRationale = "Compact 3-5-2 midfield press limits away shots on target to under 2.5 per game.",
            recentForm = "W-W-W-W-D"
        ),
        BetLeg(
            id = "fb_5",
            sport = "Football",
            league = "Ligue 1",
            matchTitle = "PSG vs Nice",
            kickoffTime = "21:00",
            pickMarket = "Both Teams to Score - Yes",
            odds = 1.66,
            confidencePercent = 79,
            aiRationale = "Both sides rank top-5 in final-third counter-attacks with high wide-channel crossing volume.",
            recentForm = "W-D-W-L-W"
        ),
        BetLeg(
            id = "fb_6",
            sport = "Football",
            league = "Eredivisie",
            matchTitle = "PSV vs Utrecht",
            kickoffTime = "16:30",
            pickMarket = "PSV Over 1.5 Team Goals",
            odds = 1.48,
            confidencePercent = 85,
            aiRationale = "League-leading shot conversion rate at home (18.4%) against a high defensive line.",
            recentForm = "W-W-W-W-W"
        ),
        BetLeg(
            id = "fb_7",
            sport = "Football",
            league = "Champions League",
            matchTitle = "Bayern Munich vs Sporting CP",
            kickoffTime = "20:00",
            pickMarket = "Home Win & Over 2.5",
            odds = 1.72,
            confidencePercent = 80,
            aiRationale = "Aggressive counter-press forces early turnovers; 6 straight European home games went Over 2.5.",
            recentForm = "W-W-L-W-W"
        )
    )

    private val basketballFixtures = listOf(
        BetLeg(
            id = "bb_1",
            sport = "Basketball",
            league = "NBA",
            matchTitle = "Boston Celtics vs Orlando Magic",
            kickoffTime = "19:30",
            pickMarket = "Celtics -4.5 Alt Spread",
            odds = 1.52,
            confidencePercent = 84,
            aiRationale = "Top-3 perimeter defense + +9.4 net rating differential at home with full rotation healthy.",
            recentForm = "W-W-W-L-W"
        ),
        BetLeg(
            id = "bb_2",
            sport = "Basketball",
            league = "NBA",
            matchTitle = "Denver Nuggets vs Sacramento Kings",
            kickoffTime = "21:00",
            pickMarket = "Over 224.5 Alt Total",
            odds = 1.55,
            confidencePercent = 82,
            aiRationale = "Both offenses rank top-6 in pace-adjusted true shooting percentage over the past 10 games.",
            recentForm = "W-L-W-W-W"
        ),
        BetLeg(
            id = "bb_3",
            sport = "Basketball",
            league = "NBA",
            matchTitle = "Oklahoma City Thunder vs Utah Jazz",
            kickoffTime = "20:00",
            pickMarket = "Thunder Moneyline & Over 218.5",
            odds = 1.62,
            confidencePercent = 85,
            aiRationale = "League-best turnover differential (+5.1) fuels high-efficiency transition scoring.",
            recentForm = "W-W-W-W-W"
        ),
        BetLeg(
            id = "bb_4",
            sport = "Basketball",
            league = "EuroLeague",
            matchTitle = "Panathinaikos vs Baskonia",
            kickoffTime = "19:15",
            pickMarket = "Panathinaikos Win",
            odds = 1.44,
            confidencePercent = 86,
            aiRationale = "Dominant home-court guard play and 54% two-point accuracy in OAKA Arena.",
            recentForm = "W-D-W-W-W"
        ),
        BetLeg(
            id = "bb_5",
            sport = "Basketball",
            league = "NBA",
            matchTitle = "Milwaukee Bucks vs Detroit Pistons",
            kickoffTime = "19:00",
            pickMarket = "Bucks Over 113.5 Team Points",
            odds = 1.58,
            confidencePercent = 81,
            aiRationale = "High free-throw rate and interior paint efficiency against bottom-10 rim protection.",
            recentForm = "W-W-L-W-W"
        ),
        BetLeg(
            id = "bb_6",
            sport = "Basketball",
            league = "NBA",
            matchTitle = "New York Knicks vs Chicago Bulls",
            kickoffTime = "19:30",
            pickMarket = "Knicks -3.5 Alt Handicap",
            odds = 1.50,
            confidencePercent = 83,
            aiRationale = "Offensive rebounding edge (+6.8% OREB rate) generates consistent extra possessions.",
            recentForm = "W-L-W-W-D"
        )
    )

    private val tennisFixtures = listOf(
        BetLeg(
            id = "tn_1",
            sport = "Tennis",
            league = "ATP Tour",
            matchTitle = "J. Sinner vs T. Paul",
            kickoffTime = "13:00",
            pickMarket = "Sinner to Win 2-0",
            odds = 1.56,
            confidencePercent = 84,
            aiRationale = "81% first-serve points won on hard courts plus 38% break-point conversion over last 5 matches.",
            recentForm = "W-W-W-W-W"
        ),
        BetLeg(
            id = "tn_2",
            sport = "Tennis",
            league = "ATP Tour",
            matchTitle = "C. Alcaraz vs A. De Minaur",
            kickoffTime = "15:15",
            pickMarket = "Alcaraz Win & Over 19.5 Games",
            odds = 1.65,
            confidencePercent = 80,
            aiRationale = "Superior baseline forehand winners while De Minaur's court coverage extends rally games.",
            recentForm = "W-W-L-W-W"
        ),
        BetLeg(
            id = "tn_3",
            sport = "Tennis",
            league = "WTA Tour",
            matchTitle = "I. Swiatek vs D. Kasatkina",
            kickoffTime = "12:00",
            pickMarket = "Swiatek -3.5 Games Handicap",
            odds = 1.48,
            confidencePercent = 87,
            aiRationale = "Heavy topspin return pressure wins 51% of second-serve return points in recent H2H.",
            recentForm = "W-W-W-W-L"
        ),
        BetLeg(
            id = "tn_4",
            sport = "Tennis",
            league = "ATP Tour",
            matchTitle = "A. Zverev vs H. Hurkacz",
            kickoffTime = "17:00",
            pickMarket = "Over 22.5 Total Games",
            odds = 1.60,
            confidencePercent = 82,
            aiRationale = "Two elite first-serve hold percentages (>87%) point directly toward tiebreak-heavy sets.",
            recentForm = "W-L-W-W-W"
        ),
        BetLeg(
            id = "tn_5",
            sport = "Tennis",
            league = "WTA Tour",
            matchTitle = "A. Sabalenka vs J. Paolini",
            kickoffTime = "14:00",
            pickMarket = "Sabalenka Win",
            odds = 1.42,
            confidencePercent = 88,
            aiRationale = "Serve speed advantage and flat-ball aggression produce +14 winner-to-unforced margin.",
            recentForm = "W-W-W-L-W"
        ),
        BetLeg(
            id = "tn_6",
            sport = "Tennis",
            league = "ATP Tour",
            matchTitle = "N. Djokovic vs G. Dimitrov",
            kickoffTime = "18:30",
            pickMarket = "Djokovic Win & Under 25.5 Games",
            odds = 1.64,
            confidencePercent = 79,
            aiRationale = "Neutralizes slice backhands early and holds an 11-1 career H2H record in straight sets.",
            recentForm = "W-W-W-D-W"
        )
    )
}
