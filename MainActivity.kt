package net.trivialapps.reallycost.core.history

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

data class SavingsHistoryItem(
    val timestampMs: Long,
    val mode: String,
    val initialAmount: Double,
    val annualRatePercent: Double,
    val months: Int,
    val monthlyContribution: Double,
    val targetAmount: Double,
    val finalAmount: Double,
    val totalContributed: Double,
    val interestEarned: Double
)

class SavingsHistoryStore(private val context: Context) {

    private val fileName = "savings_history.jsonl"

    suspend fun append(item: SavingsHistoryItem) = withContext(Dispatchers.IO) {
        val obj = JSONObject().apply {
            put("t", item.timestampMs)
            put("mode", item.mode)
            put("initial", item.initialAmount)
            put("rate", item.annualRatePercent)
            put("months", item.months)
            put("monthly", item.monthlyContribution)
            put("target", item.targetAmount)
            put("final", item.finalAmount)
            put("contributed", item.totalContributed)
            put("interest", item.interestEarned)
        }

        context.openFileOutput(fileName, Context.MODE_APPEND).use { out ->
            out.write(obj.toString().toByteArray(Charsets.UTF_8))
            out.write("\n".toByteArray(Charsets.UTF_8))
        }
    }

    suspend fun readAllMostRecentFirst(): List<SavingsHistoryItem> = withContext(Dispatchers.IO) {
        val items = ArrayList<SavingsHistoryItem>()
        try {
            context.openFileInput(fileName).use { input ->
                BufferedReader(InputStreamReader(input)).useLines { lines ->
                    lines.forEach { line ->
                        val s = line.trim()
                        if (s.isBlank()) return@forEach
                        runCatching {
                            val obj = JSONObject(s)
                            items += SavingsHistoryItem(
                                timestampMs = obj.getLong("t"),
                                mode = obj.optString("mode", "projection"),
                                initialAmount = obj.optDouble("initial", 0.0),
                                annualRatePercent = obj.optDouble("rate", 0.0),
                                months = obj.optInt("months", 0),
                                monthlyContribution = obj.optDouble("monthly", 0.0),
                                targetAmount = obj.optDouble("target", 0.0),
                                finalAmount = obj.optDouble("final", 0.0),
                                totalContributed = obj.optDouble("contributed", 0.0),
                                interestEarned = obj.optDouble("interest", 0.0)
                            )
                        }
                    }
                }
            }
        } catch (_: Throwable) {
            // file does not exist yet => empty history
        }

        items.sortByDescending { it.timestampMs }
        items
    }
}