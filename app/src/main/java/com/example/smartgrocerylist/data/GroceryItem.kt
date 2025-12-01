package com.example.smartgrocerylist.data

data class GroceryItem(
    val id: Long,
    val name: String,
    val quantity: String?,
    val isChecked: Boolean
)