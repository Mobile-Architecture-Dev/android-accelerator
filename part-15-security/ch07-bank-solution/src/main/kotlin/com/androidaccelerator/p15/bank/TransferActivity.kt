package com.androidaccelerator.p15.bank

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView

class TransferActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // This is for convenience. The server checks the token again with every transfer.
        if (TokenStore(this).read() == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        setContentView(TextView(this).apply {
            text = getString(R.string.account)
            setOnClickListener { text = send("CH93LOVELACE", 4_200) }
        })
    }

    private fun send(iban: String, cents: Long): String {
        val token = TokenStore(this).read()
        val done = BankServer.transfer(token, iban, cents)
        Telemetry { Log.i("BankEvents", it.toString()) }.transferDone("ada", iban, cents)
        val rates = RatesClient().request("USD", token)
        return "done: $done, receipt: ${Receipts.code()}, rates: ${rates.url} with ${rates.headers.keys}"
    }
}
