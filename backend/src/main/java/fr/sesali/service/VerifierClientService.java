package fr.sesali.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;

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

    //initie une demande de présentation PID auprès de l'instance de Kereval (via le format DCQL)
    public Map<String, Object> initPresentationRequest() {
        String nonce = UUID.randomUUID().toString();

        Map<String, Object> requestBody = Map.of(
                "request_uri_method", "get",
                "nonce", nonce,
                "dcql_query", Map.of(
                        "credentials", List.of(
                                Map.of(
                                        "id", "query_0",
                                        "format", "mso_mdoc",
                                        "meta", Map.of("doctype_value", "eu.europa.ec.eudi.pid.1"),
                                        "claims", List.of(
                                                Map.of("path", List.of("eu.europa.ec.eudi.pid.1", "family_name"), "intent_to_retain", false),
                                                Map.of("path", List.of("eu.europa.ec.eudi.pid.1", "given_name"), "intent_to_retain", false),
                                                Map.of("path", List.of("eu.europa.ec.eudi.pid.1", "birth_date"), "intent_to_retain", false)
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
