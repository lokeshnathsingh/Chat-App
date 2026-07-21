package com.company.chatapp.views;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.company.chatapp.R;
import com.company.chatapp.adapters.MessagesAdapter;
import com.company.chatapp.databinding.ActivityMessagingBinding;
import com.company.chatapp.models.MessagesModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class MessagingActivity extends AppCompatActivity
        implements MessagesAdapter.OnMessageClickListener {


    ActivityMessagingBinding binding;

    String targetUserId;
    String targetUserName;
    String targetUserImageUrl;
    String currUserId;
    String currUserName;

    FirebaseDatabase firebaseDatabase;

    DatabaseReference databaseReference;

    MessagesAdapter messagesAdapter;

    ArrayList<MessagesModel> messagesList;

    ValueEventListener messagesEventListener;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);


        binding = ActivityMessagingBinding.inflate(
                getLayoutInflater()
        );

        setContentView(binding.getRoot());


        firebaseDatabase =
                FirebaseDatabase.getInstance();


        databaseReference =
                firebaseDatabase.getReference("Messages");


        targetUserId =
                getIntent().getStringExtra("targetUserId");

        targetUserName =
                getIntent().getStringExtra("targetUserName");

        targetUserImageUrl =
                getIntent().getStringExtra("targetUserImageUrl");

        currUserId =
                getIntent().getStringExtra("currUserId");

        currUserName =
                getIntent().getStringExtra("currUsername");


        if (
                currUserId == null
                        ||
                        targetUserId == null
        ) {

            Toast.makeText(
                    this,
                    "User information missing",
                    Toast.LENGTH_LONG
            ).show();

            finish();

            return;
        }


        binding.textViewFriendName.setText(
                targetUserName
        );


        if (
                targetUserImageUrl == null
                        ||
                        targetUserImageUrl.equals("null")
                        ||
                        targetUserImageUrl.isEmpty()
        ) {

            binding.imageViewFriendPfp.setImageResource(
                    R.drawable.account_circle_24dp_d9d9d9
            );

        } else {

            Picasso.get()
                    .load(targetUserImageUrl)
                    .placeholder(
                            R.drawable.account_circle_24dp_d9d9d9
                    )
                    .error(
                            R.drawable.account_circle_24dp_d9d9d9
                    )
                    .into(
                            binding.imageViewFriendPfp
                    );
        }


        binding.imageViewGoMain.setOnClickListener(
                view -> finish()
        );


        messagesList =
                new ArrayList<>();


        messagesAdapter =
                new MessagesAdapter(
                        messagesList,
                        currUserId,
                        this
                );


        binding.recyclerViewMessage.setLayoutManager(
                new LinearLayoutManager(this)
        );


        binding.recyclerViewMessage.setAdapter(
                messagesAdapter
        );


        binding.imageViewSendMessage.setOnClickListener(
                view -> {


                    String message =
                            binding.editTextMessage
                                    .getText()
                                    .toString()
                                    .trim();


                    if (message.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Please Send Message",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        sendMessage(message);
                    }
                }
        );


        getMessagesFromDb();
    }

    public void sendMessage(String message) {


        String messageId =
                databaseReference
                        .child(currUserId)
                        .child(targetUserId)
                        .push()
                        .getKey();


        if (messageId == null) {

            return;
        }


        MessagesModel messagesModel =
                new MessagesModel(
                        currUserId,
                        targetUserId,
                        messageId,
                        message
                );

        databaseReference
                .child(currUserId)
                .child(targetUserId)
                .child(messageId)
                .setValue(messagesModel)
                .addOnCompleteListener(task -> {


                    if (task.isSuccessful()) {

                        databaseReference
                                .child(targetUserId)
                                .child(currUserId)
                                .child(messageId)
                                .setValue(messagesModel)
                                .addOnCompleteListener(task1 -> {


                                    if (task1.isSuccessful()) {


                                        binding.editTextMessage
                                                .setText("");


                                    } else {


                                        Toast.makeText(
                                                this,
                                                task1.getException()
                                                        .getLocalizedMessage(),
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    }
                                });


                    } else {


                        Toast.makeText(
                                this,
                                task.getException()
                                        .getLocalizedMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }
    public void getMessagesFromDb() {

        messagesEventListener =
                databaseReference
                        .child(currUserId)
                        .child(targetUserId)
                        .addValueEventListener(
                                new ValueEventListener() {

                                    @Override
                                    public void onDataChange(
                                            @NonNull DataSnapshot snapshot
                                    ) {

                                        messagesList.clear();

                                        for (
                                                DataSnapshot eachMessage :
                                                snapshot.getChildren()
                                        ) {

                                            try {

                                                MessagesModel message =
                                                        eachMessage.getValue(
                                                                MessagesModel.class
                                                        );

                                                if (message != null) {

                                                    messagesList.add(message);
                                                }

                                            } catch (Exception e) {

                                                // Agar Firebase me koi invalid String
                                                // ya wrong data hai to app crash nahi karega

                                                e.printStackTrace();
                                            }
                                        }

                                        messagesAdapter.notifyDataSetChanged();

                                        if (!messagesList.isEmpty()) {

                                            binding.recyclerViewMessage
                                                    .scrollToPosition(
                                                            messagesList.size() - 1
                                                    );
                                        }
                                    }

                                    @Override
                                    public void onCancelled(
                                            @NonNull DatabaseError error
                                    ) {

                                        Toast.makeText(
                                                MessagingActivity.this,
                                                error.getMessage(),
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    }
                                }
                        );
    }


    @Override
    public void onMessageClicked(
            MessagesModel messagesModel
    ) {


        new AlertDialog.Builder(
                MessagingActivity.this
        )


                .setTitle("Chat App")


                .setMessage(
                        "Do You Want To Delete This Message?"
                )


                .setPositiveButton(
                        "Delete",
                        (dialog, which) -> {


                            deleteMessage(
                                    messagesModel
                            );


                            dialog.dismiss();
                        }
                )


                .setNegativeButton(
                        "Cancel",
                        (dialog, which) -> {


                            dialog.dismiss();
                        }
                )


                .show();
    }

    public void deleteMessage(
            MessagesModel message
    ) {


        databaseReference
                .child(currUserId)
                .child(targetUserId)
                .child(message.getMessageId())
                .removeValue()
                .addOnCompleteListener(task -> {


                    if (task.isSuccessful()) {


                        Toast.makeText(
                                this,
                                "Message Deleted",
                                Toast.LENGTH_SHORT
                        ).show();


                    } else {


                        Toast.makeText(
                                this,
                                task.getException()
                                        .getLocalizedMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }


    @Override
    protected void onDestroy() {


        super.onDestroy();


        if (
                databaseReference != null
                        &&
                        messagesEventListener != null
        ) {


            databaseReference
                    .child(currUserId)
                    .child(targetUserId)
                    .removeEventListener(
                            messagesEventListener
                    );
        }
    }
}