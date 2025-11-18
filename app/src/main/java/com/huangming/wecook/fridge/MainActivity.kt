package com.huangming.wecook.fridge

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.PopupMenu
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.huangming.wecook.R
import com.huangming.wecook.assistant.RecipeAssistantActivity
import com.huangming.wecook.reciperepo.RecipeRepoActivity
import com.huangming.wecook.sqlitedb.DBHelper
import com.huangming.wecook.fridge.Ingredient
import com.huangming.wecook.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: IngredientAdapter
    private var sortType= SortType.NONE
    private lateinit var myDBHelper: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.imageRecipes.setOnClickListener {
            val intent = Intent(this, RecipeRepoActivity::class.java)
            startActivity(intent)
        }
        binding.imageAssistant.setOnClickListener {
            val intent = Intent(this, RecipeAssistantActivity::class.java)
            startActivity(intent)
        }

        myDBHelper = DBHelper.getInstance(this)
        binding.recyclerIngredients.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        adapter = IngredientAdapter(emptyList(), this) { ingredient ->
            showDeleteDialog(ingredient)
        }
        binding.recyclerIngredients.adapter = adapter

        updateIngredientList()

        binding.btnSort.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menuInflater.inflate(R.menu.menu_sort_fridge, popup.menu)

            popup.setOnMenuItemClickListener { item ->
                sortType = when (item.itemId) {
                    R.id.action_sort_none -> SortType.NONE
                    R.id.action_sort_category -> SortType.CATEGORY
                    R.id.action_sort_name -> SortType.NAME
                    R.id.action_sort_weight -> SortType.WEIGHT
                    else -> SortType.NONE
                }
                updateIngredientList()
                true
            }
            popup.show()
        }

        binding.btnSearch.setOnClickListener {
            updateIngredientList()
        }

        binding.btnAddIngredients.setOnClickListener {
            val intent = Intent(this, AddIngredientActivity::class.java)
            startActivity(intent)
        }

    }

    private fun showDeleteDialog(ingredient: Ingredient) {
        AlertDialog.Builder(this)
            .setTitle("Delete Ingredient")
            .setMessage("Are you sure you want to delete ${ingredient.name} ?")
            .setPositiveButton("delete") { _, _ ->
                myDBHelper.deleteRepairById(ingredient.id)
                updateIngredientList()
            }
            .setNegativeButton("cancel", null)
            .show()
    }

    private fun updateIngredientList() {
        val keyword = binding.editSearch.text.toString()
        val results = myDBHelper.searchIngredients(keyword, sortType)
        adapter.updateData(results)
    }

    override fun onResume() {
        super.onResume()
        updateIngredientList()
    }
}

enum class SortType {
    NONE,
    CATEGORY,
    NAME,
    WEIGHT
}