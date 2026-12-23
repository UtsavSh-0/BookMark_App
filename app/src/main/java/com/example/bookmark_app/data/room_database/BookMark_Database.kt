package com.example.bookmark_app.data.room_database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [TaskItem::class],version=1)
abstract class BookMarkDatabase: RoomDatabase(){
    abstract fun taskDao():TaskDao
    companion object{
        @Volatile
        private var INSTANCE:TasksDatabase?=null
    }
}