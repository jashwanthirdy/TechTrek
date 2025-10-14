package com.example.techtrek

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.android.volley.VolleyError
import org.json.JSONObject
import org.json.JSONException

class AiActivity2 : AppCompatActivity() {

    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var adapter: ChatAdapter
    private val messageList = mutableListOf<Message>()
    private lateinit var requestQueue: RequestQueue

    // Server configuration - update this URL to match your server
    private val serverUrl = "http://10.130.232.71/app_db/chatbot.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ai)

        // Handle system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initializeViews()
        setupRecyclerView()
        setupClickListeners()
        
        // Initialize Volley request queue
        requestQueue = Volley.newRequestQueue(this)
    }

    private fun initializeViews() {
        chatRecyclerView = findViewById(R.id.chatRecyclerView)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
    }

    private fun setupRecyclerView() {
        adapter = ChatAdapter(messageList)
        chatRecyclerView.layoutManager = LinearLayoutManager(this)
        chatRecyclerView.adapter = adapter
    }

    private fun setupClickListeners() {
        // Send button click
        btnSend.setOnClickListener {
            val userMessage = etMessage.text.toString().trim()
            if (userMessage.isNotEmpty()) {
                addMessageToChat("User", userMessage)
                etMessage.text.clear()
                sendMessageToBot(userMessage)
            } else {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show()
            }
        }

        // Back button
        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            finish()
        }
    }

    private fun addMessageToChat(sender: String, content: String) {
        messageList.add(Message(sender, content))
        adapter.notifyItemInserted(messageList.size - 1)
        chatRecyclerView.scrollToPosition(messageList.size - 1)
    }

    private fun sendMessageToBot(userMessage: String) {
        // Show loading message
        addMessageToChat("Bot", "Thinking...")

        val jsonBody = JSONObject().apply {
            put("message", userMessage)
        }

        val request = JsonObjectRequest(
            Request.Method.POST,
            serverUrl,
            jsonBody,
            { response ->
                try {
                    // Remove the loading message
                    if (messageList.isNotEmpty() && messageList.last().content == "Thinking...") {
                        messageList.removeAt(messageList.size - 1)
                        adapter.notifyItemRemoved(messageList.size)
                    }

                    val status = response.optString("status", "error")
                    val botReply = response.optString("reply", "Sorry, I couldn't understand that.")
                    
                    if (status == "success") {
                        addMessageToChat("Bot", botReply)
                    } else {
                        addMessageToChat("Bot", "Error: $botReply")
                    }
                } catch (e: JSONException) {
                    addMessageToChat("Bot", "Error parsing response. Please try again.")
                }
            },
            { error ->
                // Remove the loading message
                if (messageList.isNotEmpty() && messageList.last().content == "Thinking...") {
                    messageList.removeAt(messageList.size - 1)
                    adapter.notifyItemRemoved(messageList.size)
                }

                val errorMessage = when {
                    error.networkResponse == null -> "Network error. Please check your internet connection."
                    error.networkResponse.statusCode == 404 -> "Server not found. Please check the server URL."
                    error.networkResponse.statusCode >= 500 -> "Server error. Please try again later."
                    else -> "Network error, please try again."
                }
                
                addMessageToChat("Bot", errorMessage)
                
                // Log the error for debugging
                error.printStackTrace()
            }
        )

        // Add timeout and retry policy
        request.retryPolicy = com.android.volley.DefaultRetryPolicy(
            10000, // 10 seconds timeout
            1, // 1 retry
            com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )

        requestQueue.add(request)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::requestQueue.isInitialized) {
            requestQueue.cancelAll { true }
        }
    }
}




