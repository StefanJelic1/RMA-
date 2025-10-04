package com.example.a2022_271501.utils.model;

import java.io.Serializable;

public class Korisnik implements Serializable {
    private int id;
    private String ime;
    private String prezime;
    private String email;
    private String lozinka;



    public Korisnik(int id, String ime, String prezime, String email, String lozinka) {
        this.id = id;
        this.ime = ime;
        this.prezime = prezime;
        this.email = email;
        this.lozinka = lozinka;

    }

    // GETTERI
    public int getId() {
        return id;
    }
    public String getIme() {
        return ime;
    }
    public String getPrezime() {
        return prezime;
    }
    public String getEmail() {
        return email;
    }
    public String getLozinka() {
        return lozinka;
    }



    // SETTERI
    public void setIme(String ime) {
        this.ime = ime;
    }
    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setLozinka(String lozinka) {
        this.lozinka = lozinka;
    }


    public void setId(int id) {

    }
}
