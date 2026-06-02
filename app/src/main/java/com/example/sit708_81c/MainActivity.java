package com.example.sit708_81c;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private EditText etUsername;
    private Button btnGo;

    private AppDatabase database;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etUsername = findViewById(R.id.etUsername);
        btnGo = findViewById(R.id.btnGo);

        database = AppDatabase.getDatabase(this);

        btnGo.setOnClickListener(v -> loginUser());
    }
    private void loginUser() {
        String username = etUsername.getText().toString().trim();

        if (username.isEmpty()) {
            Toast.makeText(this, "Please enter your username", Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            User existingUser = database.userDao().getUserByUsername(username);

            int userId;

            if (existingUser == null) {
                User newUser = new User(username, getCurrentTime());
                long newId = database.userDao().insertUser(newUser);
                userId = (int) newId;
            } else {
                userId = existingUser.getUserId();
            }

            int finalUserId = userId;

            runOnUiThread(() -> {
                Toast.makeText(
                        this,
                        "Welcome " + username,
                        Toast.LENGTH_SHORT
                ).show();

                Intent intent = new Intent(this, ChatActivity.class);
                intent.putExtra("userId", finalUserId);
                intent.putExtra("username", username);
                startActivity(intent);
            });
        });
    }

    private String getCurrentTime() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault());
        return formatter.format(new Date());
    }
}