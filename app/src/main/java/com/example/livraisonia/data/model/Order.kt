package com.example.livraisonia.data.model


data class Order(
    val id: Int,
    val restaurantId: Int,
    val status: String,
    val totalPrice: Double,
    val deliveryAddress: String,
    val items: List<OrderItem>
)

data class OrderItem(
    val name: String,
    val quantity: Int,
    val unitPrice: Double
)

