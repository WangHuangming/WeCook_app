package com.huangming.wecook.assistant

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.huangming.wecook.databinding.ActivityRecipeAssistantBinding
import com.huangming.wecook.fridge.MainActivity
import com.huangming.wecook.mysql.RetrofitClient
import com.huangming.wecook.mysql.WebInterface
import com.huangming.wecook.reciperepo.RecipeRepoActivity
import retrofit2.Call
import retrofit2.Callback

class RecipeAssistantActivity : AppCompatActivity() {

    private lateinit var myWebInterface: WebInterface
    private lateinit var binding: ActivityRecipeAssistantBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding= ActivityRecipeAssistantBinding.inflate(layoutInflater)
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
        binding.imageFridge.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        val recyclerView = binding.recyclerviewChatHistory
        val chatAdapter = ChatAdapter(mutableListOf())
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = chatAdapter

        myWebInterface= RetrofitClient.webInterface
        updateChatHistory(chatAdapter)

        binding.btnSend.setOnClickListener {
            val msgContent = binding.editMsgBox.text.toString()
            if (msgContent.isNotEmpty()) {
                binding.editMsgBox.text.clear()
                myWebInterface.insertMessage(Message(null,msgContent, "user")).enqueue(object : Callback<Int> {
                    override fun onResponse(
                        call: Call<Int>,
                        response: retrofit2.Response<Int>
                    ) {
                        if (response.isSuccessful) {
                            val id: Int? = response.body()
                            Log.d("Paul", "success, target id: $id")
                        }
                        updateChatHistory(chatAdapter)
                    }

                    override fun onFailure(call: Call<Int>, t: Throwable) {
                        Log.d("Paul", "fail",t)
                    }
                })
            }
        }
    }

    fun updateChatHistory(chatAdapter: ChatAdapter){
        val call: Call<List<Message>> = myWebInterface.getAllMessages()
        call.enqueue(object : Callback<List<Message>> {
            override fun onResponse(
                call: Call<List<Message>>,
                response: retrofit2.Response<List<Message>>
            ) {
                if (response.isSuccessful) {
                    val messages: List<Message>? = response.body()
                    chatAdapter.updateData(messages ?: emptyList())
                }
            }

            override fun onFailure(call: Call<List<Message>>, t: Throwable) {
                Log.d("Paul", "get chat history fail",t)
            }
        })
    }
}