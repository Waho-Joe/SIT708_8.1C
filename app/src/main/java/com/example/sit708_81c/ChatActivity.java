package com.example.sit708_81c;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;

public class ChatActivity extends AppCompatActivity {
    private static final String API_KEY = "API_KEY";
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/";

    private TextView tvChatTitle;
    private RecyclerView rvMessages;
    private EditText etMessage;
    private Button btnSend;

    private ChatAdapter chatAdapter;
    private final ArrayList<Message> messageList = new ArrayList<>();

    private AppDatabase database;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private GeminiApiService geminiApiService;

    private int userId = -1;
    private String username = "User";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        userId = getIntent().getIntExtra("userId", -1);
        username = getIntent().getStringExtra("username");

        if (username == null || username.isEmpty()) {
            username = "User";
        }

        tvChatTitle = findViewById(R.id.tvChatTitle);
        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        tvChatTitle.setText("Welcome " + username + "!");

        database = AppDatabase.getDatabase(this);

        chatAdapter = new ChatAdapter(messageList);
        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        rvMessages.setAdapter(chatAdapter);

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        geminiApiService = retrofit.create(GeminiApiService.class);

        loadChatHistory();

        btnSend.setOnClickListener(v -> sendMessage());
    }
    private void loadChatHistory() {
        if (userId == -1) {
            return;
        }

        executorService.execute(() -> {
            ArrayList<Message> oldMessages = new ArrayList<>(
                    database.messageDao().getMessagesByUserId(userId)
            );

            runOnUiThread(() -> {
                chatAdapter.setMessages(oldMessages);

                if (!messageList.isEmpty()) {
                    rvMessages.scrollToPosition(messageList.size() - 1);
                }
            });
        });
    }

    private void sendMessage() {
        String userText = etMessage.getText().toString().trim();

        if (userText.isEmpty()) {
            return;
        }

        etMessage.setText("");

        Message userMessage = new Message(
                userId,
                "USER",
                userText,
                getCurrentTime()
        );

        addAndSaveMessage(userMessage);

        Message typingMessage = new Message(
                userId,
                "LLM",
                "Typing...",
                getCurrentTime()
        );

        chatAdapter.addMessage(typingMessage);
        rvMessages.scrollToPosition(messageList.size() - 1);

        callGemini(userText);
    }

    private void callGemini(String userText) {
        GeminiRequest request = new GeminiRequest(userText);

        Call<GeminiResponse> call = geminiApiService.generateContent(API_KEY, request);

        call.enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(Call<GeminiResponse> call, Response<GeminiResponse> response) {
                removeTypingMessage();

                String reply;

                if (response.isSuccessful() && response.body() != null) {
                    reply = response.body().getReplyText();
                } else {
                    String errorText = "";
                    try {
                        if (response.errorBody() != null) {
                            errorText = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        errorText = e.getMessage();
                    }

                    reply = "Error code: " + response.code() + "\n" + errorText;
                }

                Message llmMessage = new Message(
                        userId,
                        "LLM",
                        reply,
                        getCurrentTime()
                );

                addAndSaveMessage(llmMessage);
            }

            @Override
            public void onFailure(Call<GeminiResponse> call, Throwable t) {
                removeTypingMessage();

                Message errorMessage = new Message(
                        userId,
                        "LLM",
                        "Network error: " + t.getMessage(),
                        getCurrentTime()
                );

                addAndSaveMessage(errorMessage);
            }
        });
    }

    private void addAndSaveMessage(Message message) {
        chatAdapter.addMessage(message);
        rvMessages.scrollToPosition(messageList.size() - 1);

        executorService.execute(() -> database.messageDao().insertMessage(message));
    }

    private void removeTypingMessage() {
        if (!messageList.isEmpty()) {
            int lastIndex = messageList.size() - 1;
            Message lastMessage = messageList.get(lastIndex);

            if (!lastMessage.isFromUser() && "Typing...".equals(lastMessage.getContent())) {
                messageList.remove(lastIndex);
                chatAdapter.notifyItemRemoved(lastIndex);
            }
        }
    }

    private String getCurrentTime() {
        SimpleDateFormat formatter = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        return formatter.format(new Date());
    }
}