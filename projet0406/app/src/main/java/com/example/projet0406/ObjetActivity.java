package com.example.projet0406;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.net.HttpURLConnection;
import java.net.URL;

public class ObjetActivity extends AppCompatActivity {
    private TextView objetName;
    private TextView objetDescription;
    private ImageView objetImage;
    private Button btnDelete;

    private int objetId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_objet);

        objetName = findViewById(R.id.objet_name);
        objetDescription = findViewById(R.id.objet_description);
        objetImage = findViewById(R.id.objet_image);
        btnDelete = findViewById(R.id.btnDeleteObject);

        // Récupération des données passées via l'intent
        Intent intent = getIntent();
        if (intent != null) {
            objetId = intent.getIntExtra("idObjet", -1);
            String nom = intent.getStringExtra("nomObjet");
            String description = intent.getStringExtra("descriptionObjet");
            String imageBase64 = intent.getStringExtra("imageBase64");

            objetName.setText(nom);
            objetDescription.setText(description);

            // Gestion de l'image Base64
            if (imageBase64 != null && !imageBase64.isEmpty()) {
                if (imageBase64.startsWith("data:image")) {
                    imageBase64 = imageBase64.substring(imageBase64.indexOf(",") + 1);
                }
                try {
                    byte[] decodedBytes = Base64.decode(imageBase64, Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                    objetImage.setImageBitmap(bitmap);
                } catch (Exception e) {
                    objetImage.setImageResource(R.drawable.ic_chat2);
                }
            } else {
                objetImage.setImageResource(R.drawable.ic_chat2);
            }
        }

        // Ajouter un listener sur le bouton pour supprimer l'objet
        btnDelete.setOnClickListener(v -> confirmerSuppression());
    }

    // Confirmation avant suppression
    private void confirmerSuppression() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmation");
        builder.setMessage("Voulez-vous vraiment supprimer cet objet ?");
        builder.setPositiveButton("Oui", (dialog, which) -> supprimerObjet(objetId));
        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss());
        
        AlertDialog dialog = builder.create();
        dialog.show();
        
        // Styliser les boutons du dialogue
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.RED);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.GRAY);
    }

    // Fonction pour supprimer un objet via HTTP DELETE
    private void supprimerObjet(int id) {
        if (id == -1) {
            Toast.makeText(this, "ID invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                String urlString = "http://10.11.25.161/api/objets/" + id; // Remplace par ton URL d'API
                Log.d("DELETE_REQUEST", "URL: " + urlString);

                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("DELETE");
                conn.setRequestProperty("Content-Type", "application/json");

                // Récupérer le token d'authentification
                SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
                String token = prefs.getString("auth_token", "");
                Log.d("DELETE_REQUEST", "Token : " + token);

                conn.setRequestProperty("Authorization", "Bearer " + token);
                conn.setDoInput(true);

                // Vérifier la réponse
                int responseCode = conn.getResponseCode();
                Log.d("DELETE_REQUEST", "Response Code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_NO_CONTENT) {
                    Log.d("DELETE_REQUEST", "Suppression réussie !");
                    runOnUiThread(() -> {
                        Toast.makeText(ObjetActivity.this, "Objet supprimé avec succès", Toast.LENGTH_SHORT).show();
                        // Create intent to refresh CollectionGallery
                        Intent refreshIntent = new Intent(ObjetActivity.this, CollectionGallery.class);
                        refreshIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(refreshIntent);
                    });
                } else {
                    Log.e("DELETE_REQUEST", "Erreur de suppression: " + responseCode);
                    runOnUiThread(() ->
                            Toast.makeText(ObjetActivity.this, "Erreur de suppression : " + responseCode, Toast.LENGTH_SHORT).show()
                    );
                }

                conn.disconnect();
            } catch (Exception e) {
                Log.e("DELETE_REQUEST", "Exception: " + e.getMessage(), e);
                runOnUiThread(() ->
                        Toast.makeText(ObjetActivity.this, "Erreur de connexion", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
