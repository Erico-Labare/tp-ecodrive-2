package fr.dawan.formation.SpringBoot.Telemetry;


import com.mongodb.client.*;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class TelemetryAggregationTest {

    private static final Logger logger = LoggerFactory.getLogger(TelemetryAggregationTest.class);

    public static void main(String[] args) {

        try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {

            MongoDatabase database = mongoClient.getDatabase("ecodrive_db");
            MongoCollection<Document> collection =
                    database.getCollection("telemetry_history");

            Date lastMonth = Date.from(
                    Instant.now().minus(100, ChronoUnit.DAYS)
            );

            logger.info("Aggregation : Consommation par ville (100 derniers jours)");

            long start = System.currentTimeMillis();

            List<Bson> pipeline = Arrays.asList(

                    // Filtre date
                    Aggregates.match(
                            Filters.gte("timestamp", lastMonth)
                    ),

                    // Group by city
                    Aggregates.group(
                            "$city",
                            Accumulators.sum("totalEnergy", "$energyConsumed"),
                            Accumulators.sum("count", 1)
                    ),

                    // Tri décroissant sur énergie
                    Aggregates.sort(Sorts.descending("totalEnergy"))
            );

            AggregateIterable<Document> results =
                    collection.aggregate(pipeline);

            long end = System.currentTimeMillis();

            logger.info("Temps agrégation : {} ms", (end - start));

            logger.info("Résultats :");

            for (Document doc : results) {
                logger.info(doc.toJson());
            }

        } catch (Exception e) {
            logger.error("Erreur aggregation : {}", e.getMessage(), e);
        }
    }
}
