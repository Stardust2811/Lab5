package com.example.lab5.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab5.model.Person
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.lab5.R

class PersonViewModel : ViewModel() {
    private val _people = MutableStateFlow<List<Person>>(emptyList())
    val people: StateFlow<List<Person>> = _people

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val filteredPeople: StateFlow<List<Person>> = combine(_people, _searchQuery) { people, query ->
        if (query.isBlank()) {
            people
        } else {
            people.filter { person ->
                person.name.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    private val _currentPerson = MutableStateFlow<Person?>(null)
    val currentPerson: StateFlow<Person?> = _currentPerson

    init { loadInitialData() }

    private fun loadInitialData() {
        viewModelScope.launch {
            _people.value = listOf(
                Person(1, "Иван Иванов", 28, "Разработчик",
                    "Опыт работы 5 лет", R.drawable.avatar1),
                Person(2, "Мария Петрова", 32, "Дизайнер",
                    "Специалист по UI/UX", R.drawable.avatar2)
            )
        }
    }

    fun addPerson(person: Person) {
        _people.value = _people.value + person
    }

    fun updatePerson(updatedPerson: Person) {
        _people.value = _people.value.map {
            if (it.id == updatedPerson.id) updatedPerson else it
        }
    }

    fun deletePerson(id: Int) {
        _people.value = _people.value.filterNot { it.id == id }
    }

    fun setCurrentPerson(person: Person?) {
        _currentPerson.value = person
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getPersonById(id: Int): Person? {
        return _people.value.find { it.id == id }
    }

    fun generateNewId(): Int {
        return (_people.value.maxOfOrNull { it.id } ?: 0) + 1
    }
}