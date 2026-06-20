package com.example;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    public static class ChatItem {
        public boolean isUser;
        public String senderName;
        public String text;

        public ChatItem(boolean isUser, String senderName, String text) {
            this.isUser = isUser;
            this.senderName = senderName;
            this.text = text;
        }
    }

    private final List<ChatItem> chatList;

    public ChatAdapter(List<ChatItem> chatList) {
        this.chatList = chatList;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatItem item = chatList.get(position);

        if (item.isUser) {
            holder.layoutUser.setVisibility(View.VISIBLE);
            holder.layoutAI.setVisibility(View.GONE);
            holder.txtUser.setText(item.text);
        } else {
            holder.layoutUser.setVisibility(View.GONE);
            holder.layoutAI.setVisibility(View.VISIBLE);
            holder.txtSenderName.setText(item.senderName);
            holder.txtAI.setText(item.text);
        }
    }

    @Override
    public int getItemCount() {
        return chatList.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layoutUser;
        LinearLayout layoutAI;
        TextView txtUser;
        TextView txtSenderName;
        TextView txtAI;

        ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutUser = itemView.findViewById(R.id.layoutUser);
            layoutAI = itemView.findViewById(R.id.layoutAI);
            txtUser = itemView.findViewById(R.id.txtUser);
            txtSenderName = itemView.findViewById(R.id.txtSenderName);
            txtAI = itemView.findViewById(R.id.txtAI);
        }
    }
}
