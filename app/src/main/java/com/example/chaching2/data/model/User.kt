package com.example.chaching2.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.chaching2.R

// User Table
@Entity(tableName = "users")

// User Model
data class User (
    // User Properties

    // User Primary Key
    @PrimaryKey(autoGenerate = true) val userId: Long = 0,

    // Required: name, username, surname, password, and email
    var name: String,
    var username: String,
    var surname: String,
    var password: String,
    var email: String,

    // Nullable: profile picture, date of birth, and gender
    var profilePicture: String? = null,
    var dateOfBirth: String? = null,
    var gender: String? = null,
    var currency: String? = null
)