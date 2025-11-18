package com.huangming.wecook.fridge

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.huangming.wecook.R


class IngredientAdapter(
    private var items: List<Ingredient>,
    private val context: Context,
    private val onLongClick: (Ingredient) -> Unit
) : RecyclerView.Adapter<IngredientAdapter.IngredientViewHolder>() {


     class IngredientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textName: TextView = itemView.findViewById(R.id.text_name)
        private val textCategory: TextView = itemView.findViewById(R.id.text_category)
        private val textWeight: TextView = itemView.findViewById(R.id.text_weight)
        private val textDate: TextView = itemView.findViewById(R.id.text_purchase_date)

        fun bind(item: Ingredient, onLongClick: (Ingredient) -> Unit) {
            textName.text = item.name
            textCategory.text = item.category
            textWeight.text = buildString {
                append(item.weightInGrams.toString())
                append(" g")
            }
            textDate.text = item.purchaseDate

            itemView.setOnLongClickListener {
                onLongClick(item)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IngredientViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ingredient, parent, false)
        return IngredientViewHolder(view)
    }

    override fun onBindViewHolder(holder: IngredientViewHolder, position: Int) {
        val ingredient = items[position]
        holder.bind(items[position],onLongClick)
        holder.itemView.setOnClickListener {
            val intent = Intent(context, AddIngredientActivity::class.java)
            intent.putExtra("ingredient_id", ingredient.id)
            intent.putExtra("ingredient_name", ingredient.name)
            intent.putExtra("ingredient_category", ingredient.category)
            intent.putExtra("ingredient_weight", ingredient.weightInGrams)
            intent.putExtra("ingredient_purchase_date", ingredient.purchaseDate)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Ingredient>) {
        items = newItems
        notifyDataSetChanged()
    }
}