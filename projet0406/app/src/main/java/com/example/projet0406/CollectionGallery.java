package com.example.projet0406;

import android.app.AlertDialog;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;


public class CollectionGallery extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CollectionAdapter adapter;
    private List<Collection> collections;
    private Button addCollectionButton;

    private Button returnHomeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_collection_gallery);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        addCollectionButton = findViewById(R.id.add_collection_button);
        addCollectionButton.setOnClickListener(v -> showAddCollectionDialog());

        loadCollections();

        // bouton de retour a la page d'acceuil
        returnHomeButton = findViewById(R.id.return_to_home);
        returnHomeButton.setOnClickListener(v -> {
            Intent homeIntent = new Intent(CollectionGallery.this, PictureApplication.class);
            startActivity(homeIntent);
            finish();
        });

    }

    private void loadCollections() {
        new Thread(() -> {
            try {
                int userId = getSharedPreferences("APP_PREFS", MODE_PRIVATE).getInt("user_id", -1);
                Log.d("CollectionGallery", "User ID récupéré : " + userId);

                if (userId == -1) {
                    runOnUiThread(() -> Toast.makeText(CollectionGallery.this, "Erreur : ID utilisateur non trouvé", Toast.LENGTH_LONG).show());
                    return;
                }

                List<Collection> collectionsResult = ApiService.getUserCollections(userId);
                Log.d("CollectionGallery", "Nombre de collections reçues : " + (collectionsResult != null ? collectionsResult.size() : 0));

                runOnUiThread(() -> {
                    if (collectionsResult == null || collectionsResult.isEmpty()) {
                        Toast.makeText(CollectionGallery.this, "Aucune collection trouvée.", Toast.LENGTH_LONG).show();
                    } else {
                        collections = collectionsResult;
                        adapter = new CollectionAdapter(CollectionGallery.this, collections);
                        recyclerView.setAdapter(adapter);
                        Log.d("CollectionGallery", "RecyclerView mis à jour avec " + collections.size() + " collections.");
                    }
                });
            } catch (Exception e) {
                Log.e("CollectionGallery", "Erreur lors du chargement des collections : " + e.getMessage(), e);
                runOnUiThread(() -> Toast.makeText(CollectionGallery.this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void showAddCollectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_collection, null);
        builder.setView(dialogView);

        EditText editTextName = dialogView.findViewById(R.id.collection_name_input);
        Switch switchPrivate = dialogView.findViewById(R.id.private_switch);
        Button btnSave = dialogView.findViewById(R.id.btnSaveCollection);

        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.RED);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.GRAY);
        });
        btnSave.setOnClickListener(v -> {
            String collectionName = editTextName.getText().toString().trim();
            boolean isPrivate = switchPrivate.isChecked(); // true = 1 (privé), false = 0 (public)

            if (!collectionName.isEmpty()) {
                createCollection(collectionName, isPrivate ? 1 : 0);
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Veuillez entrer un nom de collection", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void createCollection(String name, int isPrivate) {
        new Thread(() -> {
            String responseMessage = "";

            try {
                // récup l'ID de l'utilisateur
                int userId = getSharedPreferences("APP_PREFS", MODE_PRIVATE).getInt("user_id", -1);
                if (userId == -1) {
                    runOnUiThread(() -> Toast.makeText(CollectionGallery.this, "Utilisateur non trouvé", Toast.LENGTH_SHORT).show());
                    return;
                }
                // construire l'URL de l'API
                String apiUrl = "http://10.11.25.161:80/api/create/collection/user/" + userId;
                URL url = new URL(apiUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");
                connection.setDoOutput(true);


                // créer le corps de la requête avec les données à envoyer
                JSONObject jsonBody = new JSONObject();
                jsonBody.put("nom", name);  // nom de la collection
                jsonBody.put("prive", isPrivate);  // visibilité (1 pour privé, 0 pour public)

                // convertir le corps de la requête en bytes
                byte[] outputInBytes = jsonBody.toString().getBytes("UTF-8");

                // envoyer les données dans le flux de sortie
                try (OutputStream os = connection.getOutputStream()) {
                    os.write(outputInBytes);
                }

                // obtenir la réponse du serveur
                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_CREATED) {
                    responseMessage = "Collection créée avec succès.";
                } else {
                    responseMessage = "Erreur lors de la création de la collection. Code : " + responseCode;
                }

            } catch (Exception e) {
                responseMessage = "Erreur réseau : " + e.getMessage();
                e.printStackTrace();
            }

            // afficher un toast sur le thread UI après l'exécution de la requête
            final String finalResponseMessage = responseMessage;
            runOnUiThread(() -> {
                Toast.makeText(CollectionGallery.this, finalResponseMessage, Toast.LENGTH_SHORT).show();
                loadCollections();

            });
        }).start(); // lancer le thread
    }
    public boolean onSupportNavigateUp() {
        finish(); // ferme l'activité et revient à la précédente
        return true;
    }
}
