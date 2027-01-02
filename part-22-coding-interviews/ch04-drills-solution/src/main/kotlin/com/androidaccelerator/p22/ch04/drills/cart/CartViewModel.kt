package com.androidaccelerator.p22.ch04.drills.cart

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.util.HashMap
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** No Android, no state, no coroutine: this is the part that gets the most tests. */
fun discount(lines: List<Line>, coupon: Coupon?): Long {
    val subtotal = lines.sumOf { it.item.cents * it.count }
    val wanted = when (coupon) {
        null -> 0
        is Coupon.Percent -> subtotal * coupon.percent / 100
        is Coupon.Off -> if (subtotal >= coupon.minimum) coupon.cents else 0
        is Coupon.CheapestFree -> if (lines.sumOf { it.count } >= 3) lines.filter { it.count > 0 }.minOf { it.item.cents } else 0
    }
    return minOf(wanted, subtotal)
}

class CartViewModel(private val shelf: List<Item>, private val api: CouponApi, private val saved: SavedStateHandle) : ViewModel() {
    private var counts: Map<String, Int> = saved.get<HashMap<String, Int>>("counts") ?: emptyMap()
    private var coupon: Coupon? = null
    private var checking: Job? = null
    private val _state = MutableStateFlow(stateNow(code = saved["code"] ?: "", message = null))
    val state = _state.asStateFlow()

    init { if (_state.value.code.isNotEmpty()) onCode(_state.value.code) } // 👈 ask again: it may have expired

    fun onAdd(id: String) = change(id, +1)
    fun onRemove(id: String) = change(id, -1)

    private fun change(id: String, by: Int) {
        counts = counts + (id to maxOf(0, (counts[id] ?: 0) + by))
        saved["counts"] = HashMap(counts)
        _state.update { stateNow(it.code, message()) }
    }

    fun onCode(code: String) {
        saved["code"] = code
        coupon = null
        _state.update { stateNow(code, message = null) }
        checking?.cancel()
        val clean = code.trim().uppercase()
        if (clean.isEmpty()) return
        checking = viewModelScope.launch {
            coupon = api.find(clean)
            _state.update { stateNow(it.code, if (coupon == null) "We don't know this code" else message()) }
        }
    }

    private fun message(): String? {
        val lines = lines()
        return if (coupon != null && lines.any { it.count > 0 } && discount(lines, coupon) == 0L) "Not enough in the cart for this coupon" else null
    }

    private fun lines() = shelf.map { Line(it, counts[it.id] ?: 0) }

    private fun stateNow(code: String, message: String?): CartState {
        val lines = lines()
        return CartState(lines, Bill(lines.sumOf { it.item.cents * it.count }, discount(lines, coupon)), code, message)
    }
}
