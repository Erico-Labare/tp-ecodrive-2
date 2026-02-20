<?php
namespace App\Controller;

use App\Document\Feedback;
use Doctrine\ODM\MongoDB\DocumentManagerInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Annotation\Route;

#[Route('/feedback')]
class FeedbackController extends AbstractController
{
    #[Route('/', name: 'feedback_form', methods: ['GET', 'POST'])]
    public function form(DocumentManagerInterface $dm, Request $request): Response
    {
        $feedback = new Feedback();

        if ($request->isMethod('POST')) {
            $feedback->setVehicleId($request->request->get('vehicleId'));
            $feedback->setMessage($request->request->get('message'));

            $dm->persist($feedback);
            $dm->flush();

            // redirige vers dashboard
            return $this->redirectToRoute('dashboard');
        }

        return $this->render('feedback/form.html.twig');
    }
}