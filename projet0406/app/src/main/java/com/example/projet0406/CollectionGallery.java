package com.example.projet0406;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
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
        //Il faut qu'on sache comment on récupère les photos, en faisant une requête à une API
        // ou alors en récupérant les données de l'utilisateur, on récupère ça avec le login
        //Faut voir où sont stocké les photos dans la bdd

        //Sinon j'ai préparer pour acueillir les photos, on va pouvoir les afficher avec un recyclerView
        //et J'ai créer un fichier xml qui décris chaque image dans notre recycler view

    }
    private class GetCollectionsTask extends AsyncTask<Integer, Void, List<Collection>> {
        @Override
        protected List<Collection> doInBackground(Integer... params) {
            return ApiService.getUserCollections(params[0]);
        }

        @Override
        protected void onPostExecute(List<Collection> result) {
            if (result.isEmpty()) {
                Toast.makeText(CollectionGallery.this, "Aucune collection trouvée.", Toast.LENGTH_LONG).show();
            } else {
                collections = result;
                adapter = new CollectionAdapter(CollectionGallery.this, collections);
                recyclerView.setAdapter(adapter);
            }
        }
    }
}
