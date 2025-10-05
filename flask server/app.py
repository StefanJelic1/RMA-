from datetime import date
from flask import Flask, jsonify, request, send_from_directory
from flask_cors import CORS
import os

app = Flask(__name__)
CORS(app)

# ----------------- PODACI -----------------
users = [
    {"id": 1, "ime": "Marko", "prezime": "Petrovic",
     "email": "marko@example.com", "lozinka": "marko123","putanja": None},
    {"id": 2, "ime": "Jovana", "prezime": "Nikolic",
     "email": "jovana@example.com", "lozinka": "jovana123","putanja": None}
]

ads = [
    {"id": 1, "naslov": "iPhone 13 na prodaju", "opis": "Kao nov, bez ogrebotina",
     "cena": 600.0, "lokacija": "Beograd", "vlasnikId": 1,
     "datumPostavljanja": "2025-06-06", "aktivan": True, "putanja": "iphone.png"},
    {"id": 2, "naslov": "Gaming laptop ASUS", "opis": "Odlične performanse, 16GB RAM",
     "cena": 900.0, "lokacija": "Novi Sad", "vlasnikId": 2,
     "datumPostavljanja": "2025-06-06", "aktivan": True, "putanja": "racunar.png"},
     {"id": 3, "naslov": "Samsung Galaxy S21", "opis": "Odlično očuvan, bez oštećenja",
     "cena": 550.0, "lokacija": "Niš", "vlasnikId": 1,
     "datumPostavljanja": "2025-06-07", "aktivan": True, "putanja": "s21.jpg"},
    
    {"id": 4, "naslov": "MacBook Pro 2020", "opis": "16GB RAM, SSD 512GB, kao nov",
     "cena": 1500.0, "lokacija": "Beograd", "vlasnikId": 2,
     "datumPostavljanja": "2025-06-07", "aktivan": True, "putanja": "macbook.jpg"},
    
    {"id": 5, "naslov": "Sony PlayStation 5", "opis": "Fabricki zapakovan, sa kontrolerom",
     "cena": 700.0, "lokacija": "Novi Sad", "vlasnikId": 1,
     "datumPostavljanja": "2025-06-08", "aktivan": True, "putanja": "ps5.jpg"},
    
    {"id": 6, "naslov": "Xiaomi Mi Band 7", "opis": "Pametni narukvica, crna boja, nova",
     "cena": 50.0, "lokacija": "Subotica", "vlasnikId": 2,
     "datumPostavljanja": "2025-06-08", "aktivan": True, "putanja": "sat.jpg"},
    
    {"id": 7, "naslov": "Dell Inspiron 15", "opis": "Laptop za posao i učenje, 8GB RAM",
     "cena": 450.0, "lokacija": "Kragujevac", "vlasnikId": 2,
     "datumPostavljanja": "2025-06-09", "aktivan": True, "putanja": "dell.jpg"}
]

# ----------------- TEST RUTA -----------------
@app.route('/')
def home():
    return "Flask server radi!"

# ----------------- KORISNICI -----------------
@app.route('/api/users', methods=['GET'])
def get_users():
    return jsonify(users)

@app.route('/api/users/<int:userId>', methods=['GET'])
def get_user(userId):
    korisnik = next((u for u in users if u["id"] == userId), None)
    if korisnik:
        return jsonify(korisnik), 200
    return jsonify({"error": "Korisnik nije pronađen"}), 404

@app.route('/api/add_user', methods=['POST'])
def add_user():
    data = request.get_json()
    novi_korisnik = {
        "id": len(users) + 1,
        "ime": data["ime"],
        "prezime": data["prezime"],
        "email": data["email"],
        "lozinka": data["lozinka"]
    }
    users.append(novi_korisnik)
    return jsonify(novi_korisnik), 201

@app.route('/api/users/<int:userId>', methods=['PUT'])
def update_user(userId):
    data = request.get_json()
    korisnik = next((u for u in users if u["id"] == userId), None)
    if not korisnik:
        return jsonify({"error": "Korisnik nije pronađen"}), 404

    for field in ["ime", "prezime", "email", "lozinka","putanja"]:
        if field in data:
            korisnik[field] = data[field]

    return jsonify(korisnik), 200
    

@app.route('/api/users/<int:userId>', methods=['DELETE'])
def delete_user(userId):
    global users
    users = [u for u in users if u["id"] != userId]
    return jsonify({"message": "Korisnik obrisan"}), 200

@app.route('/api/login', methods=['POST'])
def login():
    data = request.json
    email = data.get("email")
    lozinka = data.get("lozinka")
    korisnik = next((u for u in users if u["email"] == email and u["lozinka"] == lozinka), None)
    if korisnik:
        return jsonify({"message": "Prijava uspešna", "user": korisnik}), 200
    return jsonify({"message": "Neispravan email ili lozinka"}), 401

# ----------------- OGLASI -----------------
@app.route('/api/ads', methods=['GET'])
def get_ads():
    return jsonify(ads)

@app.route('/api/ads/<int:adId>', methods=['GET'])
def get_ad(adId):
    ad = next((a for a in ads if a["id"] == adId), None)
    if ad:
        return jsonify(ad), 200
    return jsonify({"error": "Oglas nije pronađen"}), 404

@app.route('/api/add_ad', methods=['POST'])
def add_ad():
    data = request.get_json()
    novi_ad = {
        "id": len(ads) + 1,
        "naslov": data["naslov"],
        "opis": data["opis"],
        "cena": data["cena"],
        "lokacija": data["lokacija"],
        "vlasnikId": data["vlasnikId"],
        "datumPostavljanja": date.today().strftime("%Y-%m-%d"),
        "aktivan": True,
        "putanja": data.get("putanja", "")
    }
    ads.append(novi_ad)
    return jsonify(novi_ad), 201

@app.route('/api/ads/<int:adId>', methods=['PUT'])
def update_ad(adId):
    data = request.get_json()
    for ad in ads:
        if ad["id"] == adId:
            ad.update(data)
            return jsonify(ad), 200
    return jsonify({"error": "Oglas nije pronađen"}), 404

@app.route('/api/ads/<int:adId>', methods=['DELETE'])
def delete_ad(adId):
    global ads
    ads = [a for a in ads if a["id"] != adId]
    return jsonify({"message": "Oglas obrisan"}), 200

# ----------------- SERVIRANJE SLIKA -----------------
@app.route('/static/slike/<path:filename>')
def get_image(filename):
    return send_from_directory(os.path.join(app.root_path, 'static/slike'), filename)

# ----------------- RUN SERVER -----------------
if __name__ == '__main__':
    app.run(debug=True, host="0.0.0.0", port=5000)
