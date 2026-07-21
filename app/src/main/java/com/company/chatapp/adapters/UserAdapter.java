package com.company.chatapp.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.company.chatapp.R;
import com.company.chatapp.databinding.UserItemLayoutBinding;
import com.company.chatapp.models.User;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UsersViewHolder> {


    ArrayList<User> userArrayList;
    OnUserClickListener onUserClickListener;


    public UserAdapter(
            ArrayList<User> userArrayList,
            OnUserClickListener onUserClickListener
    ) {

        this.userArrayList = userArrayList;
        this.onUserClickListener = onUserClickListener;
    }


    @NonNull
    @Override
    public UsersViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {


        UserItemLayoutBinding binding =
                UserItemLayoutBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                );


        return new UsersViewHolder(binding);
    }


    @Override
    public void onBindViewHolder(
            @NonNull UsersViewHolder holder,
            int position
    ) {


        User user = userArrayList.get(position);

        holder.binding.textViewUserId.setText(
                user.getUserName()
        );

        String imageUrl = user.getImageUrl();


        if (
                imageUrl == null ||
                        imageUrl.isEmpty() ||
                        imageUrl.equals("null")
        ) {


            holder.binding.imageViewUserItem
                    .setImageResource(R.drawable.account);
        }


        else {


            Picasso.get()
                    .load(imageUrl)
                    .placeholder(R.drawable.account)
                    .error(R.drawable.account)
                    .into(
                            holder.binding.imageViewUserItem
                    );
        }


        holder.itemView.setOnClickListener(
                v -> {

                    if (onUserClickListener != null) {

                        onUserClickListener.onUserClick(user);
                    }
                }
        );
    }


    @Override
    public int getItemCount() {

        return userArrayList.size();
    }


    public static class UsersViewHolder
            extends RecyclerView.ViewHolder {


        UserItemLayoutBinding binding;


        public UsersViewHolder(
                @NonNull UserItemLayoutBinding binding
        ) {


            super(binding.getRoot());

            this.binding = binding;
        }
    }


    public interface OnUserClickListener {

        void onUserClick(User user);
    }
}