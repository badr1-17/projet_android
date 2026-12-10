/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : ApiTauxDeChange.java
 * Description : Consommation d'une API REST (taux de change) et lecture de la réponse JSON
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.network;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API gratuite, sans clé : https://open.er-api.com/v6/latest/MAD
 * Réponse (extrait) : { "result": "success", "base_code": "MAD", "rates": { "EUR": 0.092, "USD": 0.1, ... } }
 *
 * ATTENTION : ces méthodes font un accès réseau, elles doivent être appelées dans un thread secondaire.
 */
public final class ApiTauxDeChange {

    private static final String URL_API = "https://open.er-api.com/v6/latest/";

    private ApiTauxDeChange() { }

    /** Appel GET de l'API et retour du texte JSON. */
    public static String telechargerJson(String deviseBase) throws IOException {
        URL url = new URL(URL_API + deviseBase);
        HttpURLConnection connexion = (HttpURLConnection) url.openConnection();
        connexion.setRequestMethod("GET");
        connexion.setConnectTimeout(10000);
        connexion.setReadTimeout(10000);
        try {
            int code = connexion.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("Code HTTP " + code);
            }
            BufferedReader lecteur = new BufferedReader(new InputStreamReader(connexion.getInputStream(), "UTF-8"));
            StringBuilder json = new StringBuilder();
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                json.append(ligne);
            }
            lecteur.close();
            return json.toString();
        } finally {
            connexion.disconnect();
        }
    }

    /** Extrait du JSON les taux des devises demandées. */
    public static Map<String, Double> lireTaux(String json, String[] devises) throws JSONException {
        JSONObject racine = new JSONObject(json);
        if (!"success".equals(racine.optString("result"))) {
            throw new JSONException("Réponse invalide de l'API");
        }
        JSONObject rates = racine.getJSONObject("rates");
        Map<String, Double> taux = new LinkedHashMap<>();
        for (String devise : devises) {
            if (rates.has(devise)) {
                taux.put(devise, rates.getDouble(devise));
            }
        }
        return taux;
    }
}
