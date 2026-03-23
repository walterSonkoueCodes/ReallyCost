package net.trivialapps.reallycost.core.history

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

data class SpendingsHistoryItem(
    val timestampMs: Long,
    val income: Double,
    val totalSpendings: Double,
    val fixedCosts: Double,
    val remaining: Double,
    val spendingRatio: Double,
    val fixedCostsRatio: Double
)

class SpendingsHistoryStore(private val context: Context) {

    private val fileName = "spendings_history.jsonl"

    suspend fun append(item: SpendingsHistoryItem) = withContext(Dispatchers.IO) {
        val obj = JSONObject().apply {
            put("t", item.timestampMs)
            put("income", item.income)
            put("total", item.totalSpendings)
            put("fixed", item.fixedCosts)
            put("remaining", item.remaining)
            put("ratio", item.spendingRatio)
            put("fixedRatio", item.fixedCostsRatio)
        }

        context.openFileOutput(fileName, Context.MODE_APPEND).use { out ->
            out.write(obj.toString().toByteArray(Charsets.UTF_8))
            out.write("\n".toByteArray(Charsets.UTF_8))
        }
    }

    suspend fun readAllMostRecentFirst(): List<SpendingsHistoryItem> = withContext(Dispatchers.IO) {
        val items = ArrayList<SpendingsHistoryItem>()

        try {
            context.openFileInput(fileName).use { input ->
                BufferedReader(InputStreamReader(input)).useLines { lines ->
                    lines.forEach { line ->
                        val s = line.trim()
                        if (s.isBlank()) return@forEach

                        runCatching {
                            val obj = JSONObject(s)
                            items += SpendingsHistoryItem(
                                timestampMs = obj.getLong("t"),
                                income = obj.optDouble("income", 0.0),
                                totalSpendings = obj.optDouble("total", 0.0),
                                fixedCosts = obj.optDouble("fixed", 0.0),
                                remaining = obj.optDouble("remaining", 0.0),
                                spendingRatio = obj.optDouble("ratio", 0.0),
                                fixedCostsRatio = obj.optDouble("fixedRatio", 0.0)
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