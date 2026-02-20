package fr.dawan.formation.DBTest;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import com.mongodb.client.gridfs.model.GridFSUploadOptions;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import static com.mongodb.client.model.Updates.*;

public class IncidentMediaService {
    private static final Logger logger = LoggerFactory.getLogger(IncidentMediaService.class);

    private MongoCollection<Document> vehiclesCollection;
    private GridFSBucket gridFSBucket;

    public IncidentMediaService(MongoDatabase db) {
        this.vehiclesCollection = db.getCollection("vehicles");
        this.gridFSBucket = GridFSBuckets.create(db);
        logger.info("IncidentMediaService initialisé.");
    }

    // Méthode permettant d'uploader le constat (photo) dans GridFS.
    public void uploadIncidentEvidence(String licensePlate,
                                       int incidentIndex,
                                       String filePath) {

        try (InputStream streamToUpload = new FileInputStream(filePath)) {

            // Upload dans GridFS
            ObjectId fileId = gridFSBucket.uploadFromStream(
                    "incident_" + licensePlate,
                    streamToUpload,
                    new GridFSUploadOptions()
                            .metadata(new Document("type", "incident_photo"))
            );

            logger.info("Fichier uploadé dans GridFS avec ID {}", fileId);

            // Mise à jour de l'incident spécifique (via index)
            vehiclesCollection.updateOne(
                    Filters.eq("licensePlate", licensePlate),
                    set("incidents." + incidentIndex + ".evidenceFileId", fileId)
            );

            logger.info("Incident mis à jour avec preuve visuelle.");

        } catch (Exception e) {
            logger.error("Erreur upload fichier : {}", e.getMessage(), e);
        }
    }

    // Télécharge la photo sur le disque local.
    public void getIncidentEvidence(String licensePlate,
                                    int incidentIndex,
                                    String outputPath) {

        try {

            Document vehicle = vehiclesCollection.find(
                    Filters.eq("licensePlate", licensePlate)
            ).first();

            if (vehicle == null) {
                logger.warn("Véhicule introuvable.");
                return;
            }

            Document incident = (Document) ((java.util.List<?>) vehicle.get("incidents"))
                    .get(incidentIndex);

            ObjectId fileId = incident.getObjectId("evidenceFileId");

            if (fileId == null) {
                logger.warn("Aucune preuve associée à cet incident.");
                return;
            }

            try (OutputStream outputStream = new FileOutputStream(outputPath)) {
                gridFSBucket.downloadToStream(fileId, outputStream);
            }

            logger.info("Fichier téléchargé avec succès vers {}", outputPath);

        } catch (Exception e) {
            logger.error("Erreur téléchargement : {}", e.getMessage(), e);
        }
    }
}
