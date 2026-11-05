package fr.sesali.controller;

import fr.sesali.service.VerifierClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

//c'est le controller : il expose les différentes routes de notre API REST
@RestController
@RequestMapping("/api/wallet")
public class WalletPresentationController {

    private final VerifierClientService verifierClientService;

    public WalletPresentationController(VerifierClientService verifierClientService) {
        this.verifierClientService = verifierClientService;
    }

    //expose la route POST /api/wallet/init pour initier une demande de présentation PID
    @PostMapping("/init")
    public ResponseEntity<?> initPresentation() {
        Map<String, Object> response = verifierClientService.initPresentationRequest();
        return ResponseEntity.ok(response);
    }

    //expose la route GET /api/wallet/status/{transactionId} pour récupérer le statut et les données de la transaction
    @GetMapping("/status/{transactionId}")
    public ResponseEntity<?> checkStatus(@PathVariable("transactionId") String transactionId) {
        Map<String, Object> response = verifierClientService.getPresentationStatus(transactionId);
        return ResponseEntity.ok(response);
    }
}