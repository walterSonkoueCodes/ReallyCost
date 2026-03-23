package net.trivialapps.reallycost.core.history

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

data class CreditHistoryItem(
    val timestampMs: Long,
    val principal: Double,
    val annualRatePercent: Double,
    val months: Int,
    val insuranceMonthly: Double,
    val feesOneTime: Double,
    val monthlyTotalPayment: Double,
    val totalCost: Double
)

class CreditHistoryStore(private val context: Context) {

    private val fileName = "credit_history.jsonl"

    suspend fun append(item: CreditHistoryItem) = withContext(Dispatchers.IO) {
        val obj = JSONObject().apply {
            put("t", item.timestampMs)
            put("p", item.principal)
            put("r", item.annualRatePercent)
            put("m", item.months)
            put("ins", item.insuranceMonthly)
            put("fees", item.feesOneTime)
            put("mtp", item.monthlyTotalPayment)
            put("tc", item.totalCost)
        }

        context.openFileOutput(fileName, Context.MODE_APPEND).use { out ->
            out.write(obj.toString().toByteArray(Charsets.UTF_8))
            out.write("\n".toByteArray(Charsets.UTF_8))
        }
    }

    suspend fun readAllMostRecentFirst(): List<CreditHistoryItem> = withContext(Dispatchers.IO) {
        val items = ArrayList<CreditHistoryItem>()
        try {
            context.openFileInput(fileName).use { input ->
                BufferedReader(InputStreamReader(input)).useLines { lines ->
                    lines.forEach { line ->
                        val s = line.trim()
                        if (s.isBlank()) return@forEach
                        runCatching {
                            val obj = JSONObject(s)
                            items += CreditHistoryItem(
                                timestampMs = obj.getLong("t"),
                                principal = obj.getDouble("p"),
                                annualRatePercent = obj.getDouble("r"),
                                months = obj.getInt("m"),
                                insuranceMonthly = obj.getDouble("ins"),
                                feesOneTime = obj.getDouble("fees"),
                                monthlyTotalPayment = obj.getDouble("mtp"),
                                totalCost = obj.getDouble("tc")
                            )
                        }
                    }
                }
            }
        } catch (_: Throwable) {
            // file doesn't exist yet => empty
        }

        items.sortByDescending { it.timestampMs }
        items
    }
}