<?php
namespace App\Controller;

use App\Document\Vehicle;
use Doctrine\ODM\MongoDB\DocumentManagerInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Annotation\Route;

class DashboardController extends AbstractController
{
    #[Route('/', name: 'dashboard')]
    public function index(DocumentManagerInterface $dm): Response
    {
        // Récupération de tous les véhicules
        $vehicles = $dm->getRepository(Vehicle::class)->findAll();

        // Calcul de la distance "propre" totale
        $totalKmClean = 0;
        foreach ($vehicles as $v) {
            // On suppose que $v->getDistanceClean() existe
            $totalKmClean += $v->getDistanceClean() ?? 0;
        }

        return $this->render('dashboard/index.html.twig', [
            'vehicles' => $vehicles,
            'totalKmClean' => $totalKmClean
        ]);
    }
}
