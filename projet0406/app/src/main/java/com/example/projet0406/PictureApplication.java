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

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PictureApplication extends AppCompatActivity {
    private static final int rqCode = 22;// Code de requête pour la capture d'image
    Button pictureBtn;
    Button collectionBtn;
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
        getUserData();
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        List<ResolveInfo> resolveInfos = getPackageManager().queryIntentActivities(cameraIntent, 0);

        pictureBtn = findViewById(R.id.button_camera);
        collectionBtn = findViewById(R.id.button_collections);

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
    }


    // Handle Permission Result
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

        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            try {
                File photoFile = createImageFile();
                if (photoFile != null) {
                    imageUri = FileProvider.getUriForFile(
                            this, "com.example.projet0406.provider", photoFile);

                    cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
                    startActivityForResult(cameraIntent, rqCode);
                }
            } catch (IOException e) {
                Log.e("ERROR", "IOException while creating file: " + e.getMessage());
                e.printStackTrace();
            }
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
                Toast.makeText(this, "Image sauvegardée: ", Toast.LENGTH_LONG).show();

                // Lancer l'activité FormActivity avec l'image URI
                Intent intent = new Intent(this, FormObject.class);
                intent.putExtra("imageUri", imageUri);
                startActivity(intent);
            }
        }
    }
    //On veux pouvoir reprendre les données de l'utilisateur pour pouvoir affiché ces objets de collections enregistré
    public void getUserData() {
        new Thread(() -> {
            try {
                String token = getSharedPreferences("APP_PREFS", MODE_PRIVATE)
                        .getString("auth_token", null);

                if (token == null) {
                    runOnUiThread(() -> Toast.makeText(this, "Aucun token trouvé", Toast.LENGTH_SHORT).show());
                    return;
                }

                URL url = new URL("http://127.0.0.1:8000/api/user");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setRequestProperty("Accept", "application/json");

                int responseCode = conn.getResponseCode();
                InputStreamReader streamReader;

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    streamReader = new InputStreamReader(conn.getInputStream());
                } else {
                    streamReader = new InputStreamReader(conn.getErrorStream());
                }

                BufferedReader in = new BufferedReader(streamReader);
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                JSONObject jsonResponse = new JSONObject(response.toString());

                if (jsonResponse.getString("status").equals("success")) {
                    JSONObject user = jsonResponse.getJSONObject("user");
                    String userName = user.getString("name");

                    runOnUiThread(() -> Toast.makeText(this, "Bienvenue " + userName, Toast.LENGTH_SHORT).show());
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Erreur lors de la récupération des données", Toast.LENGTH_SHORT).show());
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

}