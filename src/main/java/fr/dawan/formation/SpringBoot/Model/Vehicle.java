package fr.dawan.formation.SpringBoot.Model;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "vehicles")
public class Vehicle {

    @Id
    private ObjectId id;

    private String licensePlate;
    private String brand;
    private String model;
    private ObjectId ownerId;
    private String status;


    public Vehicle() {}

    public Vehicle(String licensePlate, String brand, String model, ObjectId ownerId, String status) {
        this.licensePlate = licensePlate;
        this.brand = brand;
        this.model = model;
        this.ownerId = ownerId;
        this.status = status;
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public ObjectId getOwnerId() { return ownerId; }
    public void setOwnerId(ObjectId ownerId) { this.ownerId = ownerId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Vehicle{" +
                "id=" + id +
                ", licensePlate='" + licensePlate + '\'' +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", ownerId=" + ownerId +
                ", status='" + status + '\'' +
                '}';
    }
}