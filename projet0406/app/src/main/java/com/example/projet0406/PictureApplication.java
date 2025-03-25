package com.example.projet0406;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import android.Manifest;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.net.Uri;
import android.os.Environment;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PictureApplication extends AppCompatActivity {
    private static final int rqCode = 22;// Code de requête pour la capture d'image
    private static final int rqCodeGallery = 23; // Code de requête pour sélectionner une image depuis la galerie
    private static final int MAX_IMAGE_DIMENSION = 1024;
    private static final int COMPRESSION_QUALITY = 70;
    Button pictureBtn;
    Button collectionBtn;
    Button disconnectBtn;
    private Uri imageUri; // URI pour stocker l'image capturée (au lieu d'utiliser une bitmap qui diminue la qualité de la photo)
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;

    private Uri compressImage(Uri sourceUri) {
        try {
            // Create a new file for the compressed image
            File compressedFile = CameraUtils.createImageFile(this);
            if (compressedFile == null) return null;

            // Read the original image
            Bitmap originalBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), sourceUri);
            if (originalBitmap == null) return null;

            // Check if the image is from camera (by checking if the URI starts with "content://com.android.providers.media.documents")
            boolean isFromCamera = sourceUri.toString().startsWith("content://com.android.providers.media.documents");
            
            // Rotate the image if it's from camera
            if (isFromCamera) {
                Matrix matrix = new Matrix();
                matrix.postRotate(90);
                originalBitmap = Bitmap.createBitmap(originalBitmap, 0, 0, 
                    originalBitmap.getWidth(), originalBitmap.getHeight(), matrix, true);
            }

            // Calculate new dimensions if needed
            int width = originalBitmap.getWidth();
            int height = originalBitmap.getHeight();
            if (width > MAX_IMAGE_DIMENSION || height > MAX_IMAGE_DIMENSION) {
                float ratio = Math.min(
                    (float) MAX_IMAGE_DIMENSION / width,
                    (float) MAX_IMAGE_DIMENSION / height
                );
                width = Math.round(width * ratio);
                height = Math.round(height * ratio);
            }

            // Create a new bitmap with the calculated dimensions
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, width, height, true);

            // Save the compressed image
            try (FileOutputStream out = new FileOutputStream(compressedFile)) {
                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESSION_QUALITY, out);
            }

            // Clean up
            originalBitmap.recycle();
            resizedBitmap.recycle();

            // Return URI for the compressed file
            return FileProvider.getUriForFile(this, "com.example.projet0406.provider", compressedFile);
        } catch (IOException e) {
            Log.e("ERROR", "Error compressing image: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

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
        // Initialiser le launcher pour la caméra
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    if (imageUri != null) {
                        try {
                            // Read the original image
                            Bitmap originalBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                            if (originalBitmap != null) {
                                // Rotate the image 90 degrees clockwise
                                Matrix matrix = new Matrix();
                                matrix.postRotate(90);
                                Bitmap rotatedBitmap = Bitmap.createBitmap(originalBitmap, 0, 0, 
                                    originalBitmap.getWidth(), originalBitmap.getHeight(), matrix, true);
                                originalBitmap.recycle();

                                // Save the rotated image to a new file
                                File rotatedFile = CameraUtils.createImageFile(this);
                                if (rotatedFile != null) {
                                    try (FileOutputStream out = new FileOutputStream(rotatedFile)) {
                                        rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                                    }
                                    rotatedBitmap.recycle();

                                    // Update imageUri to point to the rotated file
                                    imageUri = FileProvider.getUriForFile(this, "com.example.projet0406.provider", rotatedFile);
                                }
                            }

                            // Compress the rotated image
                            Uri compressedUri = compressImage(imageUri);
                            if (compressedUri != null) {
                                imageUri = compressedUri;
                                Toast.makeText(this, "Image saved", Toast.LENGTH_LONG).show();
                                Intent intent = new Intent(this, FormObject.class);
                                intent.putExtra("imageUri", imageUri);
                                intent.putExtra("open_camera", false);
                                startActivity(intent);
                            } else {
                                Toast.makeText(this, "Error compressing image", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Log.e("ERROR", "Error processing camera image: " + e.getMessage());
                            e.printStackTrace();
                            Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
        );
        // Initialiser le launcher pour la galerie
        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        try {
                            // Compress the selected image
                            Uri compressedUri = compressImage(selectedImageUri);
                            if (compressedUri != null) {
                                imageUri = compressedUri;
                                Toast.makeText(this, "Image saved from gallery", Toast.LENGTH_LONG).show();
                                Intent intent = new Intent(this, FormObject.class);
                                intent.putExtra("imageUri", imageUri);
                                startActivity(intent);
                            } else {
                                Toast.makeText(this, "Error compressing image", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Log.e("ERROR", "Error processing gallery image: " + e.getMessage());
                            e.printStackTrace();
                            Toast.makeText(this, "Error processing image from gallery", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
        );

        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        List<ResolveInfo> resolveInfos = getPackageManager().queryIntentActivities(cameraIntent, 0);

        pictureBtn = findViewById(R.id.button_camera);
        collectionBtn = findViewById(R.id.button_collections);
        disconnectBtn = findViewById(R.id.button_disconnect);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 100);
        }

        // Fonction pour ouvrir l'application de la caméra
        pictureBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    // Create a new file to store the image
                    File photoFile = CameraUtils.createImageFile(PictureApplication.this);
                    if (photoFile != null) {
                        // Create URI for the file
                        imageUri = FileProvider.getUriForFile(
                            PictureApplication.this, "com.example.projet0406.provider", photoFile);
                        // Open camera with the URI
                        CameraUtils.openCamera(PictureApplication.this, cameraLauncher, galleryLauncher, imageUri);
                    }
                } catch (IOException e) {
                    Log.e("ERROR", "Error creating image file: " + e.getMessage());
                    e.printStackTrace();
                    Toast.makeText(PictureApplication.this, "Error creating image file", Toast.LENGTH_SHORT).show();
                }
            }
        });

        collectionBtn.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                Intent Collection_intent = new Intent(PictureApplication.this, CollectionGallery.class);
                startActivity(Collection_intent);
            }
        });

        // gestion du bouton de déconnexion
        disconnectBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // effacer les données de l'utilisateur des SharedPreferences
                getSharedPreferences("APP_PREFS", MODE_PRIVATE)
                    .edit()
                    .remove("auth_token")
                    .remove("user_id")
                    .apply();

                // rediriger vers la page de connexion
                Intent loginIntent = new Intent(PictureApplication.this, Login.class);
                loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(loginIntent);
                finish();
            }
        });
    }


    // Gérer le résultat de la permission
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            }
        }
    }
}