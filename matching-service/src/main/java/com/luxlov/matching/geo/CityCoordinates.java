package com.luxlov.matching.geo;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Coordonnées approximatives des villes FR du catalogue Veloura. */
public final class CityCoordinates {

    public record LatLng(double lat, double lng) {}

    private static final Map<String, LatLng> CITIES = new HashMap<>();

    static {
        put("Paris", 48.8566, 2.3522);
        put("Lyon", 45.7640, 4.8357);
        put("Marseille", 43.2965, 5.3698);
        put("Bordeaux", 44.8378, -0.5792);
        put("Nice", 43.7102, 7.2620);
        put("Nantes", 47.2184, -1.5536);
        put("Toulouse", 43.6047, 1.4442);
        put("Lille", 50.6292, 3.0573);
        put("Strasbourg", 48.5734, 7.7521);
        put("Rennes", 48.1173, -1.6778);
        put("Montpellier", 43.6108, 3.8767);
        put("Dijon", 47.3220, 5.0415);
        put("Grenoble", 45.1885, 5.7245);
        put("Rouen", 49.4431, 1.0993);
        put("Cannes", 43.5528, 7.0174);
        put("Aix-en-Provence", 43.5297, 5.4474);
        put("La Rochelle", 46.1603, -1.1511);
    }

    private CityCoordinates() {}

    private static void put(String city, double lat, double lng) {
        CITIES.put(normalize(city), new LatLng(lat, lng));
    }

    public static LatLng of(String city) {
        if (city == null || city.isBlank()) {
            return CITIES.get("paris");
        }
        LatLng exact = CITIES.get(normalize(city));
        if (exact != null) {
            return exact;
        }
        return CITIES.get("paris");
    }

    public static int distanceKm(double lat1, double lng1, double lat2, double lng2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.max(1, (int) Math.round(R * c));
    }

    public static int distanceKm(double userLat, double userLng, String city) {
        LatLng c = of(city);
        return distanceKm(userLat, userLng, c.lat(), c.lng());
    }

    private static String normalize(String city) {
        return city.trim().toLowerCase(Locale.ROOT)
                .replace('é', 'e').replace('è', 'e').replace('ê', 'e')
                .replace('à', 'a').replace('â', 'a')
                .replace('ô', 'o').replace('î', 'i').replace('ï', 'i')
                .replace('ç', 'c').replace('ù', 'u').replace('ü', 'u');
    }
}
