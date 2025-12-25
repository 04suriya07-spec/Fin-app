package com.finapp.domain

enum class Category {
    FOOD,
    TRANSPORT,
    BILLS,
    SHOPPING,
    OTHER;

    companion object {
        fun fromString(name: String): Category {
            return try {
                valueOf(name)
            } catch (e: IllegalArgumentException) {
                OTHER
            }
        }
    }
}
