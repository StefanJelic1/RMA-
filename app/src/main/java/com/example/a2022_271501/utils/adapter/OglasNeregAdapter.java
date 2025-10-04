package com.example.a2022_271501.utils.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a2022_271501.R;
import com.example.a2022_271501.utils.model.Oglas;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class OglasNeregAdapter extends RecyclerView.Adapter<OglasNeregAdapter.OglasHolder> implements Filterable {

    private Context context;
    private List<Oglas> oglasi;
    private List<Oglas> oglasiFull;

    public OglasNeregAdapter(Context context, List<Oglas> oglasi) {
        this.context = context;
        this.oglasi = oglasi;
        this.oglasiFull = new ArrayList<>(oglasi);
    }

    @NonNull
    @Override
    public OglasHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_oglas_nereg, parent, false);
        return new OglasHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OglasHolder holder, int position) {
        Oglas oglas = oglasi.get(position);

        holder.tvNaslov.setText(oglas.getNaslov());
        holder.tvOpis.setText(oglas.getOpis());
        holder.tvCena.setText(String.format("%.2f €", oglas.getCena()));
        holder.tvLokacija.setText(oglas.getLokacija());

        if (oglas.getPutanjaSlike() != null && !oglas.getPutanjaSlike().isEmpty()) {
            Picasso.get()
                    .load(oglas.getPutanjaSlike())
                    .placeholder(R.drawable.car_placeholder)
                    .error(R.drawable.car_placeholder)
                    .into(holder.ivOglas);
        } else {
            holder.ivOglas.setImageResource(R.drawable.car_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return oglasi != null ? oglasi.size() : 0;
    }


    @Override
    public Filter getFilter() {
        return oglasiFilter;
    }

    private final Filter oglasiFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Oglas> filtrirani = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filtrirani.addAll(oglasiFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (Oglas o : oglasiFull) {
                    if (o.getNaslov().toLowerCase().contains(filterPattern) ||
                            o.getOpis().toLowerCase().contains(filterPattern) ||
                            o.getLokacija().toLowerCase().contains(filterPattern)) {
                        filtrirani.add(o);
                    }
                }
            }

            FilterResults results = new FilterResults();
            results.values = filtrirani;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            oglasi.clear();
            oglasi.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };


    public void updateFullList(List<Oglas> novaLista) {
        oglasiFull.clear();
        oglasiFull.addAll(novaLista);
    }

    static class OglasHolder extends RecyclerView.ViewHolder {
        TextView tvNaslov, tvOpis, tvCena, tvLokacija;
        ImageView ivOglas;

        public OglasHolder(@NonNull View itemView) {
            super(itemView);
            tvNaslov = itemView.findViewById(R.id.tvNaslov);
            tvOpis = itemView.findViewById(R.id.tvOpis);
            tvCena = itemView.findViewById(R.id.tvCena);
            tvLokacija = itemView.findViewById(R.id.tvLokacija);
            ivOglas = itemView.findViewById(R.id.ivOglas);
        }
    }
}
