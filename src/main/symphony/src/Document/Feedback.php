<?php
namespace App\Document;

use Doctrine\ODM\MongoDB\Mapping\Annotations as MongoDB;

#[MongoDB\Document(collection: "feedback")]
class Feedback
{
    #[MongoDB\Id]
    private string $id;

    #[MongoDB\Field(type: "string")]
    private string $vehicleId;

    #[MongoDB\Field(type: "string")]
    private string $message;

    public function getId(): string { return $this->id; }
    public function getVehicleId(): string { return $this->vehicleId; }
    public function setVehicleId(string $vehicleId): void { $this->vehicleId = $vehicleId; }
    public function getMessage(): string { return $this->message; }
    public function setMessage(string $message): void { $this->message = $message; }
}