package com.example.chaching2.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(

    @PrimaryKey(autoGenerate = true)
    var userId: Long = 0,

    var uid: String = "",

    var name: String = "",
    var username: String = "",
    var surname: String = "",
    var password: String = "",
    var email: String = "",

    var profilePicture: String? = null,
    var dateOfBirth: String? = null,
    var gender: String? = null,
    var currency: String? = null
) {
    constructor() : this(0, "", "", "", "", "", "", null, null, null, null)
}
