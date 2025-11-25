package com.example.lab5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lab5.navigation.Screen
import com.example.lab5.screens.*
import com.example.lab5.ui.theme.Lab5Theme
import com.example.lab5.viewmodel.PersonViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: PersonViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Lab5Theme {
                val navController = rememberNavController()
                val people by viewModel.filteredPeople.collectAsState()
                val searchQuery by viewModel.searchQuery.collectAsState()

                val navigateBack: () -> Unit = {
                    val popped = navController.popBackStack()
                    if (!popped) {
                        navController.navigate(Screen.List.route) {
                            popUpTo(Screen.List.route) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Screen.List.route
                ) {
                    composable(Screen.List.route) {
                        PersonListScreen(
                            people = people,
                            searchQuery = searchQuery,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onPersonClick = { id ->
                                navController.navigate(Screen.Detail.createRoute(id))
                            },
                            onAddClick = {
                                viewModel.setCurrentPerson(null)
                                navController.navigate(Screen.Edit.createRoute())
                            }
                        )
                    }

                    composable(
                        route = Screen.Detail.route,
                        arguments = listOf(navArgument("id") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val personId = backStackEntry.arguments?.getInt("id") ?: 0
                        val person = viewModel.getPersonById(personId)

                        if (person == null) {
                            LaunchedEffect(personId) {
                                navigateBack()
                            }
                        } else {
                            PersonDetailScreen(
                                person = person,
                                onBack = navigateBack,
                                onEdit = {
                                    viewModel.setCurrentPerson(person)
                                    navController.navigate(Screen.Edit.createRoute(person.id))
                                },
                                onDelete = {
                                    viewModel.deletePerson(person.id)
                                    navigateBack()
                                }
                            )
                        }
                    }

                    composable(
                        route = Screen.Edit.route,
                        arguments = listOf(navArgument("id") {
                            type = NavType.StringType
                            nullable = true
                        })
                    ) { backStackEntry ->
                        EditPersonScreen(
                            viewModel = viewModel,
                            navController = navController
                        )
                    }
                }
            }
        }
    }
}