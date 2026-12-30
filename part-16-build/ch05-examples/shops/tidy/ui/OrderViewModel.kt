package shop.ui

import shop.domain.PlaceOrderUseCase

class OrderViewModel(private val placeOrder: PlaceOrderUseCase) {
    fun onOrderClick() = placeOrder("1")
}
