package fr.dawan.formation.DBTest;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Arrays;
import java.util.List;
import static com.mongodb.client.model.Aggregates.*;
import static com.mongodb.client.model.Accumulators.*;
import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Sorts.*;

public class FleetAnalytics {
    private static final Logger logger = LoggerFactory.getLogger(FleetAnalytics.class);
    private MongoCollection<Document> vehiclesCollection;

    public FleetAnalytics(MongoDatabase db) {
        this.vehiclesCollection = db.getCollection("vehicles");
        logger.info(">> FleetAnalytics initialisé.");
    }

    // Calcule de la moyenne du niveau de batterie par marque de véhicule.
    public void averageBatteryByBrand() {
        logger.info(">> Calcul de la moyenne batterie par marque ...");

        List<Bson> pipeline = Arrays.asList(
                group("$brand",
                        avg("averageBattery", "$telemetry.batteryLevel")
                ),
                sort(descending("averageBattery"))
        );

        vehiclesCollection.aggregate(pipeline)
                .forEach(doc -> logger.info("=> Résultat : {}", doc.toJson()));
    }

    // Liste des véhicules ayant eu des incidents de type "Moteur".
    public void engineIncidentAlert() {
        logger.info(">> Recherche des incidents type 'Moteur' ...");

        List<Bson> pipeline = Arrays.asList(

                // éclate incidents
                unwind("$incidents"),

                // filtre type moteur
                match(eq("incidents.type", "Moteur")),

                // jointure avec users
                lookup("users", "owner_id", "_id", "owner"),

                // éclate owner
                unwind("$owner"),

                // projection finale
                project(new Document("vehicle", "$licensePlate")
                        .append("brand", 1)
                        .append("incidentDate", "$incidents.date")
                        .append("driverName", "$owner.name")
                        .append("_id", 0)
                )
        );

        vehiclesCollection.aggregate(pipeline)
                .forEach(doc -> logger.warn("=> Alerte Maintenance : {}", doc.toJson()));
    }

    // Top 3 des utilisateurs qui possèdent le plus de véhicules.
    public void topDrivers() {
        logger.info(">> Recherche des top 3 conducteurs ...");

        List<Bson> pipeline = Arrays.asList(
                group("$owner_id", sum("totalVehicles", 1)),
                sort(descending("totalVehicles")),
                limit(3),
                lookup("users", "_id", "_id", "user"),
                unwind("$user"),
                project(new Document("driver", "$user.name")
                        .append("totalVehicles", 1)
                        .append("_id", 0)
                )
        );

        vehiclesCollection.aggregate(pipeline)
                .forEach(doc -> logger.info("=> Top conducteur : {}", doc.toJson()));
    }
}
