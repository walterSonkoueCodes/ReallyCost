package net.trivialapps.reallycost.core.export

import net.trivialapps.reallycost.feature.credit.AmortizationRow
import net.trivialapps.reallycost.feature.credit.CreditResult
import java.util.Locale

fun buildCreditCsv(
    locale: Locale,
    result: CreditResult,
    rows: List<AmortizationRow>
): String {
    // CSV with ; separator (EU-friendly)
    val sb = StringBuilder()
    sb.append("Month;BasePayment;Interest;Principal;Insurance;Remaining\n")
    for (r in rows) {
        sb.append(r.monthIndex).append(';')
            .append(r.basePayment).append(';')
            .append(r.interest).append(';')
            .append(r.principalPaid).append(';')
            .append(r.insurance).append(';')
            .append(r.remaining)
            .append('\n')
    }
    return sb.toString()
}