/////////////////////////////////////
// Création base et collections
/////////////////////////////////////

use ecodrive_db

db.createCollection("users")
db.createCollection("vehicles")

/////////////////////////////////////
// Insertion Users
/////////////////////////////////////

db.users.insertMany([
    {
        name: "Jean Bon",
        email: "jean.bon@ecodrive.com",
        role: "driver",
    },
    {
        name: "Martin Matin",
        email: "martin.matin@ecodrive.com",
        role: "driver",
    }
])

/////////////////////////////////////
// Insertion Vehicles
/////////////////////////////////////

var jean = db.users.findOne({ name: "Jean Bon" })
var martin = db.users.findOne({ name: "Martin Matin" })

db.vehicles.insertMany([
    {
        licensePlate: "EV-2026-TSLA",
        brand: "Tesla",
        model: "Model 3",
        owner_id: jean._id,
        telemetry: {
            batteryLevel: 75,
            mileage: 20000,
            lastUpdate: new Date()
        },
        incidents: [
            {
                type: "Moteur",
                description: "Bruit étrange",
                date: new Date("2026-01-10")
            }
        ]
    },
    {
        licensePlate: "EV-2026-RNO",
        brand: "Renault",
        model: "Zoé",
        owner_id: martin._id,
        telemetry: {
            batteryLevel: 60,
            mileage: 15000,
            lastUpdate: new Date()
        },
        incidents: []
    }
])

/////////////////////////////////////
// Exemple d'indexation optionnel
/////////////////////////////////////

db.vehicles.createIndex({ owner_id: 1 })
db.vehicles.createIndex({ brand: 1 })
db.vehicles.createIndex({ "telemetry.batteryLevel": 1 })
db.vehicles.createIndex({ "incidents.type": 1 })

/////////////////////////////////////
// Exemple de requêtes CRUD
/////////////////////////////////////

// Trouver véhicules batterie > 70
db.vehicles.find({
    "telemetry.batteryLevel": { $gt: 70 }
})

// Ajouter un incident
db.vehicles.updateOne(
    { licensePlate: "EV-2026-RNO" },
    {
        $push: {
            incidents: {
                type: "Batterie",
                description: "Charge lente",
                date: new Date()
            }
        }
    }
)

// Mettre à jour batterie
db.vehicles.updateOne(
    { licensePlate: "EV-2026-TSLA" },
    {
        $set: { "telemetry.batteryLevel": 80 }
    }
)

/////////////////////////////////////
// Exemple de requètes d'aggregations
/////////////////////////////////////

// Moyenne batterie par marque
db.vehicles.aggregate([
    {
        $group: {
            _id: "$brand",
            averageBattery: { $avg: "$telemetry.batteryLevel" }
        }
    },
    { $sort: { averageBattery: -1 } }
])

// Incidents moteur + nom conducteur
db.vehicles.aggregate([
    { $unwind: "$incidents" },
    { $match: { "incidents.type": "Moteur" } },
    {
        $lookup: {
            from: "users",
            localField: "owner_id",
            foreignField: "_id",
            as: "owner"
        }
    },
    { $unwind: "$owner" },
    {
        $project: {
            _id: 0,
            licensePlate: 1,
            brand: 1,
            driver: "$owner.name",
            incidentDate: "$incidents.date"
        }
    }
])

// Top 3 conducteurs
db.vehicles.aggregate([
    {
        $group: {
            _id: "$owner_id",
            totalVehicles: { $sum: 1 }
        }
    },
    { $sort: { totalVehicles: -1 } },
    { $limit: 3 },
    {
        $lookup: {
            from: "users",
            localField: "_id",
            foreignField: "_id",
            as: "user"
        }
    },
    { $unwind: "$user" },
    {
        $project: {
            _id: 0,
            driver: "$user.name",
            totalVehicles: 1
        }
    }
])

/////////////////////////////////////
// Vérification GridFS
/////////////////////////////////////

db.fs.files.find()
db.fs.chunks.find().limit(5)