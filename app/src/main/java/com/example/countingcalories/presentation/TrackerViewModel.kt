package com.example.countingcalories.presentation

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel

class TrackerViewModel : ViewModel(){
    private val _meals = mutableStateListOf<Meal>()
    val meals: SnapshotStateList<Meal> get() = _meals

    fun addMeal(meal: Meal) = _meals.add(meal)
    fun removeMeal(i: Int) = _meals.removeAt(i)
}