package fr.dawan.formation.DBTest;

import java.util.Scanner;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class App {

    private static final Logger logger = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {

        try (MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017")) {

            MongoDatabase database = mongoClient.getDatabase("ecodrive_db");

            VehicleService vehicleService = new VehicleService(database);
            FleetAnalytics fleetAnalytics = new FleetAnalytics(database);
            IncidentMediaService mediaService = new IncidentMediaService(database);
            DatabaseInitializer initializer = new DatabaseInitializer(database);

            Scanner scanner = new Scanner(System.in);
            boolean running = true;

            logger.info("Application EcoDrive démarrée.");

            while (running) {

                System.out.println("\n========= MENU ECODRIVE =========");
                System.out.println("1 - Enregistrer un véhicule");
                System.out.println("2 - Mettre à jour télémétrie");
                System.out.println("3 - Ajouter un incident");
                System.out.println("4 - Véhicules en mauvais état");
                System.out.println("5 - Moyenne batterie par marque");
                System.out.println("6 - Alerte incidents moteur");
                System.out.println("7 - Top 3 conducteurs");
                System.out.println("8 - Upload photo incident");
                System.out.println("9 - Télécharger photo incident");
                System.out.println("10 - Initialiser / Réinitialiser la base de données");
                System.out.println("0 - Quitter");
                System.out.print("Choix : ");

                String choice = scanner.nextLine();

                switch (choice) {

                    // Enregistrement d'un véhicule
                    case "1":
                        System.out.print("Marque : ");
                        String brand = scanner.nextLine();

                        System.out.print("Modèle : ");
                        String model = scanner.nextLine();

                        System.out.print("Plaque : ");
                        String plate = scanner.nextLine();

                        System.out.print("Owner ID (ObjectId) : ");
                        ObjectId ownerId = new ObjectId(scanner.nextLine());

                        // Specs techniques
                        System.out.print("Puissance (ch) : ");
                        int power = Integer.parseInt(scanner.nextLine());

                        System.out.print("Capacité batterie (kWh) : ");
                        int batteryCapacity = Integer.parseInt(scanner.nextLine());

                        Document specs = new Document("power", power)
                                .append("batteryCapacity", batteryCapacity);

                        vehicleService.registerVehicle(
                                brand,
                                model,
                                plate,
                                ownerId,
                                specs
                        );
                        break;

                    // Mise à jour de la télémétrie    
                    case "2":
                        System.out.print("Plaque : ");
                        String plateTelemetry = scanner.nextLine();

                        System.out.print("Niveau batterie : ");
                        int battery = Integer.parseInt(scanner.nextLine());

                        System.out.print("Latitude : ");
                        double lat = Double.parseDouble(scanner.nextLine());

                        System.out.print("Longitude : ");
                        double lng = Double.parseDouble(scanner.nextLine());

                        vehicleService.updateTelemetry(
                                plateTelemetry,
                                battery,
                                lat,
                                lng
                        );
                        break;

                    // Enregistrement d'un incident    
                    case "3":
                        System.out.print("Plaque : ");
                        String plateIncident = scanner.nextLine();

                        System.out.print("Type incident : ");
                        String type = scanner.nextLine();

                        System.out.print("Description : ");
                        String description = scanner.nextLine();

                        vehicleService.registerIncident(
                                plateIncident,
                                type,
                                description
                        );
                        break;

                    // Véhicules en mauvais état
                    case "4":
                        vehicleService.findBadVehicles();
                        break;

                    // Moyenne de batterie par marque    
                    case "5":
                        fleetAnalytics.averageBatteryByBrand();
                        break;

                    // Alerte incidents moteur    
                    case "6":
                        fleetAnalytics.engineIncidentAlert();
                        break;

                    // Top 3 conducteurs    
                    case "7":
                        fleetAnalytics.topDrivers();
                        break;

                    // Upload photo d'incident
                    case "8":
                        System.out.print("Plaque : ");
                        String plateUpload = scanner.nextLine();

                        System.out.print("Index incident (ex: 0) : ");
                        int indexUpload = Integer.parseInt(scanner.nextLine());

                        System.out.print("Chemin fichier : ");
                        String pathUpload = scanner.nextLine();

                        mediaService.uploadIncidentEvidence(
                                plateUpload,
                                indexUpload,
                                pathUpload
                        );
                        break;

                    // Télécharger photo d'incident    
                    case "9":
                        System.out.print("Plaque : ");
                        String plateDownload = scanner.nextLine();

                        System.out.print("Index incident (ex: 0) : ");
                        int indexDownload = Integer.parseInt(scanner.nextLine());

                        System.out.print("Chemin destination (ex: C:\\Users\\Admin\\Documents\\constat1.jpg) : ");
                        String pathDownload = scanner.nextLine();

                        mediaService.getIncidentEvidence(
                                plateDownload,
                                indexDownload,
                                pathDownload
                        );
                        break;

                    // Initialiser / Réinitialiser la base de données
                    case "10":
                        System.out.println("ATTENTION : Cela supprimera toutes les données.");
                        System.out.print("Confirmer (oui/non) : ");
                        String confirm = scanner.nextLine();

                        if (confirm.equalsIgnoreCase("oui")) {
                            initializer.resetDatabase();
                        } else {
                            System.out.println("Opération annulée.");
                        }
                        break;

                    case "0":
                        running = false;
                        logger.info("Fermeture de l'application.");
                        break;

                    default:
                        System.out.println("Choix invalide.");
                }
            }

            scanner.close();

        } catch (Exception e) {
            logger.error("Erreur générale : {}", e.getMessage(), e);
        }
    }
}