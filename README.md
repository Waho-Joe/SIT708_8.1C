# SIT708 Task 8.1C - LLM ChatBot App

## Overview

This project is an Android LLM ChatBot App developed for SIT708 Task 8.1C. The app allows users to enter a username, open a chat screen, send messages to an AI chatbot, and receive AI-generated responses.

The application stores users and chat messages locally using Room Database. Each message is displayed in a chat-style interface with message bubbles and timestamps. The app also uses Retrofit to communicate with the Gemini API.

## Features

- Username login
- Chat interface
- Send user messages
- Receive AI chatbot responses
- User and LLM message bubbles
- Timestamp for each message
- Chat history storage
- Local user storage
- RecyclerView message display
- Room Database local persistence
- Retrofit API communication
- Gemini API integration
- Network error handling

## Project Structure

```text
app/src/main/java/com.example.sit708_81c/
├── MainActivity.java
├── ChatActivity.java
├── ChatAdapter.java
├── GeminiApiService.java
├── GeminiRequest.java
├── GeminiResponse.java
├── AppDatabase.java
├── User.java
├── UserDao.java
├── Message.java
└── MessageDao.java

app/src/main/res/layout/
├── activity_main.xml
├── activity_chat.xml
└── item_message.xml

app/src/main/
└── AndroidManifest.xml
