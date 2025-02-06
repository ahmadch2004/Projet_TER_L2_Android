package com.example.projet0406;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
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

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PictureApplication extends AppCompatActivity {
    private static final int rqCode = 22;// Code de requête pour la capture d'image
    Button pictureBtn;
    ImageView img;
    private Uri imageUri; // URI pour stocker l'image capturée (au lieu d'utiliser une bitmap qui diminue la qualité de la photo)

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

        //debug
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        List<ResolveInfo> resolveInfos = getPackageManager().queryIntentActivities(cameraIntent, 0);
        Log.d("DEBUGN", "Number of camera-handling apps: " + resolveInfos.size());

        for (ResolveInfo info : resolveInfos) {
            Log.d("DEBUGN", "Camera handler: " + info.activityInfo.packageName);
        }
        //end of debug

        pictureBtn = findViewById(R.id.button_camera);
        img = findViewById(R.id.imageView_picutre);

        // 🔴 Request Camera Permission at Runtime
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 100);
        } else {
            Log.d("DEBUG", "Camera permission already granted!");
        }


        // Fonction pour ouvrir l'application de la caméra
        pictureBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCamera();
            }
        });
    }

    // Handle Permission Result
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Camera permission granted!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Camera permission denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Fonction pour ouvrir l'application de la caméra
    private void openCamera() {
        Log.d("DEBUG", "openCamera() function called");

        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            Log.d("DEBUG", "Camera app detected, proceeding...");

            try {
                File photoFile = createImageFile();
                Log.d("DEBUG", "Photo file created: " + (photoFile != null ? photoFile.getAbsolutePath() : "NULL"));

                if (photoFile != null) {
                    imageUri = FileProvider.getUriForFile(
                            this, "com.example.projet0406.provider", photoFile);
                    Log.d("DEBUG", "Generated image URI: " + imageUri.toString());

                    cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
                    startActivityForResult(cameraIntent, rqCode);
                    Log.d("DEBUG", "Camera intent started successfully!");
                } else {
                    Log.e("ERROR", "Photo file is null!");
                    Toast.makeText(this, "Error: Photo file is null!", Toast.LENGTH_SHORT).show();
                }
            } catch (IOException e) {
                Log.e("ERROR", "IOException while creating file: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            Log.e("ERROR", "No Camera App Found!");
            Toast.makeText(this, "No Camera App Found!", Toast.LENGTH_SHORT).show();
        }
    }


    // Fonction pour créer un fichier image avec un nom unique
    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());// je génère un timestamp pour donner un nom automatique au fichier
        String imageFileName = "IMG_" + timeStamp + ".jpg";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES); // Répertoire de stockage de l'image
        return new File(storageDir, imageFileName);
    }

    // Gérer le résultat de la capture d'image
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == rqCode && resultCode == RESULT_OK) {
            if (imageUri != null) {
                Toast.makeText(this, "Image sauvegardée: " + imageUri.getPath(), Toast.LENGTH_LONG).show();

                // Lancer l'activité FormActivity avec l'image URI
                Intent intent = new Intent(this, FormObject.class);
                intent.putExtra("imageUri", imageUri);
                startActivity(intent);
            } else {
                Log.e("ERROR", "Image URI is null!");
                Toast.makeText(this, "Error: Image URI is null!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}