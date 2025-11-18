package com.huangming.wecook.sqlitedb

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.huangming.wecook.fridge.Ingredient
import com.huangming.wecook.fridge.SortType

class DBHelper private constructor(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "fridge.db"
        private const val DB_VERSION = 1
        const val TABLE_INGREDIENT = "Ingredient"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_CATEGORY = "category"
        const val COL_WEIGHT = "weight_in_grams"
        const val COL_PURCHASE_DATE = "purchase_date"

        private var instance: DBHelper? = null

        fun getInstance(context: Context): DBHelper {
            if (instance == null) {
                instance = DBHelper(context.applicationContext)
            }
            return instance!!
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_INGREDIENT (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT,
                $COL_CATEGORY TEXT,
                $COL_WEIGHT INTEGER,
                $COL_PURCHASE_DATE TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun insertIngredient(ingredient: Ingredient): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAME, ingredient.name)
            put(COL_CATEGORY, ingredient.category)
            put(COL_WEIGHT, ingredient.weightInGrams)
            put(COL_PURCHASE_DATE, ingredient.purchaseDate)
        }
        return db.insert(TABLE_INGREDIENT, null, values)
    }

    fun deleteRepairById(id: Int): Int {
        val db = writableDatabase
        val where = "$COL_ID=$id"
        return db.delete(TABLE_INGREDIENT, where, null)
    }

    fun searchIngredients(keyword: String? = null, sortType: SortType = SortType.NONE): List<Ingredient> {
        val db = readableDatabase

        val orderBy = when (sortType) {
            SortType.NONE -> "$COL_ID ASC"
            SortType.CATEGORY -> "$COL_CATEGORY ASC, $COL_NAME ASC"
            SortType.NAME -> "$COL_NAME ASC"
            SortType.WEIGHT -> "$COL_WEIGHT DESC"
        }

        val (query, args) = if (!keyword.isNullOrBlank()) {
            "SELECT * FROM $TABLE_INGREDIENT WHERE $COL_NAME LIKE ? ORDER BY $orderBy" to
                    arrayOf("%$keyword%")
        } else {
            "SELECT * FROM $TABLE_INGREDIENT ORDER BY $orderBy" to null
        }

        val results = mutableListOf<Ingredient>()
        db.rawQuery(query, args).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME))
                val category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY))
                val weight = cursor.getInt(cursor.getColumnIndexOrThrow(COL_WEIGHT))
                val purchaseDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_PURCHASE_DATE))

                results.add(Ingredient(id, name, category, weight, purchaseDate))
            }
        }
        return results
    }

    fun updateIngredient(ingredient: Ingredient): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAME, ingredient.name)
            put(COL_CATEGORY, ingredient.category)
            put(COL_WEIGHT, ingredient.weightInGrams)
            put(COL_PURCHASE_DATE, ingredient.purchaseDate)
        }

        val where = "$COL_ID = ?"
        val whereArgs = arrayOf(ingredient.id.toString())

        return db.update(TABLE_INGREDIENT, values, where, whereArgs)
    }

}