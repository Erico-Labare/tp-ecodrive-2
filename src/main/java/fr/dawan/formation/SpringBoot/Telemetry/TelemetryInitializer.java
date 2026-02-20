package fr.dawan.formation.SpringBoot.Telemetry;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class TelemetryInitializer {

    private static final Logger logger = LoggerFactory.getLogger(TelemetryInitializer.class);

    private static final List<String> CITIES = List.of(
            "Paris", "Lyon", "Marseille", "Bordeaux", "Lille"
    );

    public static void main(String[] args) {

        try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {

            MongoDatabase database = mongoClient.getDatabase("ecodrive_db");
            MongoCollection<Document> collection = database.getCollection("telemetry_history");

            logger.info("Suppression ancienne collection ...");
            collection.drop();

            logger.info("Génération de 100 000 entrées télémétriques ...");

            Random random = new Random();
            List<Document> batch = new ArrayList<>();

            for (int i = 1; i <= 100_000; i++) {

                String vehicleId = "N°" + (random.nextInt(100) + 1);

                Instant timestamp = Instant.now()
                        .minus(random.nextInt(90), ChronoUnit.DAYS);

                Document doc = new Document()
                        .append("vehicleId", vehicleId)
                        .append("timestamp", Date.from(timestamp))
                        .append("city", CITIES.get(random.nextInt(CITIES.size())))
                        .append("distanceKm", random.nextDouble() * 100)
                        .append("energyConsumed", random.nextDouble() * 50);

                batch.add(doc);

                if (i % 1000 == 0) {
                    collection.insertMany(batch);
                    batch.clear();
                    logger.info("{} documents insérés ...", i);
                }
            }

            logger.info("100 000 documents insérés avec succès.");

        } catch (Exception e) {
            logger.error("Erreur génération massive : {}", e.getMessage(), e);
        }
    }
}