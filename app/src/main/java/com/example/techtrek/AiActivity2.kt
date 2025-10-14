package com.example.techtrek

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.ImageButton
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
import org.json.JSONObject

class AiActivity2 : AppCompatActivity() {

    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var adapter: ChatAdapter
    private val messageList = mutableListOf<Message>()
    private lateinit var requestQueue: RequestQueue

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

        chatRecyclerView = findViewById(R.id.chatRecyclerView)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)

        adapter = ChatAdapter(messageList)
        chatRecyclerView.layoutManager = LinearLayoutManager(this)
        chatRecyclerView.adapter = adapter

        // Initialize Volley request queue
        requestQueue = Volley.newRequestQueue(this)

        // Send button click
        btnSend.setOnClickListener {
            val userMessage = etMessage.text.toString().trim()
            if (userMessage.isNotEmpty()) {
                addMessageToChat("User", userMessage)
                etMessage.text.clear()
                sendMessageToBot(userMessage)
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
        // ✅ Use your PC LAN IP (10.130.232.71) instead of localhost
        val url = "http://10.130.232.71/app_db/career_suggestion.php"

        val jsonBody = JSONObject().apply {
            put("message", userMessage)
        }

        val request = JsonObjectRequest(
            Request.Method.POST,
            url,
            jsonBody,
            { response ->
                if (response.optString("status") == "success") {
                    val messagesArray = response.optJSONArray("messages")
                    if (messagesArray != null && messagesArray.length() > 0) {
                        val botReply = (0 until messagesArray.length())
                            .joinToString(" ") { messagesArray.getString(it) }
                        addMessageToChat("Bot", botReply)
                    } else {
                        addMessageToChat("Bot", "No response from server.")
                    }
                } else {
                    addMessageToChat("Bot", response.optString("message", "Something went wrong."))
                }
            },
            { _ ->
                addMessageToChat("Bot", "Network error, please try again.")
            }
        )

        requestQueue.add(request)
    }
}
