package fr.sesali.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

//client HTTP pour échanger avec l'API du portail sésali
@Service
public class SesaliClientService {

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_MAP_TYPE = new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    public SesaliClientService(@Value("${sesali.backend.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    //ENDPOINT A : validation du jeton PSC + récupération du jeton de session SESALI
    public Boolean validatePscToken(String pscAccessToken) {
        return restClient.get()
                .uri("/valide/psc")
                //à verifier l'emplacement du token : pas sur qu'il faille le mettre dans le header Authorization
                .header("Authorization", formatBearer(pscAccessToken)) 
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(Boolean.class);
    }

    //ENDPOINT B : liste les pays disponibles et les traits d'identité associés
    public List<Map<String, Object>> getCountries(String sesaliToken) {
        return restClient.get()
                .uri("/countries")
                .header("Authorization", formatBearer(sesaliToken))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(LIST_MAP_TYPE);
    }

    //ENDPOINT C : récupère les situations d'exercice du praticien (RPPS)
    public Map<String, Object> getRppsInfo(String sesaliToken) {
        return restClient.get()
                .uri("/info/rpps")
                .header("Authorization", formatBearer(sesaliToken))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(MAP_TYPE);
    }

    //ENDPOINT D : valide la situation d'exercice du praticien (RPPS) 
    public Boolean validateRpps(String sesaliToken) {
        return restClient.get()
                .uri("/validate/rpps")
                .header("Authorization", formatBearer(sesaliToken))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(Boolean.class);
    }

    //ENDPOINT E : recherche un patient à partir des ses identifiants (venant de wallet)
    public Map<String, Object> searchPatient(String sesaliToken, String rpps, Map<String, Object> patientTraits) {
        return restClient.post()
                .uri("/search/patient")
                .header("Authorization", formatBearer(sesaliToken))
                .header("X-RPPS", rpps)
                .contentType(MediaType.APPLICATION_JSON)
                .body(patientTraits)
                .retrieve()
                .body(MAP_TYPE);
    }

    //ENDPOINT F : récupération des documents médicaux
    public Map<String, Object> searchDocument(
            String sesaliToken,
            String rpps,
            String type,
            String format,
            Map<String, Object> documentQuery
    ) {
        return restClient.post()
                .uri("/search/document/{type}/{format}", type, format)
                .header("Authorization", formatBearer(sesaliToken))
                .header("X-RPPS", rpps)
                .contentType(MediaType.APPLICATION_JSON)
                .body(documentQuery)
                .retrieve()
                .body(MAP_TYPE);
    }

    //méthode pour  formater le token d'accès PSC ou SESALI en ajoutant le préfixe "Bearer " si nécessaire
    private String formatBearer(String token) {
        if (token == null || token.isBlank()) {
            return "";
        }
        return token.startsWith("Bearer ") ? token : "Bearer " + token;
    }
}