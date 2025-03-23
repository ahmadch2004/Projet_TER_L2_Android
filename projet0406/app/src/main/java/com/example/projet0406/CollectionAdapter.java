package com.example.projet0406;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.ArrayList;

public class CollectionAdapter extends RecyclerView.Adapter<CollectionAdapter.CollectionViewHolder> {
    private Context context;
    private List<Collection> collections;

    public CollectionAdapter(Context context, List<Collection> collections) {
        this.context = context;
        this.collections = collections != null ? collections : new ArrayList<>();
    }

    @NonNull
    @Override
    public CollectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_collection, parent, false);
        return new CollectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CollectionViewHolder holder, int position) {
        if (collections == null || position >= collections.size()) {
            return;
        }

        Collection collection = collections.get(position);
        if (collection == null) {
            return;
        }

        // affichage du nom de la collection
        holder.collectionName.setText(collection.getNomCollection());

        // configuration du RecyclerView des objets
        List<Objet> objets = collection.getObjets();
        if (objets != null) {
            ObjetAdapter objetAdapter = new ObjetAdapter(context, objets);
            holder.recyclerViewObjets.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false));
            holder.recyclerViewObjets.setAdapter(objetAdapter);
        }

        // ajout du clic sur l'element de la collection
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, FormObject.class);
            intent.putExtra("collection_id", collection.getId());
            intent.putExtra("collection_name", collection.getNomCollection());
            intent.putExtra("open_camera", true);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return collections != null ? collections.size() : 0;
    }

    public static class CollectionViewHolder extends RecyclerView.ViewHolder {
        TextView collectionName;
        RecyclerView recyclerViewObjets;

        public CollectionViewHolder(@NonNull View itemView) {
            super(itemView);
            collectionName = itemView.findViewById(R.id.collection_name);
            recyclerViewObjets = itemView.findViewById(R.id.objets_recycler_view);
        }
    }
}

