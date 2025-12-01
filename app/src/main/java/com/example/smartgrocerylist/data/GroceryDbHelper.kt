package com.example.smartgrocerylist.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues

class GroceryDbHelper(context: Context) :
    SQLiteOpenHelper(context, "grocery.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE items(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                quantity TEXT,
                is_checked INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS items")
        onCreate(db)
    }

    fun getAllItems(): List<GroceryItem> {
        val list = mutableListOf<GroceryItem>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id, name, quantity, is_checked FROM items",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                val id = it.getLong(0)
                val name = it.getString(1)
                val quantity = it.getString(2)
                val isChecked = it.getInt(3) == 1
                list.add(GroceryItem(id, name, quantity, isChecked))
            }
        }
        return list
    }

    fun insertItem(name: String, quantity: String?): Long {
        val values = ContentValues().apply {
            put("name", name)
            put("quantity", quantity)
            put("is_checked", 0)
        }
        return writableDatabase.insert("items", null, values)
    }

    fun updateItem(id: Long, name: String, quantity: String?, isChecked: Boolean) {
        val values = ContentValues().apply {
            put("name", name)
            put("quantity", quantity)
            put("is_checked", if (isChecked) 1 else 0)
        }
        writableDatabase.update("items", values, "id = ?", arrayOf(id.toString()))
    }

    fun deleteItem(id: Long) {
        writableDatabase.delete("items", "id = ?", arrayOf(id.toString()))
    }

    fun setItemChecked(id: Long, isChecked: Boolean) {
        val values = ContentValues().apply {
            put("is_checked", if (isChecked) 1 else 0)
        }
        writableDatabase.update("items", values, "id = ?", arrayOf(id.toString()))
    }
}
