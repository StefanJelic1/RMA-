package com.example.a2022_271501.utils.model;

import java.io.Serializable;

public class Oglas implements Serializable {
    private int id;
    private String naslov;
    private String opis;
    private double cena;
    private String lokacija;
    private int vlasnikId;
    private String datumPostavljanja;
    private boolean aktivan;
    private String putanjaSlike;

    // Konstruktor
    public Oglas(int id, String naslov, String opis, double cena,
                 String lokacija, int vlasnikId, String datumPostavljanja,
                 boolean aktivan, String putanjaSlike) {
        this.id = id;
        this.naslov = naslov;
        this.opis = opis;
        this.cena = cena;
        this.lokacija = lokacija;
        this.vlasnikId = vlasnikId;
        this.datumPostavljanja = datumPostavljanja;
        this.aktivan = aktivan;
        this.putanjaSlike = putanjaSlike;
    }

    // GETTERI
    public int getId() { return id; }
    public String getNaslov() {
        return naslov; }

    public String getOpis() {
        return opis;
    }
    public double getCena() {
        return cena;
    }

    public String getLokacija() {
        return lokacija;
    }
    public int getVlasnikId() { return
            vlasnikId;
    }
    public String getDatumPostavljanja() { return
            datumPostavljanja;
    }
    public boolean isAktivan() { return
            aktivan;
    }
    public String getPutanjaSlike() { return
            putanjaSlike;
    }

    // SETTERI
    public void setNaslov(String naslov) {
        this.naslov = naslov;

    }
    public void setOpis(String opis) {
        this.opis = opis;
    }
    public void setCena(double cena) {
        this.cena = cena;
    }
    public void setLokacija(String lokacija) {
        this.lokacija = lokacija;
    }
    public void setAktivan(boolean aktivan) {
        this.aktivan = aktivan;
    }
    public void setPutanjaSlike(String putanjaSlike) {
        this.putanjaSlike = putanjaSlike;
    }

    @Override
    public String toString() {
        return "Oglas{" +
                "id=" + id +
                ", naslov='" + naslov + '\'' +
                ", opis='" + opis + '\'' +
                ", cena=" + cena +
                ", lokacija='" + lokacija + '\'' +
                ", vlasnikId=" + vlasnikId +
                ", datumPostavljanja='" + datumPostavljanja + '\'' +
                ", aktivan=" + aktivan +
                ", putanjaSlike='" + putanjaSlike + '\'' +
                '}';
    }
}
