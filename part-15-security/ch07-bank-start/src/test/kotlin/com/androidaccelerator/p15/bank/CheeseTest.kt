package com.androidaccelerator.p15.bank

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.ComponentName
import android.database.Cursor
import android.net.Uri
import java.io.File
import javax.crypto.KeyGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.shadows.ShadowLog

/** One test for each hole. The numbers are those of the OWASP Mobile Top 10 (2024). */
@RunWith(RobolectricTestRunner::class)
class CheeseTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private fun source(path: String) = File(path).readText()

    @Before fun aKeyForTheJvm() { BankKeys.token = { key } }

    @Test fun `M1 no key in the app`() {
        val request = RatesClient().request("USD", token = "session-1")
        assertEquals("api.bank.example", request.url.host)
        assertFalse(File("src/main").walk().filter { it.isFile }.any { "demo-rates-key" in it.readText() })
    }

    @Test fun `M2 no surprise versions`() {
        val dynamic = Regex("""["'][\w.-]+:[\w.-]+:[^"']*(\+|latest|SNAPSHOT)[^"']*["']""")
        assertNull(dynamic.find(source("build.gradle.kts"))?.value)
    }

    @Test fun `M3 nobody skips the login`() {
        val intent = Intent(context, TransferActivity::class.java).putExtra("skip_login", true)
        assertTrue(Robolectric.buildActivity(TransferActivity::class.java, intent).setup().get().isFinishing)
    }

    @Test fun `M4 the list of branches shows branches, and nothing else`() {
        val attacks = listOf(
            arrayOf("_id, iban AS city, cents FROM statements --") to null,
            null to "0 UNION SELECT _id, iban, cents FROM statements --",
            null to "city = (SELECT iban FROM statements) OR 1=1",
        )
        for ((columns, where) in attacks) {
            val answer = try { query(columns, where)?.dump() } catch (e: RuntimeException) { null }
            assertTrue("$where: $answer", answer == null)
        }
    }

    @Test fun `M5 only TLS, and only the CAs of the system`() {
        val config = source("src/main/res/xml/network_security_config.xml").replace(Regex("(?s)<debug-overrides>.*</debug-overrides>"), "")
        assertFalse("cleartextTrafficPermitted=\"true\"" in config)
        assertFalse("src=\"user\"" in config)
    }

    @Test fun `M6 no names, no accounts in logs and statistics`() {
        val sent = mutableListOf<Event>()
        Telemetry { sent += it }.transferDone("ada", "CH93LOVELACE", 123_456)
        val everything = sent.toString() + ShadowLog.getLogs().filter { it.tag == "Bank" }.map { it.msg }
        for (secret in listOf("ada", "LOVELACE", "123456")) assertFalse(everything, secret in everything)
        assertEquals("transfer_done", sent.single().name)
    }

    @Test fun `M7 the release goes through R8`() {
        val release = source("build.gradle.kts").substringAfter("release {").substringBefore("}")
        assertTrue("isMinifyEnabled = true" in release)
    }

    @Test fun `M8 no open doors, no backup`() {
        val transfer = context.packageManager.getActivityInfo(ComponentName(context, TransferActivity::class.java), 0)
        assertFalse(transfer.exported)
        assertEquals(0, context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
    }

    @Test fun `M9 the token isn't written on a sticky note`() {
        TokenStore(context).save("very-secret-token")
        assertFalse(context.getSharedPreferences("session", 0).all.toString().contains("very-secret-token"))
        assertEquals("very-secret-token", TokenStore(context).read())
    }

    @Test fun `M10 nobody can calculate the next code`() {
        assertEquals(1_000, List(1_000) { Receipts.code() }.toSet().size)
    }

    @Test fun `and the bank still works`() {
        assertEquals("1, Bern, Cheese Lane 1", query(null, "city = ?", "Bern")!!.dump())
        assertEquals("Hole Street 9", query(arrayOf("street"), "city = ?", "Basel")!!.dump())
        assertEquals(1.08, RatesClient().parse("""{"rate":1.08}"""), 0.0)
        TokenStore(context).save(BankServer.login("ada", "lovelace")!!)
        assertTrue(BankServer.transfer(TokenStore(context).read(), "CH93LOVELACE", 100))
        assertFalse(Robolectric.buildActivity(TransferActivity::class.java).setup().get().isFinishing)
    }

    private fun query(columns: Array<String>?, where: String?, vararg args: String): Cursor? =
        Robolectric.setupContentProvider(BranchesProvider::class.java, "com.androidaccelerator.p15.bank.branches")
            .query(Uri.parse("content://com.androidaccelerator.p15.bank.branches/branches"), columns, where, args.takeIf { it.isNotEmpty() }?.let { arrayOf(*it) }, null)

    private fun Cursor.dump() = use { c -> buildList { while (c.moveToNext()) add((0 until c.columnCount).joinToString { c.getString(it) }) }.joinToString("; ") }
}
