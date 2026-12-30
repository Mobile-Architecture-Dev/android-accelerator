package com.androidaccelerator.p16.loft.payment

import com.androidaccelerator.p16.loft.Loft.PaymentMethod

class CardPayment : PaymentMethod { override fun pay(cents: Int) = "card $cents" }
class InvoicePayment : PaymentMethod { override fun pay(cents: Int) = "invoice $cents" }
