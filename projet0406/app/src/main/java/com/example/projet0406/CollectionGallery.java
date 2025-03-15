package com.example.projet0406;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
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
        Runtime runtime = Runtime.getRuntime();
        long usedMemInMB = (runtime.totalMemory() - runtime.freeMemory()) / 1048576L;
        long maxHeapSizeInMB = runtime.maxMemory() / 1048576L;
        Log.d("MEMORY", "Utilisation mémoire : " + usedMemInMB + "MB / " + maxHeapSizeInMB + "MB");

        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadCollections();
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d("CollectionGallery", "L'activité CollectionGallery est détruite !");
    }

}
