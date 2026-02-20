package fr.dawan.formation.SpringBoot;


import fr.dawan.formation.SpringBoot.Model.Vehicle;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import java.util.List;

@Component
public class VehicleInitializerApp implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(VehicleInitializerApp.class);

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public void run(String... args) {

        logger.info("Initialisation de la collection vehicles...");

        // Drop si elle existe
        if (mongoTemplate.collectionExists(Vehicle.class)) {
            mongoTemplate.dropCollection(Vehicle.class);
            logger.info("Collection vehicles supprimée.");
        }

        // Création de la collection
        mongoTemplate.createCollection(Vehicle.class);
        logger.info("Collection vehicles créée.");

        // Création d'utilisateurs fictifs pour ownerId
        ObjectId owner1 = new ObjectId();
        ObjectId owner2 = new ObjectId();

        // Insertion de 10 véhicules simples
        List<Vehicle> vehicles = List.of(
                new Vehicle("EV-2026-TSLA1", "Tesla", "Model 3", owner1, "AVAILABLE"),
                new Vehicle("EV-2026-TSLA2", "Tesla", "Model X", owner2, "IN_MAINTENANCE"),
                new Vehicle("EV-2026-RNO1", "Renault", "Zoé", owner1, "AVAILABLE"),
                new Vehicle("EV-2026-RNO2", "Renault", "Twingo", owner2, "AVAILABLE"),
                new Vehicle("EV-2026-NIS1", "Nissan", "Leaf", owner1, "AVAILABLE"),
                new Vehicle("EV-2026-NIS2", "Nissan", "Ariya", owner2, "IN_MAINTENANCE"),
                new Vehicle("EV-2026-BMW1", "BMW", "i3", owner1, "AVAILABLE"),
                new Vehicle("EV-2026-BMW2", "BMW", "iX", owner2, "AVAILABLE"),
                new Vehicle("EV-2026-AUDI1", "Audi", "e-tron", owner1, "AVAILABLE"),
                new Vehicle("EV-2026-AUDI2", "Audi", "e-tron GT", owner2, "IN_MAINTENANCE")
        );

        mongoTemplate.insertAll(vehicles);

        logger.info("Véhicules insérés : {}", vehicles.size());
    }
}