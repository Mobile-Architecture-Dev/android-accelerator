package com.androidaccelerator.p15.bank

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button

class LoginActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val button = Button(this).apply { text = getString(R.string.login) }
        button.setOnClickListener {
            BankServer.login("ada", "lovelace")?.let { TokenStore(this).save(it) }
            startActivity(Intent(this, TransferActivity::class.java))
        }
        setContentView(button)
    }
}
