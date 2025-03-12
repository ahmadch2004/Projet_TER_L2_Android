package com.example.projet0406;


import android.os.Bundle;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;


import java.util.List;


public class CollectionGallery extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CollectionAdapter adapter;
    private List<Collection> collections;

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
        //Il faut qu'on sache comment on récupère les photos, en faisant une requête à une API
        // ou alors en récupérant les données de l'utilisateur, on récupère ça avec le login
        //Faut voir où sont stocké les photos dans la bdd

        //Sinon j'ai préparer pour acueillir les photos, on va pouvoir les afficher avec un recyclerView
        //et J'ai créer un fichier xml qui décris chaque image dans notre recycler view
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadCollections();
    }

    private void loadCollections() {
        new Thread(() -> {
            try {
                int userId = getSharedPreferences("APP_PREFS", MODE_PRIVATE).getInt("user_id", -1);
                // Appeler l'API pour récupérer les collections
                List<Collection> collectionsResult = ApiService.getUserCollections(userId);

                // Mettre à jour l'UI avec les collections récupérées
                runOnUiThread(() -> {
                    if (collectionsResult.isEmpty()) {
                        Toast.makeText(CollectionGallery.this, "Aucune collection trouvée.", Toast.LENGTH_LONG).show();
                    } else {
                        collections = collectionsResult;
                        // Initialiser l'adaptateur et associer le RecyclerView
                        adapter = new CollectionAdapter(CollectionGallery.this, collections);
                        recyclerView.setAdapter(adapter);
                    }
                });
            } catch (Exception e) {
                // Gérer les erreurs si la requête échoue
                runOnUiThread(() -> Toast.makeText(CollectionGallery.this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
