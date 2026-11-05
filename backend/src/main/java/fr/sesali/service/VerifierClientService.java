package fr.sesali.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

//ce service permet la communication avec l'instance de Kereval pour 
//initier une demande de présentation PID et récupérer le statut de la transaction.
@Service
public class VerifierClientService {

    private final RestClient restClient;

    public VerifierClientService(@Value("${verifier.backend.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    //initie une demande de présentation PID auprès de l'instance de Kereval
    public Map<String, Object> initPresentationRequest() {
        Map<String, Object> requestBody = Map.of(
                "type", "vp_token",
                "presentation_definition", Map.of(
                        "id", "pid-presentation-request",
                        "input_descriptors", List.of(
                                Map.of(
                                        "id", "eu.europa.ec.eudi.pid.1",
                                        "format", Map.of("mso_mdoc", Map.of("alg", List.of("ES256"))),
                                        "constraints", Map.of(
                                                "fields", List.of(
                                                        Map.of("path", List.of("$.eu.europa.ec.eudi.pid.1.family_name")), //nom
                                                        Map.of("path", List.of("$.eu.europa.ec.eudi.pid.1.given_name")), //prénom
                                                        Map.of("path", List.of("$.eu.europa.ec.eudi.pid.1.birth_date")) //date de naissance
                                                )
                                        )
                                )
                        )
                )
        );

        return restClient.post()
                .uri("/ui/presentations")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(Map.class);
    }

    //on récupère le statut et les données de la transaction
    public Map<String, Object> getPresentationStatus(String transactionId) {
        return restClient.get()
                .uri("/ui/presentations/{transactionId}", transactionId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(Map.class);
    }
}
