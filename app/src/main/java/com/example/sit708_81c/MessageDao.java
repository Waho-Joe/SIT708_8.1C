package com.example.sit708_81c;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MessageDao {

    @Insert
    void insertMessage(Message message);

    @Query("SELECT * FROM messages WHERE userId = :userId ORDER BY messageId ASC")
    List<Message> getMessagesByUserId(int userId);
}
