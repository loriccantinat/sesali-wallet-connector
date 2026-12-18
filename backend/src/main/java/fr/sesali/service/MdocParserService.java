package fr.sesali.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.cbor.CBORFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
Service pour le décodage d'un vp_token au format mso_mdoc (Base64URL + CBOR ISO 18013-5)
On en extrait les attributs patient (claims) en clair pour les renvoyer au frontend.
*/
@Service
public class MdocParserService {

    private static final Logger log = LoggerFactory.getLogger(MdocParserService.class);
    private final ObjectMapper cborMapper = new ObjectMapper(new CBORFactory());

    @SuppressWarnings("unchecked") //permet de supprimer les warnings liés aux cast de Map et List 
    public Map<String, Object> extractClaims(Map<String, Object> verifierResponse) {
        Map<String, Object> claims = new LinkedHashMap<>();

        try {
            //on récupère le vp_token depuis la réponse du verifier
            Object vpTokenObj = verifierResponse.get("vp_token");
            //on vérifie que le vp_token est bien un Map (JSON) et on le cast
            if (!(vpTokenObj instanceof Map<?, ?> vpTokenMap)) {
                return claims;
            }

            //on récupère le token mso_mdoc depuis le vp_token (champ "query_0")
            Object queryObj = vpTokenMap.get("query_0");
            //on vérifie que le query_0 est bien une List et on le cast
            if (!(queryObj instanceof List<?> tokenList) || tokenList.isEmpty()) {
                return claims;
            }

            //on récupère le premier élément de la liste (le token mso_mdoc) et on le décode depuis Base64URL vers CBOR
            String base64UrlMdoc = String.valueOf(tokenList.get(0)); //on convertit l'objet en String
            byte[] cborBytes = Base64.getUrlDecoder().decode(base64UrlMdoc); //on décode le Base64URL en bytes CBOR

            Map<String, Object> deviceResponse = cborMapper.readValue(cborBytes, Map.class); //on décode le CBOR en Map<String, Object>
            List<Map<String, Object>> documents = (List<Map<String, Object>>) deviceResponse.get("documents"); //on récupère la liste des documents
            if (documents == null || documents.isEmpty()) {
                return claims;
            }

            //une fois le document récupéré, on accède à l'élément "issuerSigned" qui contient les claims
            Map<String, Object> issuerSigned = (Map<String, Object>) documents.get(0).get("issuerSigned");
            Map<String, List<Object>> nameSpaces = (Map<String, List<Object>>) issuerSigned.get("nameSpaces");

            if (nameSpaces == null) {
                return claims;
            }

            for (Map.Entry<String, List<Object>> entry : nameSpaces.entrySet()) {
                for (Object rawItem : entry.getValue()) {
                    //chaque IssuerSignedItem est encapsulé en byte[] (CBOR Tag 24)
                    if (rawItem instanceof byte[] itemBytes) {
                        Map<String, Object> item = cborMapper.readValue(itemBytes, Map.class);
                        String key = String.valueOf(item.get("elementIdentifier"));
                        Object value = item.get("elementValue");
                        claims.put(key, value);
                    } else if (rawItem instanceof Map<?, ?> itemMap) {
                        String key = String.valueOf(itemMap.get("elementIdentifier"));
                        Object value = itemMap.get("elementValue");
                        claims.put(key, value);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Erreur lors du décodage du vp_token mso_mdoc", e);
        }

        return claims;
    }
}
