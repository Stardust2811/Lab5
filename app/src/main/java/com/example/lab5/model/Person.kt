package com.example.lab5.model

import androidx.annotation.DrawableRes
import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class Person(
    val id: Int,
    val name: String,
    val age: Int,
    val profession: String,
    val bio: String,
    @DrawableRes val photoRes: Int
) : Parcelable