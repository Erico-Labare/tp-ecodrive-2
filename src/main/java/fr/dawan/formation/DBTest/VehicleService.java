package fr.dawan.formation.DBTest;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Arrays;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

public class VehicleService {

    private static final Logger logger = LoggerFactory.getLogger(VehicleService.class);
    private MongoCollection<Document> collection;

    public VehicleService(MongoDatabase db) {
        this.collection = db.getCollection("vehicles");
        logger.info(">> VehicleService initialisé.");
    }

    // Créer un véhicule avec ses données techniques.
    public void registerVehicle(String brand,
                                String model,
                                String licensePlate,
                                ObjectId ownerId,
                                Document specs) {

        Document vehicle = new Document("brand", brand)
                .append("model", model)
                .append("licensePlate", licensePlate)
                .append("owner_id", ownerId)
                .append("telemetry", new Document("batteryLevel", 100)
                        .append("gps", new Document("lat", 0).append("lng", 0)))
                .append("specs", specs)
                .append("incidents", Arrays.asList());

        collection.insertOne(vehicle);

        logger.info("=> Véhicule enregistré : {} {}", brand, model);
    }

    // Mettre à jour uniquement la batterie et le GPS
    public void updateTelemetry(String licensePlate,
                                int newBatteryLevel,
                                double lat,
                                double lng) {

        UpdateResult result = collection.updateOne(
                eq("licensePlate", licensePlate),
                combine(
                        set("telemetry.batteryLevel", newBatteryLevel),
                        set("telemetry.gps.lat", lat),
                        set("telemetry.gps.lng", lng)
                )
        );

        if (result.getModifiedCount() > 0) {
            logger.info("=> Télémétrie mise à jour pour {}", licensePlate);
        } else {
            logger.warn("=> Aucun véhicule trouvé pour {}", licensePlate);
        }
    }

    // Ajouter un incident au tableau
    public void registerIncident(String licensePlate,
                                 String type,
                                 String description) {

        Document incident = new Document("date", Instant.now())
                .append("type", type)
                .append("description", description);

        UpdateResult result = collection.updateOne(
                eq("licensePlate", licensePlate),
                push("incidents", incident)
        );

        if (result.getModifiedCount() > 0) {
            logger.info("=> Incident ajouté au véhicule {}", licensePlate);
        } else {
            logger.warn("=> Impossible d'ajouter incident, véhicule non trouvé.");
        }
    }

    public void findBadVehicles() {

        logger.info("=> Recherche des véhicules en mauvais état ...");

        var results = collection.find(
                and(
                        lt("telemetry.batteryLevel", 20),
                        expr(new Document("$gt",
                                Arrays.asList(
                                        new Document("$size", "$incidents"),
                                        2
                                )
                        ))
                )
        );

        boolean found = false;

        for (Document doc : results) {
            found = true;
            logger.warn("=> Véhicule en mauvais état : {}", doc.toJson());
        }

        if (!found) {
            logger.info("=> Aucun véhicule en mauvais état trouvé.");
        }
    }
}