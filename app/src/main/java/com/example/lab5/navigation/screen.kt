package com.example.lab5.navigation

sealed class Screen(val route: String) {
    object List : Screen("person_list")
    object Detail : Screen("person_detail/{id}") {
        fun createRoute(id: Int) = "person_detail/$id"
    }
    object Edit : Screen("person_edit/{id}") {
        fun createRoute(id: Int? = null) = "person_edit/${id ?: "new"}"
    }
}