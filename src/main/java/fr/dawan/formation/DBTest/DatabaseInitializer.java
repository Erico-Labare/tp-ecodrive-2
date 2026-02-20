package fr.dawan.formation.DBTest;

import java.time.Instant;
import java.util.Arrays;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class DatabaseInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final MongoDatabase database;

    public DatabaseInitializer(MongoDatabase database) {
        this.database = database;
    }

    public void resetDatabase() {

        logger.warn(">> Réinitialisation complète de la base ecodrive_db ...");

        // Suppression collections si elles existent
        database.getCollection("users").drop();
        database.getCollection("vehicles").drop();

        logger.info("=> Anciennes collections supprimées.");

        // Recréation collections
        database.createCollection("users");
        database.createCollection("vehicles");

        MongoCollection<Document> users = database.getCollection("users");
        MongoCollection<Document> vehicles = database.getCollection("vehicles");

        /////////////////////////////////////
        // Insertion Users
        /////////////////////////////////////

        Document jean = new Document("name", "Jean Bon")
                .append("email", "jean.bon@ecodrive.com")
                .append("role", "driver");

        Document martin = new Document("name", "Martin Matin")
                .append("email", "martin.matin@ecodrive.com")
                .append("role", "driver");

        users.insertMany(Arrays.asList(jean, martin));

        logger.info("=> Users insérés.");

        /////////////////////////////////////
        // Insertion Vehicles
        /////////////////////////////////////

        Document vehicle1 = new Document("licensePlate", "EV-2026-TSLA")
                .append("brand", "Tesla")
                .append("model", "Model 3")
                .append("owner_id", jean.getObjectId("_id"))
                .append("telemetry",
                        new Document("batteryLevel", 75)
                                .append("mileage", 20000)
                                .append("lastUpdate", Instant.now()))
                .append("incidents", Arrays.asList(
                        new Document("type", "Moteur")
                                .append("description", "Bruit étrange")
                                .append("date", Instant.parse("2026-01-10T00:00:00Z"))
                ));

        Document vehicle2 = new Document("licensePlate", "EV-2026-RNO")
                .append("brand", "Renault")
                .append("model", "Zoé")
                .append("owner_id", martin.getObjectId("_id"))
                .append("telemetry",
                        new Document("batteryLevel", 60)
                                .append("mileage", 15000)
                                .append("lastUpdate", Instant.now()))
                .append("incidents", Arrays.asList());

        vehicles.insertMany(Arrays.asList(vehicle1, vehicle2));

        logger.info("=> Vehicles insérés.");

        logger.info(">> Base initialisée avec succès.");
    }
}
