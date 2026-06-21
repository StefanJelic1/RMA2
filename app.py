from flask import Flask, jsonify, request
from flask_cors import CORS

app = Flask(__name__)
CORS(app)  


# --- LAŽNA BAZA PODATAKA (U MEMORIJI) ---

users = [
    {
        "id": 1, 
        "name": "Admin Administrator", 
        "email": "admin@gmail.com", 
        "lozinka": "admin123", 
        "role": "admin"
    },
    {
        "id": 2, 
        "name": "Marko Markovic", 
        "email": "marko@gmail.com", 
        "lozinka": "marko123", 
        "role": "user"
    }
]

routes = [
    {
        "id": 1, 
        "mestoPolaska": "Novi Sad", 
        "mestoDolaska": "Beograd", 
        "vremePolaska": "08:00", 
        "vremeDolaska": "09:30", 
        "cena": 850.00, 
        "slobodnaMesta": 25
    },
    {
        "id": 2, 
        "mestoPolaska": "Beograd", 
        "mestoDolaska": "Nis", 
        "vremePolaska": "12:15", 
        "vremeDolaska": "15:00", 
        "cena": 1400.00, 
        "slobodnaMesta": 40
    },
    {
        "id": 3, 
        "mestoPolaska": "Subotica", 
        "mestoDolaska": "Novi Sad", 
        "vremePolaska": "17:30", 
        "vremeDolaska": "19:00", 
        "cena": 600.00, 
        "slobodnaMesta": 12
    },
    {
        "id": 4, 
        "mestoPolaska": "Novi Sad", 
        "mestoDolaska": "Zlatibor", 
        "vremePolaska": "06:00", 
        "vremeDolaska": "10:30", 
        "cena": 1800.00, 
        "slobodnaMesta": 0  
    }
]

tickets = [
    {
        "id": 1,
        "userId": 2,
        "routeId": 1,
        "route": {  
            "id": 1, 
            "mestoPolaska": "Novi Sad", 
            "mestoDolaska": "Beograd", 
            "vremePolaska": "08:00", 
            "vremeDolaska": "09:30", 
            "cena": 850.00, 
            "slobodnaMesta": 25
        }
    }
]


@app.route('/')
def home():
    return "Server za aplikaciju 'Rezerviši polazak' uspešno radi!"


# --- AUTENTIFIKACIJA ---

@app.route('/api/login', methods=['POST'])
def login_user():
    data = request.get_json()
    email = data.get("email")
    password = data.get("password")  

    user = next((u for u in users if u["email"] == email and u["lozinka"] == password), None)

    if user:
        return jsonify(user), 200
    else:
        return jsonify({"error": "Pogrešan email ili lozinka"}), 401


@app.route('/api/register', methods=['POST'])
def register_user():
    data = request.get_json()
    email = data.get("email")
    
    if any(u["email"] == email for u in users):
        return jsonify({"error": "Email je već u upotrebi"}), 400

    new_user = {
        "id": len(users) + 1,
        "name": data.get("name"),
        "email": email,
        "lozinka": data.get("password"), 
        "role": data.get("role", "user") 
    }
    users.append(new_user)
    return jsonify(new_user), 201


# --- AUTOBUSKE LINIJE (ROUTES) ---

@app.route('/api/routes', methods=['GET'])
def get_all_routes():
    return jsonify(routes), 200


@app.route('/api/routes/search', methods=['GET'])
def search_routes():
    query = request.args.get('query', '')
    filtered_routes = []

    for r in routes:
        if query.lower() in r["mestoPolaska"].lower() or query.lower() in r["mestoDolaska"].lower():
            filtered_routes.append(r)

    return jsonify(filtered_routes), 200


@app.route('/api/routes', methods=['POST'])
def create_route():
    data = request.get_json()

    new_route = {
        "id": len(routes) + 1,
        "mestoPolaska": data.get("mestoPolaska"),
        "mestoDolaska": data.get("mestoDolaska"),
        "vremePolaska": data.get("vremePolaska"),
        "vremeDolaska": data.get("vremeDolaska"),
        "cena": float(data.get("cena", 0)),
        "slobodnaMesta": int(data.get("slobodnaMesta", 0))
    }
    routes.append(new_route)
    return jsonify(new_route), 201


# --- KARTE (TICKETS) ---

@app.route('/api/tickets', methods=['POST'])
def buy_ticket():
    data = request.get_json()
    
    print("--- PRIMLJEN ZAHTEV ZA KUPUOVINU KARTE ---")
    print(f"Stigli podaci: {data}")

    
    user_id = data.get("userId") if data.get("userId") is not None else data.get("user_id")
    route_id = data.get("routeId") if data.get("routeId") is not None else data.get("route_id")

   
    route = next((r for r in routes if r["id"] == route_id), None)

    if not route:
        print(f"GREŠKA: Relacija sa ID-em {route_id} ne postoji u bazi servera!")
        return jsonify({"error": f"Relacija sa ID {route_id} ne postoji"}), 404

    if route["slobodnaMesta"] <= 0:
        print("GREŠKA: Nema slobodnih mesta!")
        return jsonify({"error": "Nema slobodnih mesta"}), 400
        
    route["slobodnaMesta"] -= 1

    new_ticket = {
        "id": len(tickets) + 1,
        "userId": user_id,
        "routeId": route_id,
        "route": route 
    }
    tickets.append(new_ticket)
    print("USPEH: Karta uspešno kreirana!")
    return jsonify(new_ticket), 201


@app.route('/api/tickets/user/<int:user_id>', methods=['GET'])
def get_user_tickets(user_id):
    user_tickets = [t for t in tickets if t["userId"] == user_id]
    return jsonify(user_tickets), 200


if __name__ == '__main__':
    app.run(debug=True, host="0.0.0.0", port=5000)