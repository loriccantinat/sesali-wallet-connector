package fr.sesali.controller;

import fr.sesali.service.SesaliClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

//expose les routes de l'API REST du portail sésali au frontend
@RestController
@RequestMapping("/api/sesali")
public class SesaliController {

    private final SesaliClientService sesaliClientService;

    public SesaliController(SesaliClientService sesaliClientService) {
        this.sesaliClientService = sesaliClientService;
    }

    //appel l'endpoint A
    @GetMapping("/auth/psc")
    public ResponseEntity<Boolean> validatePsc(@RequestHeader("Authorization") String pscToken) {
        return ResponseEntity.ok(sesaliClientService.validatePscToken(pscToken));
    }

    //appel l'endpoint B
    @GetMapping("/countries")
    public ResponseEntity<List> getCountries(@RequestHeader("Authorization") String sesaliToken) {
        return ResponseEntity.ok(sesaliClientService.getCountries(sesaliToken));
    }

    //appel l'endpoint C
    @GetMapping("/rpps/info")
    public ResponseEntity<Map<String, Object>> getRppsInfo(@RequestHeader("Authorization") String sesaliToken) {
        return ResponseEntity.ok(sesaliClientService.getRppsInfo(sesaliToken));
    }

    //appel l'endpoint D
    @GetMapping("/rpps/validate")
    public ResponseEntity<Boolean> validateRpps(@RequestHeader("Authorization") String sesaliToken) {
        return ResponseEntity.ok(sesaliClientService.validateRpps(sesaliToken));
    }

    //appel l'endpoint E
    @PostMapping("/patient/search")
    public ResponseEntity<Object> searchPatient(
            @RequestHeader("Authorization") String sesaliToken,
            @RequestHeader("X-RPPS") String rpps,
            @RequestBody Map<String, Object> patientTraits
    ) {
        return ResponseEntity.ok(sesaliClientService.searchPatient(sesaliToken, rpps, patientTraits));
    }

    //appel l'endpoint F
    @PostMapping("/document/{type}/{format}")
    public ResponseEntity<Object> searchDocument(
            @RequestHeader("Authorization") String sesaliToken,
            @RequestHeader("X-RPPS") String rpps,
            @PathVariable String type,
            @PathVariable String format,
            @RequestBody Map<String, Object> documentQuery
    ) {
        return ResponseEntity.ok(sesaliClientService.searchDocument(sesaliToken, rpps, type, format, documentQuery));
    }
}