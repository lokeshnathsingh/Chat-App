package com.company.chatapp.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.company.chatapp.databinding.ReceiveMessagesItemBinding;
import com.company.chatapp.databinding.SendMessagesItemBinding;
import com.company.chatapp.models.MessagesModel;

import java.util.ArrayList;

public class MessagesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_SENT_MESSAGE=1;
    private static final int VIEW_TYPE_RECEIVED_MESSAGE=2;
    ArrayList<MessagesModel> messagesModelArrayList;
    OnMessageClickListener onMessageClickListener;
    String currUserId;

    public MessagesAdapter(ArrayList<MessagesModel> messagesModelArrayList,String currUserId,OnMessageClickListener onMessageClickListener) {
        this.messagesModelArrayList = messagesModelArrayList;
        this.currUserId=currUserId;
        this.onMessageClickListener=onMessageClickListener;
    }

    public static class SentMessagesViewHolder extends RecyclerView.ViewHolder {

        SendMessagesItemBinding binding;

        public SentMessagesViewHolder(
                @NonNull SendMessagesItemBinding binding
        ) {
            super(binding.getRoot());

            this.binding = binding;
        }
    }

    public static class ReceivedMessagesViewHolder extends RecyclerView.ViewHolder {

        ReceiveMessagesItemBinding binding;

        public ReceivedMessagesViewHolder(
                @NonNull ReceiveMessagesItemBinding binding
        ) {
            super(binding.getRoot());

            this.binding = binding;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        RecyclerView.ViewHolder viewHolder;
        LayoutInflater inflater =
                LayoutInflater.from(parent.getContext());

        if (viewType == VIEW_TYPE_SENT_MESSAGE) {

            SendMessagesItemBinding binding =
                    SendMessagesItemBinding.inflate(
                            inflater,
                            parent,
                            false
                    );

            viewHolder= new SentMessagesViewHolder(binding);

        } else {

            ReceiveMessagesItemBinding binding =
                    ReceiveMessagesItemBinding.inflate(
                            inflater,
                            parent,
                            false
                    );

            viewHolder= new ReceivedMessagesViewHolder(binding);
        }
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecyclerView.ViewHolder holder,
            int position
    ) {
        MessagesModel message = messagesModelArrayList.get(position);

        if (holder instanceof SentMessagesViewHolder) {
            ((SentMessagesViewHolder) holder).binding.textViewMessageSent.setText(message.getMessage());
            ((SentMessagesViewHolder) holder).binding.textViewMessageSent.setOnLongClickListener(view ->  {
                onMessageClickListener.onMessageClicked(message);
                return true;
            });
        } else if (holder instanceof ReceivedMessagesViewHolder) {
            ((ReceivedMessagesViewHolder) holder).binding.textViewMessageRec.setText(message.getMessage());
            ((ReceivedMessagesViewHolder) holder).binding.textViewMessageRec.setOnLongClickListener(view -> {
                onMessageClickListener.onMessageClicked(message);
                return true;
            });
        }
    }
    @Override
    public int getItemCount() {
        return messagesModelArrayList.size();
    }
    public int getItemViewType(int position){

        if(messagesModelArrayList.get(position).getSenderId().equals(currUserId)){
            return VIEW_TYPE_SENT_MESSAGE;
        }else {
            return VIEW_TYPE_RECEIVED_MESSAGE;
        }
    }
    public interface OnMessageClickListener{
        void onMessageClicked(MessagesModel messagesModel);
    }
}