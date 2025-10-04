package com.example.a2022_271501.utils.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.a2022_271501.R;
import com.example.a2022_271501.utils.model.Oglas;
import com.squareup.picasso.Picasso;

import java.util.List;

public class OglasAdapter extends RecyclerView.Adapter<OglasAdapter.OglasHolder> {

    private Context context;
    private List<Oglas> oglasi;
    private ButtonClickedListener buttonClickedListener;

    public OglasAdapter(Context context, List<Oglas> oglasi, ButtonClickedListener buttonClickedListener) {
        this.context = context;
        this.oglasi = oglasi;
        this.buttonClickedListener = buttonClickedListener;
    }

    @NonNull
    @Override
    public OglasHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_oglas, parent, false);
        return new OglasHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OglasHolder holder, int position) {
        Oglas oglas = oglasi.get(position);

        holder.tvNaslov.setText(oglas.getNaslov());
        holder.tvOpis.setText(oglas.getOpis());
        holder.tvCena.setText(String.format("%.2f €", oglas.getCena()));
        holder.tvLokacija.setText(oglas.getLokacija());

        // Učitavanje slike preko Picasso
        if (oglas.getPutanjaSlike() != null && !oglas.getPutanjaSlike().isEmpty()) {
            Picasso.get()
                    .load(oglas.getPutanjaSlike())
                    .placeholder(R.drawable.car_placeholder) // slika dok se učitava
                    .error(R.drawable.car_placeholder) // slika ako ne može da se učita
                    .fit()
                    .centerCrop()
                    .into(holder.ivOglas);
        } else {
            holder.ivOglas.setImageResource(R.drawable.car_placeholder);
        }


        holder.btnIzmeni.setOnClickListener(v -> buttonClickedListener.onIzmeniClicked(oglas));
        holder.btnObrisi.setOnClickListener(v -> buttonClickedListener.onObrisiClicked(oglas));
    }

    @Override
    public int getItemCount() {
        return oglasi == null ? 0 : oglasi.size();
    }

    public class OglasHolder extends RecyclerView.ViewHolder {
        private TextView tvNaslov, tvOpis, tvCena, tvLokacija;
        private Button btnIzmeni, btnObrisi;
        private ImageView ivOglas;

        public OglasHolder(@NonNull View itemView) {
            super(itemView);
            tvNaslov = itemView.findViewById(R.id.tvNaslov);
            tvOpis = itemView.findViewById(R.id.tvOpis);
            tvCena = itemView.findViewById(R.id.tvCena);
            tvLokacija = itemView.findViewById(R.id.tvLokacija);
            btnIzmeni = itemView.findViewById(R.id.btnIzmeni);
            btnObrisi = itemView.findViewById(R.id.btnObrisi);
            ivOglas = itemView.findViewById(R.id.ivOglas);
        }
    }

    public interface ButtonClickedListener {
        void onIzmeniClicked(Oglas oglas);
        void onObrisiClicked(Oglas oglas);
    }
}
