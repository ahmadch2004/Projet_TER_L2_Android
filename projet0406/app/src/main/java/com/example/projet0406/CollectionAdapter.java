package com.example.projet0406;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class CollectionAdapter extends RecyclerView.Adapter<CollectionAdapter.CollectionViewHolder> {
    private Context context;
    private List<Collection> collections;

    public CollectionAdapter(Context context, List<Collection> collections) {
        this.context = context;
        this.collections = collections;
    }

    @NonNull
    @Override
    public CollectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_collection, parent, false);
        return new CollectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CollectionViewHolder holder, int position) {
        Collection collection = collections.get(position);
        holder.collectionName.setText(collection.getNomCollection());

        // Afficher le premier objet de la collection comme image principale
        if (!collection.getObjets().isEmpty()) {
            Objet firstObjet = collection.getObjets().get(0);
            holder.objetName.setText(firstObjet.getNomObjet());
            Glide.with(context)
                    .load(firstObjet.getImageUrl())
                    .into(holder.objetImage);
        }
    }

    @Override
    public int getItemCount() {
        return collections.size();
    }

    public static class CollectionViewHolder extends RecyclerView.ViewHolder {
        TextView collectionName, objetName;
        ImageView objetImage;

        public CollectionViewHolder(@NonNull View itemView) {
            super(itemView);
            collectionName = itemView.findViewById(R.id.collection_name);
            objetName = itemView.findViewById(R.id.objet_name);
            objetImage = itemView.findViewById(R.id.objet_image);
        }
    }
}
