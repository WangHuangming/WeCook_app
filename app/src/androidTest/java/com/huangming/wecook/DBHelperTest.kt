package com.huangming.wecook

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.huangming.wecook.sqlitedb.DBHelper
import com.huangming.wecook.fridge.Ingredient
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DBHelperTest {

    private lateinit var dbHelper: DBHelper
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()

        context.deleteDatabase("fridge.db")
        dbHelper = DBHelper.getInstance(context)
    }

    @After
    fun tearDown() {
        dbHelper.close()
    }

    @Test
    fun verifyDatabaseFile() {
        val dbPath = context.getDatabasePath("fridge.db")
        println("DB Path: ${dbPath.absolutePath}")
        println("Exists before test? ${dbPath.exists()}")

        val id = dbHelper.insertIngredient(
            Ingredient(
                name = "Carrot",
                category = "Vegetable",
                weightInGrams = 120,
                purchaseDate = "2025-09-22"
            )
        )

        println("Inserted row ID: $id")
        println("Exists after insert? ${dbPath.exists()}")
    }

    @Test
    fun testInsertAndQuery() {
        val ingredient = Ingredient(
            name = "Tomato",
            category = "Vegetable",
            weightInGrams = 150,
            purchaseDate = "2025-09-22"
        )

        val newRowId = dbHelper.insertIngredient(ingredient)
        assertTrue("Insert failed", newRowId > 0)

        val allItems = dbHelper.searchIngredients()
        assertEquals(1, allItems.size)

        val fetched = allItems[0]
        assertEquals("Tomato", fetched.name)
        assertEquals("Vegetable", fetched.category)
        assertEquals(150, fetched.weightInGrams)
        assertEquals("2025-09-22", fetched.purchaseDate)
    }

    @Test
    fun testInsertAndSearch() {
        val ingredient = Ingredient(
            name = "Tomato",
            category = "Vegetable",
            weightInGrams = 150,
            purchaseDate = "2025-09-22"
        )

        val newRowId = dbHelper.insertIngredient(ingredient)
        assertTrue("Insert failed", newRowId > 0)

        val allItems = dbHelper.searchIngredients("Tomato")
        assertEquals(1, allItems.size)

        val fetched = allItems[0]
        assertEquals("Tomato", fetched.name)
        assertEquals("Vegetable", fetched.category)
        assertEquals(150, fetched.weightInGrams)
        assertEquals("2025-09-22", fetched.purchaseDate)
    }

    @Test
    fun testDelete() {
        val ingredient = Ingredient(
            name = "Milk",
            category = "Dairy",
            weightInGrams = 1000,
            purchaseDate = "2025-09-22"
        )
        val newRowId = dbHelper.insertIngredient(ingredient)
        assertTrue(newRowId > 0)

        val allItems = dbHelper.searchIngredients()
        assertEquals(1, allItems.size)

        val insertedId = allItems[0].id

        val deletedRows = dbHelper.deleteRepairById(insertedId)
        assertEquals(1, deletedRows)

        val remainingItems = dbHelper.searchIngredients()
        assertTrue(remainingItems.isEmpty())
    }

    @Test
    fun testInsertAndSearchMultipleString() {
        val ingredient1 = Ingredient(
            name = "Tomato",
            category = "Vegetable",
            weightInGrams = 150,
            purchaseDate = "2025-09-22"
        )

        val newRowId1 = dbHelper.insertIngredient(ingredient1)

        val ingredient2 = Ingredient(
            name = "Potato",
            category = "Vegetable",
            weightInGrams = 150,
            purchaseDate = "2025-09-22"
        )

        val newRowId2 = dbHelper.insertIngredient(ingredient2)

        assertTrue("Insert failed", newRowId1 > 0 && newRowId2 > 0)

        val allItems = dbHelper.searchIngredients("to")
        assertEquals(2, allItems.size)

        val fetched1 = allItems[0]
        assertEquals("Tomato", fetched1.name)
        assertEquals("Vegetable", fetched1.category)
        assertEquals(150, fetched1.weightInGrams)
        assertEquals("2025-09-22", fetched1.purchaseDate)

        val fetched2 = allItems[1]
        assertEquals("Potato", fetched2.name)
        assertEquals("Vegetable", fetched2.category)
        assertEquals(150, fetched2.weightInGrams)
        assertEquals("2025-09-22", fetched2.purchaseDate)
    }

}

