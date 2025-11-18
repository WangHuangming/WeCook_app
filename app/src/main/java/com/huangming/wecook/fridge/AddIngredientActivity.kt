package com.huangming.wecook.fridge

import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.os.Bundle
import android.view.View
import android.widget.DatePicker
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.huangming.wecook.sqlitedb.DBHelper
import com.huangming.wecook.fridge.Ingredient
import com.huangming.wecook.databinding.ActivityAddIngredientBinding
import java.util.Calendar


class AddIngredientActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddIngredientBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding= ActivityAddIngredientBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val myDBHelper= DBHelper.getInstance(this)

        val target_id:Int=intent.getIntExtra("ingredient_id",-1)
        if(target_id!=-1){
            binding.edittextName.setText(intent.getStringExtra("ingredient_name"))
            binding.edittextType.setText(intent.getStringExtra("ingredient_category"))
            binding.edittextWeight.setText(intent.getIntExtra("ingredient_weight",0).toString())
            binding.edittextPurchaseDate.setText(intent.getStringExtra("ingredient_purchase_date"))
        }

        binding.edittextPurchaseDate.setOnClickListener({ v: View? ->
            val calendar: Calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                this,
                OnDateSetListener { view: DatePicker?, year: Int, month: Int, dayOfMonth: Int ->
                    var monthPart = (month + 1).toString()
                    if (month + 1 < 10) {
                        monthPart = "0" + (month + 1)
                    }
                    var dayPart = dayOfMonth.toString()
                    if (dayOfMonth < 10) {
                        dayPart = "0" + dayOfMonth
                    }
                    binding.edittextPurchaseDate.setText(year.toString() + "-" + monthPart + "-" + dayPart)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        })

        binding.btnSave.setOnClickListener {
            val name = binding.edittextName.text.toString().trim().lowercase()
            val type = binding.edittextType.text.toString().trim()
            val weightText = binding.edittextWeight.text.toString().trim()
            val purchaseDate = binding.edittextPurchaseDate.text.toString().trim()

            if (name.isEmpty() || type.isEmpty() || weightText.isEmpty() || purchaseDate.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val weight = weightText.toIntOrNull()
            if (weight == null || weight <= 0) {
                Toast.makeText(this, "weight must be a positive integer", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if(target_id!=-1) {
                myDBHelper.updateIngredient(Ingredient(target_id, name, type, weight, purchaseDate))
                Toast.makeText(this@AddIngredientActivity, "Update Success", Toast.LENGTH_SHORT)
                    .show()
            }else {
                myDBHelper.insertIngredient(Ingredient(0, name, type, weight, purchaseDate))
                Toast.makeText(this@AddIngredientActivity, "Add Success", Toast.LENGTH_SHORT)
                    .show()
            }

            finish()
        }

        binding.btnCancel.setOnClickListener { finish() }


    }
}