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
    Button pictureBtn;
    Button collectionBtn;
    Button disconnectBtn;
    private Uri imageUri; // URI pour stocker l'image capturée (au lieu d'utiliser une bitmap qui diminue la qualité de la photo)
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;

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
                        Toast.makeText(this, "Image saved: ", Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(this, FormObject.class);
                        intent.putExtra("imageUri", imageUri);
                        startActivity(intent);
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
                            // Créer un nouveau fichier comme pour la caméra
                            File photoFile = createImageFile();
                            if (photoFile != null) {
                                // Copier l'image sélectionnée vers notre fichier
                                try (InputStream in = getContentResolver().openInputStream(selectedImageUri);
                                     OutputStream out = new FileOutputStream(photoFile)) {
                                    byte[] buffer = new byte[1024];
                                    int length;
                                    while ((length = in.read(buffer)) > 0) {
                                        out.write(buffer, 0, length);
                                    }
                                }
                                
                                // Créer un URI pour le nouveau fichier
                                imageUri = FileProvider.getUriForFile(
                                    this, "com.example.projet0406.provider", photoFile);
                                
                                Toast.makeText(this, "Image saved from gallery", Toast.LENGTH_LONG).show();
                                Intent intent = new Intent(this, FormObject.class);
                                intent.putExtra("imageUri", imageUri);
                                startActivity(intent);
                            }
                        } catch (IOException e) {
                            Log.e("ERROR", "Error saving gallery image: " + e.getMessage());
                            e.printStackTrace();
                            Toast.makeText(this, "Error saving image from gallery", Toast.LENGTH_LONG).show();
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
                openCamera();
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

    // Fonction pour ouvrir l'application de la caméra
    private void openCamera() {
        Log.d("DEBUG", "openCamera() function called");

        // creer le dossier de stockage s'il n'existe pas
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (!storageDir.exists()) {
            if (!storageDir.mkdirs()) {
                Log.e("ERROR", "Failed to create directory");
                return;
            }
        }

        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        try {
            File photoFile = createImageFile();
            if (photoFile != null) {
                imageUri = FileProvider.getUriForFile(
                        this, "com.example.projet0406.provider", photoFile);

                // vérifier s'il y a une activité de caméra pour gérer l'intent
                if (cameraIntent.resolveActivity(getPackageManager()) != null) {
                    cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
                    cameraLauncher.launch(cameraIntent);
                } else {
                    // si aucune application de caméra n'est disponible, ouvrir la galerie
                    Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    galleryLauncher.launch(galleryIntent);
                }
            }
        } catch (IOException e) {
            Log.e("ERROR", "IOException while creating file: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "Error creating image file", Toast.LENGTH_SHORT).show();
        }
    }


    // fonction pour créer un fichier image avec un nom unique
    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());// je génère un timestamp pour donner un nom automatique au fichier
        String imageFileName = "IMG_" + timeStamp + ".jpg";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES); // Répertoire de stockage de l'image
        return new File(storageDir, imageFileName);
    }

}