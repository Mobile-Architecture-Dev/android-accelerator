package com.androidaccelerator.p15.bank

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class BankDb(context: Context) : SQLiteOpenHelper(context, "bank.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE branches (_id INTEGER PRIMARY KEY, city TEXT, street TEXT)")
        db.execSQL("INSERT INTO branches (city, street) VALUES ('Bern', 'Cheese Lane 1'), ('Basel', 'Hole Street 9')")
        // Nobody outside should ever see this table.
        db.execSQL("CREATE TABLE statements (_id INTEGER PRIMARY KEY, iban TEXT, cents INTEGER)")
        db.execSQL("INSERT INTO statements (iban, cents) VALUES ('CH00SECRET1', -4200), ('CH00SECRET2', 990000)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
}
