package com.example.projet0406;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.net.Uri;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;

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
    private Spinner spinner;
    String selectedCollection;
    List<String> collectionNames;
    private ArrayAdapter<String> adapter;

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
        collectionNames = new ArrayList<>();
        getUserCollections();
        spinner = findViewById(R.id.spinner_collection);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, collectionNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        // Associer l'adaptateur au Spinner
        spinner.setAdapter(adapter);

        // Gérer la sélection d'un élément
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCollection = collectionNames.get(position);
                Toast.makeText(FormObject.this, "Sélection : " + selectedCollection, Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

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

                // Création de l'URL pour contacter l'API qui retourne les collections de l'utilisateur
                int userId = getSharedPreferences("APP_PREFS", MODE_PRIVATE).getInt("user_id", -1);
//              Vérifier que l'ID est valide avant d'envoyer la requête
                String url_txt ="0";
                if (userId != -1) {
                    url_txt = "http://10.11.25.161:8000/api/user/" + userId + "/collections";
                    Log.d("Collection_name", "URL utilisée : " + url_txt);
                }else{
                    Log.d("Collection_name", "URL non construite, userID = -1");
                }
                URL url = new URL(url_txt);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setRequestProperty("Accept", "application/json");

                // Obtenir le code de réponse de la requête
                int responseCode = conn.getResponseCode();
                InputStreamReader streamReader;

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    streamReader = new InputStreamReader(conn.getInputStream());
                    Log.d("Collection_name", "reponse success ");
                } else {
                    streamReader = new InputStreamReader(conn.getErrorStream());
                    Log.d("Collection_name", "reponse fail ");

                }

                BufferedReader in = new BufferedReader(streamReader);
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                conn.disconnect();

                //solution provisoir, la réponse renvoi du json mais il manque la dernière } fermante.
                response.append("}");
                
                Log.d("Collection_name", "Réponse brute : " + response.toString());

                // Traiter la réponse JSON
                JSONObject jsonResponse = new JSONObject(response.toString());
                if (jsonResponse.getString("status").equals("success")) {
                    JSONArray collections = jsonResponse.getJSONArray("data");
                    collectionNames.clear();
                    for (int i = 0; i < collections.length(); i++) {
                        JSONObject collection = collections.getJSONObject(i);
                        String collectionName = collection.getString("nom_collection");
                        collectionNames.add(collectionName);
                        Log.d("Collection_name", "Collection : " + collectionName);
                    }
                    runOnUiThread(() -> {
                        updateSpinner(); // Mets à jour le spinner
                        Log.d("Collection_name", " Spinner mis à jour");
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Erreur lors de la récupération des collections", Toast.LENGTH_SHORT).show());
                    Log.d("Collection_name", " erreur lors de la recup des collections");
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show());
                Log.d("Collection_name", " erreur " + e.getMessage());
            }
        }).start();
    }
    private void updateSpinner() {
        adapter.notifyDataSetChanged();
    }

    public void SendObject(){
    }


}
