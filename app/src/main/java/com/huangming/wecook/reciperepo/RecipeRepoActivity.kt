package com.huangming.wecook.reciperepo

import android.content.Intent
import android.os.Bundle
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.huangming.wecook.R
import com.huangming.wecook.assistant.RecipeAssistantActivity
import com.huangming.wecook.databinding.ActivityRecipeRepoBinding
import com.huangming.wecook.fridge.MainActivity
import com.huangming.wecook.mysql.RetrofitClient
import com.huangming.wecook.mysql.WebInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RecipeRepoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeRepoBinding

    enum class SortType { NONE, TITLE, DATE }

    private var sortType=SortType.NONE

    private lateinit var myWebInterface: WebInterface

    private lateinit var recipeAdapter: RecipeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding= ActivityRecipeRepoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.imageAssistant.setOnClickListener {
            val intent = Intent(this, RecipeAssistantActivity::class.java)
            startActivity(intent)
        }
        binding.imageFridge.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        recipeAdapter = RecipeAdapter(emptyList(),this)
        binding.recyclerRecipes.layoutManager = LinearLayoutManager(this)
        binding.recyclerRecipes.adapter = recipeAdapter

        myWebInterface= RetrofitClient.webInterface

        binding.btnSearch.setOnClickListener {
            updateRecipeList()
        }

        binding.btnSort.setOnClickListener {
            val popup = PopupMenu(this, it)
            popup.menuInflater.inflate(R.menu.menu_sort_recipe, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                sortType = when (item.itemId) {
                    R.id.action_sort_title -> SortType.TITLE
                    R.id.action_sort_date -> SortType.DATE
                    else -> SortType.NONE
                }
                updateRecipeList()
                true
            }
            popup.show()
        }

        binding.btnAddRecipes.setOnClickListener {
            val intent = Intent(this, AddRecipeActivity::class.java)
            startActivity(intent)
        }

        recipeAdapter.setOnItemLongClickListener { recipe ->
            AlertDialog.Builder(this)
                .setTitle("Delete Recipe")
                .setMessage("Are you sure you want to delete '${recipe.title}'?")
                .setPositiveButton("delete") { _, _ ->
                    myWebInterface.deleteRecipeById(recipe.id!!).enqueue(object : Callback<Void> {
                        override fun onResponse(call: Call<Void>, response: Response<Void>) {
                            updateRecipeList()
                        }

                        override fun onFailure(call: Call<Void>, t: Throwable) {
                            Toast.makeText(this@RecipeRepoActivity, "Delete failed", Toast.LENGTH_SHORT).show()
                        }
                    })
                }
                .setNegativeButton("cancel", null)
                .show()
        }
        updateRecipeList()
    }

    private fun updateRecipeList() {
        val query = binding.editSearch.text.toString().trim()
        val sort = when (sortType) {
            SortType.NONE -> "NONE"
            SortType.TITLE -> "TITLE"
            SortType.DATE -> "DATE"
        }

        myWebInterface.searchRecipes(query, sort).enqueue(object : Callback<List<Recipe>> {
            override fun onResponse(call: Call<List<Recipe>>, response: Response<List<Recipe>>) {
                if (response.isSuccessful) {
                    recipeAdapter.updateData(response.body() ?: emptyList())
                }
            }

            override fun onFailure(call: Call<List<Recipe>>, t: Throwable) {
                Toast.makeText(this@RecipeRepoActivity, "Fetch failed", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        updateRecipeList()
    }
}