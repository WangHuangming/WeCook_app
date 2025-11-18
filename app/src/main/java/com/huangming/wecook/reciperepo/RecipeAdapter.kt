package com.huangming.wecook.reciperepo

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.huangming.wecook.R

class RecipeAdapter(
    private var recipes: List<Recipe>,
    private val context: Context
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    private var longClickListener: ((Recipe) -> Unit)? = null

    fun setOnItemLongClickListener(listener: (Recipe) -> Unit) {
        longClickListener = listener
    }

    class RecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textName: TextView = itemView.findViewById(R.id.text_name)
        val textCreatedDate: TextView = itemView.findViewById(R.id.text_created_date)


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe, parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipes[position]
        holder.textName.text = recipe.title
        holder.textCreatedDate.text = recipe.createdDate
        Log.d("paul","${recipe.title} ${recipe.createdDate}")

        holder.itemView.setOnLongClickListener {
            longClickListener?.invoke(recipe)
            true
        }
        holder.itemView.setOnClickListener {
            val intent = Intent(context, AddRecipeActivity::class.java)
            intent.putExtra("recipe_id", recipe.id)
            intent.putExtra("recipe_title", recipe.title)
            intent.putExtra("recipe_date", recipe.createdDate)
            intent.putExtra("recipe_description", recipe.description)
            intent.putExtra("recipe_ingredients", recipe.ingredients)
            intent.putExtra("recipe_steps", recipe.steps)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = recipes.size

    fun updateData(newRecipes: List<Recipe>) {
        recipes = newRecipes
        notifyDataSetChanged()
    }
}