package fr.dawan.formation.SpringBoot.Telemetry;

import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;

import org.bson.Document;
import org.bson.json.JsonWriterSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

public class TelemetryPerformanceTest {

    private static final Logger logger = LoggerFactory.getLogger(TelemetryPerformanceTest.class);

    public static void main(String[] args) {

        try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {

            MongoDatabase database = mongoClient.getDatabase("ecodrive_db");
            MongoCollection<Document> collection =
                    database.getCollection("telemetry_history");

            String vehicleId = "N°1";

            Date lastMonth = Date.from(
                    Instant.now().minus(100, ChronoUnit.DAYS)
            );

            // TEST SANS INDEX
            logger.info("TEST SANS INDEX");

            long start = System.currentTimeMillis();

            collection.find(
                    Filters.and(
                            Filters.eq("vehicleId", vehicleId),
                            Filters.gte("timestamp", lastMonth)
                    )
            ).first();

            long end = System.currentTimeMillis();

            logger.info("Temps sans index : {} ms", (end - start));

            Document explainWithoutIndex = collection.find(
                    Filters.and(
                            Filters.eq("vehicleId", vehicleId),
                            Filters.gte("timestamp", lastMonth)
                    )
            ).explain();

            logger.info("Explain sans index :");
            logger.info(explainWithoutIndex.toJson(
                    JsonWriterSettings.builder().indent(true).build()));

            //CRÉATION INDEX COMPOSÉ
            logger.info("Création index composé {vehicleId:1, timestamp:-1}");

            collection.createIndex(
                    Indexes.compoundIndex(
                            Indexes.ascending("vehicleId"),
                            Indexes.descending("timestamp")
                    )
            );

            logger.info("Index composé créé.");

            logger.info("TEST AVEC INDEX");

            long startIndexed = System.currentTimeMillis();

            collection.find(
                    Filters.and(
                            Filters.eq("vehicleId", vehicleId),
                            Filters.gte("timestamp", lastMonth)
                    )
            ).first();

            long endIndexed = System.currentTimeMillis();

            logger.info("Temps avec index : {} ms",
                    (endIndexed - startIndexed));

            Document explainWithIndex = collection.find(
                    Filters.and(
                            Filters.eq("vehicleId", vehicleId),
                            Filters.gte("timestamp", lastMonth)
                    )
            ).explain();

            logger.info("Explain avec index :");
            logger.info(explainWithIndex.toJson(
                    JsonWriterSettings.builder().indent(true).build()));

        } catch (Exception e) {
            logger.error("Erreur test performance : {}", e.getMessage(), e);
        }
    }
}