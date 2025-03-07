package com.example.projet0406;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.net.Uri;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;


public class FormObject extends AppCompatActivity {
    private ImageView imageView;
    private EditText editTextName, editTextPrice, editTextDescription, editTextTags;
    private Button buttonSubmit;
    private Uri imageUri;
    private Switch switchPrivate;
    List<String> collectionNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_form_object);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getUserCollections();

        imageView = findViewById(R.id.imageView);
        editTextName = findViewById(R.id.editTextName);
        editTextDescription = findViewById(R.id.editTextDescription);
        switchPrivate = findViewById(R.id.switch1);
        editTextTags = findViewById(R.id.editTextTags);
        buttonSubmit = findViewById(R.id.buttonSubmit);

        imageUri = getIntent().getParcelableExtra("imageUri");
        if (imageUri != null) {
            imageView.setImageURI(imageUri);
        }

        // Bouton de validation
        buttonSubmit.setOnClickListener(v -> {
            SendObject();
        });
    }
    private void getUserCollections() {
        new Thread(() -> {
            try {
                // Récupérer le token d'authentification de l'utilisateur depuis les préférences partagées
                String token = getSharedPreferences("APP_PREFS", MODE_PRIVATE)
                        .getString("auth_token", null);

                if (token == null) {
                    runOnUiThread(() -> Toast.makeText(this, "Aucun token trouvé", Toast.LENGTH_SHORT).show());
                    return;
                }

                // URL de l'API qui retourne les collections de l'utilisateur
                URL url = new URL("http://10.11.25.161:8000/api/login/collections");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setRequestProperty("Accept", "application/json");

                // Obtenir le code de réponse de la requête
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

                // Traiter la réponse JSON
                JSONObject jsonResponse = new JSONObject(response.toString());
                if (jsonResponse.getString("status").equals("success")) {
                    JSONArray collections = jsonResponse.getJSONArray("collections");

                    // Récupérer les noms des collections
                    collectionNames = new ArrayList<>();
                    for (int i = 0; i < collections.length(); i++) {
                        JSONObject collection = collections.getJSONObject(i);
                        collectionNames.add(collection.getString("name"));
                    }
                    // Mettre à jour l'UI avec les noms des collections
                    runOnUiThread(() -> {
                        // Ici, tu peux remplir ton RecyclerView ou une autre vue avec collectionNames
                        // Exemple : afficher les noms dans une ListView
                        Toast.makeText(this, "Collections récupérées : " + collectionNames, Toast.LENGTH_SHORT).show();
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Erreur lors de la récupération des collections", Toast.LENGTH_SHORT).show());
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    public void SendObject(){
        
    }


}
