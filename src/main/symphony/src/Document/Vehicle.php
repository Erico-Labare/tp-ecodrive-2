<?php
namespace App\Document;

use Doctrine\ODM\MongoDB\Mapping\Annotations as MongoDB;

#[MongoDB\Document(collection: "vehicles")]
class Vehicle
{
    #[MongoDB\Id]
    private ?string $id = null;

    #[MongoDB\Field(type: "string")]
    private string $licensePlate;

    #[MongoDB\Field(type: "string")]
    private string $brand;

    #[MongoDB\Field(type: "string")]
    private string $model;

    #[MongoDB\Field(type: "string")]
    private string $ownerId;

    #[MongoDB\Field(type: "string")]
    private string $status;

    public function getId(): ?string { return $this->id; }
    public function getLicensePlate(): string { return $this->licensePlate; }
    public function setLicensePlate(string $licensePlate) { $this->licensePlate = $licensePlate; }
    public function getBrand(): string { return $this->brand; }
    public function setBrand(string $brand) { $this->brand = $brand; }
    public function getModel(): string { return $this->model; }
    public function setModel(string $model) { $this->model = $model; }
    public function getOwnerId(): string { return $this->ownerId; }
    public function setOwnerId(string $ownerId) { $this->ownerId = $ownerId; }
    public function getStatus(): string { return $this->status; }
    public function setStatus(string $status) { $this->status = $status; }
}