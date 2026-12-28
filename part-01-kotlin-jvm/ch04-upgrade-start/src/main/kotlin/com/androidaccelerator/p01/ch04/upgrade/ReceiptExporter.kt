package com.androidaccelerator.p01.ch04.upgrade

interface ExportLog {
    fun add(message: String)
}

data class ReceiptLine(val name: String?, val cents: Long)

/** Exports the lines sorted by name. Lines without a name are skipped and logged. */
fun exportReceipt(orderId: String, lines: List<ReceiptLine>, log: ExportLog): String {
    val named = namedLines(lines, log)
    named.sortedBy { it.name }
    log.add("exported $orderId")
    return header(orderId) + named.joinToString("\n") { "${it.name}: ${it.cents}" }
}

private fun namedLines(lines: List<ReceiptLine>, log: ExportLog): List<ReceiptLine> {
    val result = mutableListOf<ReceiptLine>()
    for (line in lines) {
        if (line.name == null) {
            logSkipped(line, log)
        } else {
            result.add(line)
        }
    }
    return result
}

private fun logSkipped(line: ReceiptLine, log: ExportLog) {
    log.add("skipped a line of ${line.cents}")
}

private fun header(orderId: String): String =
    "{\"${'$'}schema\": \"receipt/v1\", \"${'$'}id\": \"$orderId\"}\n"
