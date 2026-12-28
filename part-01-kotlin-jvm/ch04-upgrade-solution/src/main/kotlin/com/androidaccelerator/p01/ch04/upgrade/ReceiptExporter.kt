package com.androidaccelerator.p01.ch04.upgrade

public interface ExportLog {
    public fun add(message: String)
}

public data class ReceiptLine(val name: String?, val cents: Long)

/** Exports the lines sorted by name. Lines without a name are skipped and logged. */
context(log: ExportLog)
public fun exportReceipt(orderId: String, lines: List<ReceiptLine>): String {
    val sorted = namedLines(lines).sortedBy { it.name }
    log.add("exported $orderId")
    return header(orderId) + sorted.joinToString("\n") { "${it.name}: ${it.cents}" }
}

context(_: ExportLog)
private fun namedLines(lines: List<ReceiptLine>): List<ReceiptLine> = lines.filter { line ->
    if (line.name == null) logSkipped(line)
    line.name != null
}

context(log: ExportLog)
private fun logSkipped(line: ReceiptLine) = log.add("skipped a line of ${line.cents}")

private fun header(orderId: String): String =
    $$"""{"$schema": "receipt/v1", "$id": "$$orderId"}""" + "\n"
