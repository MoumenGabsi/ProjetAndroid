package com.example.projetandroid.util;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.util.GeoPoint;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Géolocalisation des villes et calcul d'itinéraire routier.
 * - Coordonnées : table des principales villes tunisiennes, sinon Geocoder Android.
 * - Itinéraire : service public OSRM (OpenStreetMap), sinon ligne droite.
 * Les méthodes réseau doivent être appelées hors du thread principal.
 */
public final class GeoService {
    private static final Map<String, GeoPoint> CITIES = new HashMap<>();

    static {
        CITIES.put("tunis", new GeoPoint(36.8065, 10.1815));
        CITIES.put("ariana", new GeoPoint(36.8625, 10.1956));
        CITIES.put("ben arous", new GeoPoint(36.7531, 10.2189));
        CITIES.put("manouba", new GeoPoint(36.8101, 10.0956));
        CITIES.put("la marsa", new GeoPoint(36.8782, 10.3247));
        CITIES.put("campus", new GeoPoint(36.8432, 10.1955)); // Campus El Manar
        CITIES.put("el manar", new GeoPoint(36.8432, 10.1955));
        CITIES.put("bizerte", new GeoPoint(37.2744, 9.8739));
        CITIES.put("nabeul", new GeoPoint(36.4561, 10.7376));
        CITIES.put("hammamet", new GeoPoint(36.4000, 10.6167));
        CITIES.put("zaghouan", new GeoPoint(36.4029, 10.1429));
        CITIES.put("beja", new GeoPoint(36.7256, 9.1817));
        CITIES.put("jendouba", new GeoPoint(36.5011, 8.7802));
        CITIES.put("le kef", new GeoPoint(36.1822, 8.7147));
        CITIES.put("siliana", new GeoPoint(36.0849, 9.3708));
        CITIES.put("sousse", new GeoPoint(35.8256, 10.6360));
        CITIES.put("monastir", new GeoPoint(35.7643, 10.8113));
        CITIES.put("mahdia", new GeoPoint(35.5047, 11.0622));
        CITIES.put("kairouan", new GeoPoint(35.6781, 10.0963));
        CITIES.put("kasserine", new GeoPoint(35.1676, 8.8365));
        CITIES.put("sidi bouzid", new GeoPoint(35.0382, 9.4849));
        CITIES.put("sfax", new GeoPoint(34.7406, 10.7603));
        CITIES.put("gafsa", new GeoPoint(34.4250, 8.7842));
        CITIES.put("tozeur", new GeoPoint(33.9197, 8.1335));
        CITIES.put("kebili", new GeoPoint(33.7044, 8.9690));
        CITIES.put("gabes", new GeoPoint(33.8815, 10.0982));
        CITIES.put("medenine", new GeoPoint(33.3549, 10.5055));
        CITIES.put("djerba", new GeoPoint(33.8076, 10.8451));
        CITIES.put("tataouine", new GeoPoint(32.9297, 10.4518));
    }

    /** Résultat d'itinéraire : tracé + distance (km) + durée (min). */
    public static class Route {
        public final List<GeoPoint> points;
        public final double km;
        public final double minutes;
        public final boolean road;

        Route(List<GeoPoint> points, double km, double minutes, boolean road) {
            this.points = points; this.km = km; this.minutes = minutes; this.road = road;
        }
    }

    private GeoService() { }

    private static String normalize(String s) {
        String n = Normalizer.normalize(s.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "");
    }

    /** Coordonnées d'une ville (null si introuvable). */
    @SuppressWarnings("deprecation")
    public static GeoPoint locate(Context c, String city) {
        GeoPoint p = CITIES.get(normalize(city));
        if (p != null) return p;
        try {
            if (Geocoder.isPresent()) {
                List<Address> res = new Geocoder(c, Locale.FRANCE).getFromLocationName(city + ", Tunisie", 1);
                if (res != null && !res.isEmpty()) {
                    return new GeoPoint(res.get(0).getLatitude(), res.get(0).getLongitude());
                }
            }
        } catch (Exception ignored) {
            // pas de réseau ou service indisponible
        }
        return null;
    }

    /** Itinéraire routier via OSRM ; en cas d'échec, ligne droite. */
    public static Route route(GeoPoint a, GeoPoint b) {
        try {
            URL url = new URL(String.format(Locale.US,
                    "https://router.project-osrm.org/route/v1/driving/%f,%f;%f,%f?overview=full&geometries=geojson",
                    a.getLongitude(), a.getLatitude(), b.getLongitude(), b.getLatitude()));
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setConnectTimeout(8000);
            con.setReadTimeout(8000);
            con.setRequestProperty("User-Agent", "CoVoitEtudiant-Android");
            StringBuilder sb = new StringBuilder();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
            } finally {
                con.disconnect();
            }
            JSONObject route = new JSONObject(sb.toString()).getJSONArray("routes").getJSONObject(0);
            JSONArray coords = route.getJSONObject("geometry").getJSONArray("coordinates");
            List<GeoPoint> pts = new ArrayList<>();
            for (int i = 0; i < coords.length(); i++) {
                JSONArray xy = coords.getJSONArray(i);
                pts.add(new GeoPoint(xy.getDouble(1), xy.getDouble(0)));
            }
            return new Route(pts, route.getDouble("distance") / 1000, route.getDouble("duration") / 60, true);
        } catch (Exception e) {
            List<GeoPoint> pts = new ArrayList<>();
            pts.add(a);
            pts.add(b);
            return new Route(pts, a.distanceToAsDouble(b) / 1000, 0, false);
        }
    }
}
