package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.techtrek.retrofit.ChatRequest
import com.example.techtrek.retrofit.ChatResponse
import com.example.techtrek.retrofit.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AiActivity2 : AppCompatActivity() {

    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var adapter: ChatAdapter
    private val messageList = mutableListOf<Message>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ai)

        // Ensure keyboard pushes layout up
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        // Adjust for system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        chatRecyclerView = findViewById(R.id.chatRecyclerView)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)

        adapter = ChatAdapter(messageList)
        chatRecyclerView.layoutManager = LinearLayoutManager(this)
        chatRecyclerView.adapter = adapter

        // Send message on button click
        btnSend.setOnClickListener {
            val userMessage = etMessage.text.toString().trim()
            if (userMessage.isNotEmpty()) {
                addMessageToChat("User", userMessage)
                etMessage.text.clear()
                sendMessageToBot(userMessage)
            }
        }

        // Back button redirects to CareerguideActivity
        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            startActivity(Intent(this, CareerguideActivity::class.java))
            finish()
        }
    }

    private fun addMessageToChat(sender: String, content: String) {
        messageList.add(Message(sender, content))
        adapter.notifyItemInserted(messageList.size - 1)
        chatRecyclerView.scrollToPosition(messageList.size - 1)
    }

    private fun sendMessageToBot(userMessage: String) {
        val request = ChatRequest(userMessage)
        RetrofitClient.instance.sendMessage(request).enqueue(object : Callback<ChatResponse> {
            override fun onResponse(call: Call<ChatResponse>, response: Response<ChatResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val chatResponse = response.body()!!
                    if (chatResponse.status == "success" && chatResponse.messages.isNotEmpty()) {
                        chatResponse.messages.forEach { msg ->
                            addMessageToChat("Bot", msg)
                        }
                    } else {
                        addMessageToChat("Bot", "No response from server.")
                    }
                } else {
                    addMessageToChat("Bot", "Server error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<ChatResponse>, t: Throwable) {
                addMessageToChat("Bot", "Network error: ${t.localizedMessage}")
            }
        })
    }

}
