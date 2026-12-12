package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.model.BetLeg
import com.example.model.DailyBetSlip
import com.example.model.OddsTarget
import com.example.model.SlipStatus
import com.example.model.SportFilter
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "bet_slips")
data class BetSlipEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val displayDate: String,
    val oddsTarget: String,
    val sportFilter: String,
    val title: String,
    val combinedOdds: Double,
    val averageConfidence: Int,
    val riskTier: String,
    val aiSummary: String,
    val legsJson: String,
    val status: String,
    val isSaved: Boolean,
    val isSampleMode: Boolean,
    val createdAtMillis: Long
)

class BetLegConverters {
    @TypeConverter
    fun fromLegList(legs: List<BetLeg>): String {
        val array = JSONArray()
        legs.forEach { leg ->
            val obj = JSONObject().apply {
                put("id", leg.id)
                put("sport", leg.sport)
                put("league", leg.league)
                put("matchTitle", leg.matchTitle)
                put("kickoffTime", leg.kickoffTime)
                put("pickMarket", leg.pickMarket)
                put("odds", leg.odds)
                put("confidencePercent", leg.confidencePercent)
                put("aiRationale", leg.aiRationale)
                put("recentForm", leg.recentForm)
            }
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toLegList(json: String): List<BetLeg> {
        val array = JSONArray(json)
        return (0 until array.length()).map { index ->
            val obj = array.getJSONObject(index)
            BetLeg(
                id = obj.getString("id"),
                sport = obj.getString("sport"),
                league = obj.getString("league"),
                matchTitle = obj.getString("matchTitle"),
                kickoffTime = obj.getString("kickoffTime"),
                pickMarket = obj.getString("pickMarket"),
                odds = obj.getDouble("odds"),
                confidencePercent = obj.getInt("confidencePercent"),
                aiRationale = obj.getString("aiRationale"),
                recentForm = obj.getString("recentForm")
            )
        }
    }
}

fun BetSlipEntity.toDomain(converters: BetLegConverters = BetLegConverters()): DailyBetSlip {
    return DailyBetSlip(
        id = id,
        dateKey = dateKey,
        displayDate = displayDate,
        oddsTarget = OddsTarget.entries.find { it.name == oddsTarget } ?: OddsTarget.ODD_5,
        sportFilter = SportFilter.entries.find { it.name == sportFilter } ?: SportFilter.ALL,
        title = title,
        combinedOdds = combinedOdds,
        averageConfidence = averageConfidence,
        riskTier = riskTier,
        aiSummary = aiSummary,
        legs = converters.toLegList(legsJson),
        status = SlipStatus.entries.find { it.name == status } ?: SlipStatus.PENDING,
        isSaved = isSaved,
        isSampleMode = isSampleMode,
        createdAtMillis = createdAtMillis
    )
}

fun DailyBetSlip.toEntity(converters: BetLegConverters = BetLegConverters()): BetSlipEntity {
    return BetSlipEntity(
        id = id,
        dateKey = dateKey,
        displayDate = displayDate,
        oddsTarget = oddsTarget.name,
        sportFilter = sportFilter.name,
        title = title,
        combinedOdds = combinedOdds,
        averageConfidence = averageConfidence,
        riskTier = riskTier,
        aiSummary = aiSummary,
        legsJson = converters.fromLegList(legs),
        status = status.name,
        isSaved = isSaved,
        isSampleMode = isSampleMode,
        createdAtMillis = createdAtMillis
    )
}
