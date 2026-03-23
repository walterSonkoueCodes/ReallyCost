package net.trivialapps.reallycost.core.history

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

data class NetHistoryItem(
    val timestampMs: Long,
    val countryCode: String,
    val grossAnnual: Double,
    val netAnnual: Double,
    val deductionRatePercent: Double,
    val taxClassCode: String,
    val churchTax: Boolean
)

class NetHistoryStore(private val context: Context) {

    private val fileName = "net_history.jsonl"

    suspend fun append(item: NetHistoryItem) = withContext(Dispatchers.IO) {
        val obj = JSONObject().apply {
            put("t", item.timestampMs)
            put("country", item.countryCode)
            put("grossAnnual", item.grossAnnual)
            put("netAnnual", item.netAnnual)
            put("deductionRatePercent", item.deductionRatePercent)
            put("taxClassCode", item.taxClassCode)
            put("churchTax", item.churchTax)
        }

        context.openFileOutput(fileName, Context.MODE_APPEND).use { out ->
            out.write(obj.toString().toByteArray(Charsets.UTF_8))
            out.write("\n".toByteArray(Charsets.UTF_8))
        }
    }

    suspend fun readAllMostRecentFirst(): List<NetHistoryItem> = withContext(Dispatchers.IO) {
        val items = ArrayList<NetHistoryItem>()

        try {
            context.openFileInput(fileName).use { input ->
                BufferedReader(InputStreamReader(input)).useLines { lines ->
                    lines.forEach { line ->
                        val s = line.trim()
                        if (s.isBlank()) return@forEach

                        runCatching {
                            val obj = JSONObject(s)
                            items += NetHistoryItem(
                                timestampMs = obj.getLong("t"),
                                countryCode = obj.optString("country", "DE"),
                                grossAnnual = obj.optDouble("grossAnnual", 0.0),
                                netAnnual = obj.optDouble("netAnnual", 0.0),
                                deductionRatePercent = obj.optDouble("deductionRatePercent", 0.0),
                                taxClassCode = obj.optString("taxClassCode", ""),
                                churchTax = obj.optBoolean("churchTax", false)
                            )
                        }
                    }
                }
            }
        } catch (_: Throwable) {
            // File does not exist yet => empty history
        }

        items.sortByDescending { it.timestampMs }
        items
    }
}