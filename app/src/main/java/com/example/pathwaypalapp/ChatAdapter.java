package com.example.pathwaypalapp;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseUser;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int USER_MESSAGE = 1;
    private static final int BOT_MESSAGE = 2;

    private List<ChatMessage> chatMessages;
    private FirebaseUser firebaseUser;

    public ChatAdapter(List<ChatMessage> chatMessages) {
        this.chatMessages = chatMessages;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        switch (viewType) {
            case USER_MESSAGE:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_message, parent, false);
                return new UserMessageViewHolder(view);
            case BOT_MESSAGE:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bot_message, parent, false);
                return new BotMessageViewHolder(view);
        }
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage chatMessage = chatMessages.get(position);
        switch (holder.getItemViewType()) {
            case USER_MESSAGE:
                ((UserMessageViewHolder) holder).bind(chatMessage, firebaseUser);
                break;
            case BOT_MESSAGE:
                ((BotMessageViewHolder) holder).bind(chatMessage);
                break;
        } }

    @Override
    public int getItemCount() {
        return chatMessages.size(); }

    @Override
    public int getItemViewType(int position) {
        return chatMessages.get(position).getType();
    }

    static class UserMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageTextView;
        CircleImageView profileimage;

        UserMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageTextView = itemView.findViewById(R.id.messageTextView);
            profileimage = itemView.findViewById(R.id.profile_image);
        }

        void bind(ChatMessage chatMessage, FirebaseUser firebaseUser) {
            messageTextView.setText(chatMessage.getMessage());
            // Load user's profile image if needed
        }
    }

    static class BotMessageViewHolder extends RecyclerView.ViewHolder {
        TextView botMsgTextView;

        BotMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            botMsgTextView = itemView.findViewById(R.id.bot_msg);
        }
        void bind(ChatMessage chatMessage) {
            botMsgTextView.setText(chatMessage.getMessage());
        }
    }
}