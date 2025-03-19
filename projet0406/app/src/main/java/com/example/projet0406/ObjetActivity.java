package com.example.projet0406;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class ObjetActivity extends AppCompatActivity {
    private TextView objetName;
    private TextView objetDescription;
    private ImageView objetImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_objet);

        objetName = findViewById(R.id.objet_name);
        objetDescription = findViewById(R.id.objet_description);
        objetImage = findViewById(R.id.objet_image);

        // Récupération des données passées via l'intent
        Intent intent = getIntent();
        if (intent != null) {
            String nom = intent.getStringExtra("nomObjet");
            String description = intent.getStringExtra("descriptionObjet");
            String imageBase64 = intent.getStringExtra("imageBase64");

            objetName.setText(nom);
            objetDescription.setText(description);

            if (imageBase64 != null && !imageBase64.isEmpty()) {
                // Vérifie si le Base64 commence par "data:image" et supprime cette partie
                if (imageBase64.startsWith("data:image")) {
                    imageBase64 = imageBase64.substring(imageBase64.indexOf(",") + 1);
                }
                // Convertir Base64 en Bitmap
                try {
                    byte[] decodedBytes = Base64.decode(imageBase64, Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                    if (bitmap != null) {
                        objetImage.setImageBitmap(bitmap);
                    } else {
                        objetImage.setImageResource(R.drawable.ic_chat2); // Image par défaut
                    }
                } catch (Exception e) {
                    objetImage.setImageResource(R.drawable.ic_chat2); // Image par défaut en cas d'erreur
                }
            } else {
                objetImage.setImageResource(R.drawable.ic_chat2); // Image par défaut si base64 est vide
            }
        }
    }
    public boolean onSupportNavigateUp() {
        finish(); // Ferme l'activité et revient à la précédente
        return true;
    }
}
