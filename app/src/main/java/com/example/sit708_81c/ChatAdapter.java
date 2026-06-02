package com.example.sit708_81c;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder>{
    private final List<Message> messages;

    public ChatAdapter(List<Message> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);

        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        Message message = messages.get(position);

        holder.tvMessage.setText(message.getContent());
        holder.tvTimestamp.setText(message.getTimestamp());

        if (message.isFromUser()) {
            holder.messageContainer.setGravity(Gravity.END);
            holder.bubbleContainer.setBackgroundResource(R.drawable.bg_bubble_user);
            holder.tvSender.setText("You");
        } else {
            holder.messageContainer.setGravity(Gravity.START);
            holder.bubbleContainer.setBackgroundResource(R.drawable.bg_bubble_llm);
            holder.tvSender.setText("LLM");
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public void addMessage(Message message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    public void setMessages(List<Message> newMessages) {
        messages.clear();
        messages.addAll(newMessages);
        notifyDataSetChanged();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {

        LinearLayout messageContainer;
        LinearLayout bubbleContainer;
        TextView tvSender;
        TextView tvMessage;
        TextView tvTimestamp;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);

            messageContainer = itemView.findViewById(R.id.messageContainer);
            bubbleContainer = itemView.findViewById(R.id.bubbleContainer);
            tvSender = itemView.findViewById(R.id.tvSender);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }
    }
}
