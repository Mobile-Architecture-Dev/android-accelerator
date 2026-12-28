package com.androidaccelerator.p01.ch01.s4_scopefunctions

import com.androidaccelerator.p01.ch01.s1_nullsafety.Session

// ❌ Don't: which `it` is which?
fun labelNested(user: Session?): String? =
    user?.let { it.email?.let { it.substringBefore('@').let { it.uppercase() } } }

// ✅ Do: a plain safe-call chain
fun label(user: Session?): String? =
    user?.email?.substringBefore('@')?.uppercase()
