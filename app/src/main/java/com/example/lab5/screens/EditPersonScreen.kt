package com.example.lab5.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lab5.R
import com.example.lab5.model.Person
import com.example.lab5.viewmodel.PersonViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPersonScreen(
    viewModel: PersonViewModel,
    navController: NavController
) {
    val currentPerson by viewModel.currentPerson.collectAsState()
    var name by remember { mutableStateOf(currentPerson?.name ?: "") }
    var age by remember { mutableStateOf(currentPerson?.age?.toString() ?: "") }
    var profession by remember { mutableStateOf(currentPerson?.profession ?: "") }
    var bio by remember { mutableStateOf(currentPerson?.bio ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (currentPerson == null) "Новый пользователь" else "Редактирование") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val person = Person(
                        id = currentPerson?.id ?: viewModel.generateNewId(),
                        name = name,
                        age = age.toIntOrNull() ?: 0,
                        profession = profession,
                        bio = bio,
                        photoRes = R.drawable.avatar_default
                    )

                    if (currentPerson == null) {
                        viewModel.addPerson(person)
                    } else {
                        viewModel.updatePerson(person)
                    }
                    navController.popBackStack()
                }
            ) {
                Icon(Icons.Default.Check, contentDescription = "Сохранить")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Имя") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Возраст") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = profession,
                onValueChange = { profession = it },
                label = { Text("Профессия") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("О себе") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        }
    }
}