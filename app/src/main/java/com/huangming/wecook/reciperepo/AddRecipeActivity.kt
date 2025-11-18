package com.huangming.wecook.reciperepo

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.huangming.wecook.R
import com.huangming.wecook.databinding.ActivityAddRecipeBinding
import com.huangming.wecook.mysql.RetrofitClient
import com.huangming.wecook.mysql.WebInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddRecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddRecipeBinding
    private lateinit var myWebInterface: WebInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding= ActivityAddRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val modifyId:Int?=intent.getIntExtra("recipe_id",-1)
        if(modifyId!=-1) {
            binding.edittextTitle.setText(intent.getStringExtra("recipe_title"))
            binding.edittextDate.setText(intent.getStringExtra("recipe_date"))
            binding.edittextDescription.setText(intent.getStringExtra("recipe_description"))
            binding.edittextIngredient.setText(intent.getStringExtra("recipe_ingredients"))
            binding.edittextSteps.setText(intent.getStringExtra("recipe_steps"))
        }
        myWebInterface= RetrofitClient.webInterface

        binding.btnCancel.setOnClickListener { finish() }

        binding.btnSave.setOnClickListener {
            val title = binding.edittextTitle.text.toString().trim()
            val date = binding.edittextDate.text.toString().trim()
            val description = binding.edittextDescription.text.toString().trim()
            val ingredients = binding.edittextIngredient.text.toString().trim()
            val steps = binding.edittextSteps.text.toString().trim()

            if (title.isEmpty() || date.isEmpty() || description.isEmpty() || ingredients.isEmpty() || steps.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }else if(modifyId==-1) {
                val newRecipe = Recipe(null, title, date, description, ingredients, steps)
                myWebInterface.insertRecipe(newRecipe).enqueue(object : Callback<Int> {
                    override fun onResponse(
                        call: Call<Int>,
                        response: Response<Int>
                    ) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@AddRecipeActivity, "Success", Toast.LENGTH_SHORT)
                                .show()
                            Log.d("paul", "Recipe inserted with ID: ${response.body()}")
                            finish()
                        }
                    }
                    override fun onFailure(call: Call<Int>, t: Throwable) {
                        Log.d("paul", "Insert recipe fail",t)
                    }
                })
            } else {
                val newRecipe = Recipe(modifyId, title, date, description, ingredients, steps)
                myWebInterface.updateRecipe(newRecipe).enqueue(object : Callback<Void> {
                    override fun onResponse(
                        call: Call<Void>,
                        response: Response<Void>
                    ) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@AddRecipeActivity, "Success", Toast.LENGTH_SHORT)
                                .show()
                            Log.d("paul", "Recipe updated with ID: ${modifyId}")
                            finish()
                        }
                    }
                    override fun onFailure(call: Call<Void>, t: Throwable) {
                        Log.d("paul", "Update recipe fail",t)
                    }
                })
            }

        }
    }
}