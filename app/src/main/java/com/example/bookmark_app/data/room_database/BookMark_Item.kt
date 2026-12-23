package com.example.bookmark_app.data.room_database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName="tasks")
data class TaskItem(
    @PrimaryKey(autoGenerate=true)
    val id:Int=0,
    val bookmark_title:String,
    val bookmark_link:String,
    val bookmark_discription:String,
    val favorite: Boolean=false
)