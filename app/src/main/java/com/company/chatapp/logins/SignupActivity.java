package com.company.chatapp.logins;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.company.chatapp.R;
import com.company.chatapp.databinding.ActivitySignupBinding;
import com.company.chatapp.models.User;
import com.company.chatapp.views.MainActivity;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.ArrayList;

public class SignupActivity extends AppCompatActivity {
    ImageView back,pfp;
    ActivitySignupBinding binding;
    ActivityResultLauncher<String[]> permissionResultLauncher;
    int deniedPermissionCount=0;
    ArrayList<String> permissionsList=new ArrayList<>();
    ActivityResultLauncher<Intent> photoPickerResultLauncher;
    ActivityResultLauncher<Intent> cropPhotoResultLauncher;
    Uri croppedImageUri;
    String userName,userEmail,userPassword;
    FirebaseAuth auth=FirebaseAuth.getInstance();
    boolean imageControl=false;

    FirebaseStorage storage=FirebaseStorage.getInstance();
    StorageReference storageRef=storage.getReference();
    FirebaseDatabase database= FirebaseDatabase.getInstance();
    DatabaseReference databaseRef=database.getReference().child("Users");
    String userUniqueId;
    String profileImageUrl;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        back = findViewById(R.id.backBtn);
        pfp = findViewById(R.id.pfpBtn);
        back.setOnClickListener(v -> {
            Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
        binding.signupBtn.setOnClickListener(v -> {
            createUser();
        });

        if (Build.VERSION.SDK_INT > 33){
            permissionsList.add(Manifest.permission.READ_MEDIA_IMAGES);
            permissionsList.add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED);
        }else if(Build.VERSION.SDK_INT > 32) {
            permissionsList.add(Manifest.permission.READ_MEDIA_IMAGES);
        }else{
            permissionsList.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        multiplePermissions();
        registerActivityForPhotoPicker();
        registerActivityForPhotoCrop();

        pfp.setOnClickListener(v -> {
            if(hasPermission()){
                openPhotoPicker();
            }else{
                shouldShowPermissionRationalIfNeeded();
            }
        });

    }

    public  void createUser() {
        userName = binding.userName.getText().toString().trim();
        userEmail = binding.emailEdt.getText().toString().trim();
        userPassword = binding.passwordEdt.getText().toString().trim();

        if (userName.isEmpty() || userEmail.isEmpty() || userPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
        } else {
            binding.progressBarSignup.setVisibility(View.VISIBLE);
            binding.signupBtn.setEnabled(false);

            auth.createUserWithEmailAndPassword(userEmail,userPassword).addOnCompleteListener(task->{

                if(task.isSuccessful()) {
                  uploadPhoto();
                }else{
                    binding.progressBarSignup.setVisibility(View.INVISIBLE);
                    binding.signupBtn.setEnabled(true);
                    Toast.makeText(this, task.getException().getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
    public void uploadPhoto() {

        if (auth.getCurrentUser() != null) {
            userUniqueId = auth.getCurrentUser().getUid();
            StorageReference imageRef = storageRef.child("image").child(userUniqueId);
            if (imageControl) {
                imageRef.putFile(croppedImageUri).addOnSuccessListener(taskSnapshot -> {
                    StorageReference uploadImageRef = storageRef.child("image").child(userUniqueId);
                    uploadImageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        profileImageUrl = uri.toString();
                        Toast.makeText(this, "Image uploaded successfully", Toast.LENGTH_SHORT).show();
                        profileImageUrl=uri.toString();
                        Log.d("ImageUrl",profileImageUrl);
                        saveUserInfoToDatabase();
                });
            }).addOnFailureListener(e -> {
                Toast.makeText(this,e.getLocalizedMessage(),Toast.LENGTH_SHORT).show();
            });
            } else {
                profileImageUrl="null";
                saveUserInfoToDatabase();
        }
      }
    }
    public  void saveUserInfoToDatabase(){

        User user= new User(userUniqueId,userName,userEmail,profileImageUrl);
        databaseRef.child(userUniqueId).setValue(user).addOnCompleteListener(task->{
            if(task.isSuccessful()) {
                Toast.makeText(this,"your account has been created",Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
                binding.progressBarSignup.setVisibility(View.INVISIBLE);
                binding.signupBtn.setEnabled(true);
                finish();
            }
            else{
                Toast.makeText(getApplicationContext(),task.getException().getLocalizedMessage(),Toast.LENGTH_LONG).show();
            }
        });

    }
    public void multiplePermissions(){
        permissionResultLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
            boolean allGranted = true;
            for(Boolean isAllowed : result.values()){
                if(!isAllowed){
                    allGranted = false;
                    break;
                }
            }
            if(allGranted){
                openPhotoPicker();
            }else {
                deniedPermissionCount++;
                if (deniedPermissionCount < 2) {
                    shouldShowPermissionRationalIfNeeded();
                }else{
                    AlertDialog.Builder builder=new AlertDialog.Builder(SignupActivity.this);
                    builder.setTitle("Chat App");
                    builder.setMessage("Please grant all permissions to continue");
                    builder.setPositiveButton("OK", (dialog, which) -> {
                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        Uri uri = Uri.fromParts("package", getPackageName(), null);
                        intent.setData(uri);
                        startActivity(intent);
                        dialog.dismiss();
                    });
                    builder.setNegativeButton("Cancel", (dialog, which) -> {
                        dialog.dismiss();
                    });
                    builder.create().show();
                }
            }
        });
    }
    public void openPhotoPicker() {
        Intent intent = new Intent(
                MediaStore.ACTION_PICK_IMAGES
        );

        photoPickerResultLauncher.launch(intent);
    }
    public void registerActivityForPhotoPicker() {
        photoPickerResultLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.StartActivityForResult(),
                        result -> {

                            if (result.getResultCode() == RESULT_OK
                                    && result.getData() != null) {

                                Uri uncroppedImageUri =
                                        result.getData().getData();

                                if (uncroppedImageUri != null) {
                                    cropSelectedImage(uncroppedImageUri);
                                }
                            }
                        }
                );
    }
    public void registerActivityForPhotoCrop(){
        cropPhotoResultLauncher=registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), cropResult -> {
            int resultCode = cropResult.getResultCode();
            Intent data = cropResult.getData();

            if(resultCode == RESULT_OK && data!=null) {
               croppedImageUri= UCrop.getOutput(data);
               if(croppedImageUri!=null){
                   Picasso.get().load(croppedImageUri)
                           .into(binding.pfpBtn);
                   imageControl=true;
               }
            }else if(resultCode == UCrop.RESULT_ERROR && data!=null){
                Toast.makeText(this,UCrop.getError(data).getLocalizedMessage(),Toast.LENGTH_SHORT).show();
            }
        });
    }
    public  void cropSelectedImage(Uri sourceUri) {
        Uri destinationUri = Uri.fromFile(new File(getCacheDir(), "cropped" + System.currentTimeMillis()));
        Intent croppedIntent = UCrop.of(sourceUri,destinationUri)
                .withAspectRatio(1,1)
                .getIntent(SignupActivity.this);
        cropPhotoResultLauncher.launch(croppedIntent);
    }
    public void shouldShowPermissionRationalIfNeeded(){

        ArrayList<String> deniedPermissions = new ArrayList<>();

        for(String permission : permissionsList){
            if(ActivityCompat.shouldShowRequestPermissionRationale(this,permission)){
                deniedPermissions.add(permission);
            }
        }

        if(!deniedPermissions.isEmpty()) {
            Snackbar.make(binding.main, "Please grant all permissions to continue", Snackbar.LENGTH_INDEFINITE)
                    .setAction("OK", v -> {
                        permissionResultLauncher.launch(deniedPermissions.toArray(new String[0]));
                    }).show();
        } else {
            permissionResultLauncher.launch(permissionsList.toArray(new String[0]));
        }
    }

    public boolean hasPermission(){
        for(String permission : permissionsList){
            if(ContextCompat.checkSelfPermission(this,permission)!= PackageManager.PERMISSION_GRANTED){
                return false;
            }
        }
        return true;
    }
}