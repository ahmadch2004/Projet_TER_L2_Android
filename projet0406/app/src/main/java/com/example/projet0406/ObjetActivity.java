package com.example.projet0406;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class ObjetActivity extends AppCompatActivity {
    private TextView objetName;
    private ImageView objetImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_objet);

        objetName = findViewById(R.id.objet_name);
        objetImage = findViewById(R.id.objet_image);

        // Récupération des données passées via l'intent
        Intent intent = getIntent();
        if (intent != null) {
            String nom = intent.getStringExtra("nomObjet");
            String imageUrl = intent.getStringExtra("imageUrl");

            objetName.setText(nom);

            // Utilisation de Glide pour charger l'image
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_chat2)
                    .error(R.drawable.ic_chat2)
                    .into(objetImage);
        }
    }
}
