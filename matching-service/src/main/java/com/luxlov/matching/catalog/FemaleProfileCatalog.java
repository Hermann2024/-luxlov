package com.luxlov.matching.catalog;

import com.luxlov.matching.dto.ProfileCard;
import com.luxlov.matching.geo.CityCoordinates;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Catalogue démo de profils féminins riches en photos (Unsplash).
 * Avant match : photosLocked=true → le front floute.
 * Après match : unlockPhotos(id) expose les visuels nets.
 */
@Component
public class FemaleProfileCatalog {

    private final List<ProfileCard> profiles = new ArrayList<>();
    private final ConcurrentMap<Long, Boolean> unlocked = new ConcurrentHashMap<>();

    public FemaleProfileCatalog() {
        seed();
    }

    public List<ProfileCard> allLocked() {
        List<ProfileCard> out = new ArrayList<>();
        for (ProfileCard src : profiles) {
            // Deck : toujours verrouillé à l'affichage (sauf si déjà matché dans la session)
            boolean locked = !Boolean.TRUE.equals(unlocked.get(src.getId()));
            out.add(copyForViewer(src, locked));
        }
        return out;
    }

    public Optional<ProfileCard> find(Long id) {
        return profiles.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public ProfileCard unlock(Long id) {
        unlocked.put(id, true);
        return find(id).map(p -> copyForViewer(p, false)).orElse(null);
    }

    private ProfileCard copyForViewer(ProfileCard src, boolean locked) {
        ProfileCard c = new ProfileCard();
        c.setId(src.getId());
        c.setFirstName(src.getFirstName());
        c.setLastName(src.getLastName());
        c.setDateOfBirth(src.getDateOfBirth());
        c.setGender(src.getGender());
        c.setCity(src.getCity());
        c.setCountry(src.getCountry());
        c.setBio(src.getBio());
        c.setOccupation(src.getOccupation());
        c.setInterests(new ArrayList<>(src.getInterests()));
        c.setVerified(src.isVerified());
        c.setOnline(src.isOnline());
        c.setDistanceKm(src.getDistanceKm());
        c.setLatitude(src.getLatitude());
        c.setLongitude(src.getLongitude());
        c.setPhotosLocked(locked);
        // Toujours envoyer des URLs haute qualité : le flou discrétion est CSS côté client.
        // (Les miniatures w=40 rendaient les photos illisibles / cassées.)
        c.setPhotos(new ArrayList<>(src.getPhotos()));
        c.setBlurredPhotos(new ArrayList<>(src.getBlurredPhotos()));
        c.setProfilePicture(src.getProfilePicture());
        return c;
    }

    /** Recalcule la distance réelle depuis la position du viewer. */
    public List<ProfileCard> allLockedNear(Double viewerLat, Double viewerLng) {
        List<ProfileCard> out = allLocked();
        if (viewerLat == null || viewerLng == null) {
            return out;
        }
        for (ProfileCard c : out) {
            if (c.getLatitude() != null && c.getLongitude() != null) {
                c.setDistanceKm(CityCoordinates.distanceKm(
                        viewerLat, viewerLng, c.getLatitude(), c.getLongitude()));
            } else {
                c.setDistanceKm(CityCoordinates.distanceKm(viewerLat, viewerLng, c.getCity()));
            }
        }
        out.sort((a, b) -> Integer.compare(a.getDistanceKm(), b.getDistanceKm()));
        return out;
    }

    private void seed() {
        add(201L, "Camille", "M.", "1996-04-12", "Paris", "Architecte",
                "Soirs discrets, cocktails bas, zéro lendemain trop long.",
                true, true, 3,
                interests("Art", "Voyage", "Vin", "Jazz"),
                photos(
                        "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&w=900&q=80"
                ));

        add(202L, "Léa", "R.", "1994-09-03", "Lyon", "Avocate",
                "Entre deux rendez-vous. Discrétion obligatoire.",
                true, false, 8,
                interests("Mode", "Café", "Cinéma", "Lecture"),
                photos(
                        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1502823403499-6ccfcf4fb453?auto=format&fit=crop&w=900&q=80"
                ));

        add(203L, "Inès", "B.", "1998-01-22", "Bordeaux", "Photographe",
                "Lumière douce, hôtels calmes, conversations franches.",
                false, true, 12,
                interests("Photographie", "Plage", "Danse", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1544005313-94ddf0286db2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80"
                ));

        add(204L, "Nora", "K.", "1992-07-18", "Nice", "Entrepreneure",
                "Je préfère un regard franc à dix messages vides.",
                true, true, 5,
                interests("Sport", "Business", "Théâtre"),
                photos(
                        "https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=900&q=80"
                ));

        add(205L, "Chloé", "D.", "1997-11-09", "Marseille", "Designer",
                "Curieuse, affamée de moments intenses et courts.",
                false, false, 15,
                interests("Design", "Musique", "Festivals", "Nature"),
                photos(
                        "https://images.unsplash.com/photo-1508214751196-bcfd4ca60f91?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&w=900&q=80"
                ));

        add(206L, "Sarah", "L.", "1995-03-28", "Nantes", "Médecin",
                "Horaires fous. Envies claires. Zéro réseau social croisé.",
                true, true, 7,
                interests("Sport", "Vin", "Voyage", "Cuisine"),
                photos(
                        "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1531123897727-8f129e1688ce?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80"
                ));

        add(207L, "Emma", "V.", "1999-06-14", "Toulouse", "Étudiante en art",
                "Peinture le jour, secrets la nuit.",
                false, true, 4,
                interests("Art", "Café", "Cinéma", "Mode"),
                photos(
                        "https://images.unsplash.com/photo-1524638431109-93d95c968f03?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1496360167021-56a66845d9c5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1548142813-c348350df52b?auto=format&fit=crop&w=900&q=80"
                ));

        add(208L, "Manon", "P.", "1993-12-01", "Lille", "Consultante",
                "Hotels, trains, regards. Discrétion totale.",
                true, false, 11,
                interests("Business", "Voyage", "Lecture", "Yoga"),
                photos(
                        "https://images.unsplash.com/photo-1548142813-c348350df52b?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1554151228-14d9def656e4?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=900&q=80"
                ));

        add(209L, "Juliette", "A.", "1991-08-20", "Strasbourg", "Journaliste",
                "Je connais trop de monde ici. Toi, tu restes anonyme.",
                true, true, 9,
                interests("Écriture", "Café", "Politique", "Cinéma"),
                photos(
                        "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1594744803329-e58b31de8bf5?auto=format&fit=crop&w=900&q=80"
                ));

        add(210L, "Clara", "N.", "1996-02-07", "Rennes", "Danseuse",
                "Corps libre, agenda fermé. Moments volés seulement.",
                false, true, 6,
                interests("Danse", "Musique", "Fitness", "Plage"),
                photos(
                        "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1469334031218-e382a71b716b?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=900&q=80"
                ));

        add(211L, "Anaïs", "T.", "1994-05-30", "Montpellier", "Pharmacienne",
                "Sérieuse en blouse. Moins en lingerie.",
                true, false, 14,
                interests("Science", "Vin", "Randonnée", "Cuisine"),
                photos(
                        "https://images.unsplash.com/photo-1593104547489-5cfb3839a3b5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1508214751196-bcfd4ca60f91?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1544005313-94ddf0286db2?auto=format&fit=crop&w=900&q=80"
                ));

        add(212L, "Louise", "G.", "1998-10-11", "Dijon", "Sommelier",
                "Cave privée, désir public discret.",
                true, true, 10,
                interests("Vin", "Gastronomie", "Voyage", "Art"),
                photos(
                        "https://images.unsplash.com/photo-1485893086445-ed75865251e0?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1496360167021-56a66845d9c5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524638431109-93d95c968f03?auto=format&fit=crop&w=900&q=80"
                ));

        add(213L, "Mia", "S.", "1997-04-02", "Paris", "Influenceuse (privée)",
                "Mon Instagram est fake. Ici, je suis vraie.",
                false, true, 2,
                interests("Mode", "Photo", "Nightlife", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=900&q=80"
                ));

        add(214L, "Élise", "C.", "1990-09-25", "Aix-en-Provence", "Professeure",
                "Journées sages. Soirs moins sages.",
                true, false, 18,
                interests("Littérature", "Théâtre", "Yoga", "Café"),
                photos(
                        "https://images.unsplash.com/photo-1573497019940-1cfe2dcefaa3?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1554151228-14d9def656e4?auto=format&fit=crop&w=900&q=80"
                ));

        add(215L, "Zoé", "H.", "1999-12-19", "Grenoble", "Ingénieure",
                "Algorithmes le jour, complicité la nuit.",
                false, true, 13,
                interests("Tech", "Ski", "Musique", "Science"),
                photos(
                        "https://images.unsplash.com/photo-1594744803329-e58b31de8bf5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1531123897727-8f129e1688ce?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1508214751196-bcfd4ca60f91?auto=format&fit=crop&w=900&q=80"
                ));

        add(216L, "Alice", "F.", "1995-07-08", "Rouen", "Architecte d'intérieur",
                "J'aime les belles pièces… et les mauvaises intentions.",
                true, true, 16,
                interests("Design", "Art", "Vin", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=900&q=80"
                ));

        add(217L, "Sofia", "M.", "1993-01-16", "Cannes", "Hôtesse de l'air",
                "Escales courtes. Plaisirs nets.",
                true, true, 20,
                interests("Voyage", "Mode", "Langues", "Plage"),
                photos(
                        "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1469334031218-e382a71b716b?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1544005313-94ddf0286db2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=900&q=80"
                ));

        add(218L, "Lina", "W.", "1996-08-04", "Paris", "Psychologue",
                "J'écoute tout le monde… sauf mon mari ce soir.",
                false, false, 3,
                interests("Psychologie", "Yoga", "Lecture", "Café"),
                photos(
                        "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1551836022-d5d88e9218df?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=900&q=80"
                ));

        add(219L, "Margot", "E.", "1994-11-02", "Paris", "Galerieiste",
                "Vernissages publics, rendez-vous privés.",
                true, true, 4,
                interests("Art", "Vin", "Mode", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1496360167021-56a66845d9c5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&w=900&q=80"
                ));

        add(220L, "Iris", "J.", "1997-03-15", "Lyon", "Styliste",
                "Je habille les autres. Toi, tu me déshabilles du regard.",
                true, false, 9,
                interests("Mode", "Photo", "Café", "Danse"),
                photos(
                        "https://images.unsplash.com/photo-1469334031218-e382a71b716b?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80"
                ));

        add(221L, "Amina", "B.", "1992-06-21", "Marseille", "Avocate d'affaires",
                "Contrats le jour. Clauses secrètes le soir.",
                true, true, 11,
                interests("Business", "Voyage", "Fitness", "Vin"),
                photos(
                        "https://images.unsplash.com/photo-1573497019940-1cfe2dcefaa3?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1594744803329-e58b31de8bf5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1551836022-d5d88e9218df?auto=format&fit=crop&w=900&q=80"
                ));

        add(222L, "Pauline", "R.", "1998-09-08", "Nantes", "Infirmière",
                "Je soigne tout le monde… sauf mon envie de toi.",
                false, true, 7,
                interests("Santé", "Plage", "Cinéma", "Cuisine"),
                photos(
                        "https://images.unsplash.com/photo-1544005313-94ddf0286db2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1508214751196-bcfd4ca60f91?auto=format&fit=crop&w=900&q=80"
                ));

        add(223L, "Héloïse", "V.", "1991-02-14", "Bordeaux", "Vigneronne",
                "Notes de fruits rouges… et de secrets.",
                true, false, 15,
                interests("Vin", "Nature", "Gastronomie", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1485893086445-ed75865251e0?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1554151228-14d9def656e4?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1548142813-c348350df52b?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=900&q=80"
                ));

        add(224L, "Yasmine", "K.", "1995-12-03", "Nice", "Danseuse contemporaine",
                "Sur scène je suis lumière. Hors scène, ombre.",
                false, true, 6,
                interests("Danse", "Musique", "Art", "Fitness"),
                photos(
                        "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?auto=format&fit=crop&w=900&q=80"
                ));

        add(225L, "Capucine", "L.", "1999-05-27", "Toulouse", "Étudiante en médecine",
                "Révisions le jour. Tentations la nuit.",
                false, true, 8,
                interests("Science", "Café", "Lecture", "Yoga"),
                photos(
                        "https://images.unsplash.com/photo-1531123897727-8f129e1688ce?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524638431109-93d95c968f03?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1502823403499-6ccfcf4fb453?auto=format&fit=crop&w=900&q=80"
                ));

        add(226L, "Diane", "O.", "1993-08-19", "Lille", "Journaliste mode",
                "Je raconte les vies des autres. La mienne reste offline.",
                true, false, 12,
                interests("Mode", "Écriture", "Voyage", "Nightlife"),
                photos(
                        "https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&w=900&q=80"
                ));

        add(227L, "Noémie", "S.", "1996-01-09", "Rennes", "Architecte",
                "Plans impeccables. Envies moins sages.",
                true, true, 10,
                interests("Architecture", "Art", "Café", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1593104547489-5cfb3839a3b5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1573497019940-1cfe2dcefaa3?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1544005313-94ddf0286db2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=900&q=80"
                ));

        add(228L, "Tess", "M.", "1994-04-30", "Paris", "Productrice musique",
                "Beats lourds, rendez-vous légers.",
                false, true, 2,
                interests("Musique", "Festivals", "Nightlife", "Mode"),
                photos(
                        "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1469334031218-e382a71b716b?auto=format&fit=crop&w=900&q=80"
                ));

        add(229L, "Océane", "P.", "1997-07-12", "La Rochelle", "Skipper",
                "Mer le jour. Toi, si tu sais rester discret.",
                true, false, 22,
                interests("Voile", "Plage", "Sport", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1508214751196-bcfd4ca60f91?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1496360167021-56a66845d9c5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80"
                ));

        add(230L, "Jade", "T.", "1990-10-05", "Paris", "Dermatologue",
                "Peau douce. Règles claires. Zéro trace.",
                true, true, 5,
                interests("Science", "Spa", "Yoga", "Vin"),
                photos(
                        "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1554151228-14d9def656e4?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=900&q=80"
                ));

        add(231L, "Victoire", "A.", "1995-01-18", "Paris", "Avocate fiscaliste",
                "Contrats le jour. Désirs hors dossier le soir.",
                true, true, 4,
                interests("Business", "Vin", "Mode", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1607746882045-444222591f0f?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1573497019236-17f669ba4832?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1589156280159-27698a70f29e?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1554727242-741c14fa561c?auto=format&fit=crop&w=900&q=80"
                ));

        add(232L, "Romane", "B.", "1998-03-22", "Lyon", "Styliste freelance",
                "Je crée des looks. Toi, tu crées l’envie.",
                false, true, 9,
                interests("Mode", "Photo", "Café", "Nightlife"),
                photos(
                        "https://images.unsplash.com/photo-1616683693504-3ea7e9ad6fec?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1604004555489-723a93d6ce74?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1469334031218-e382a71b716b?auto=format&fit=crop&w=900&q=80"
                ));

        add(233L, "Agathe", "C.", "1993-06-07", "Bordeaux", "Œnologue",
                "Dégustations discrètes. Notes… confidentielles.",
                true, false, 14,
                interests("Vin", "Gastronomie", "Art", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1546961329-78bef0414d7c?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1485893086445-ed75865251e0?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1554151228-14d9def656e4?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=900&q=80"
                ));

        add(234L, "Salomé", "D.", "1996-09-14", "Nice", "Coach fitness",
                "Corps sculpté. Agenda verrouillé. Moments volés.",
                true, true, 6,
                interests("Fitness", "Plage", "Nutrition", "Yoga"),
                photos(
                        "https://images.unsplash.com/photo-1524250502761-1ac6f2e30d43?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1506863530036-1efeddceb993?auto=format&fit=crop&w=900&q=80"
                ));

        add(235L, "Maëlle", "E.", "1999-02-28", "Nantes", "Étudiante en droit",
                "Amphis le jour. Hôtels calmes la nuit.",
                false, true, 11,
                interests("Droit", "Café", "Lecture", "Cinéma"),
                photos(
                        "https://images.unsplash.com/photo-1492106087820-71f1a125d4c4?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1531123897727-8f129e1688ce?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524638431109-93d95c968f03?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1502823403499-6ccfcf4fb453?auto=format&fit=crop&w=900&q=80"
                ));

        add(236L, "Clothilde", "F.", "1991-11-03", "Strasbourg", "Conservatrice musée",
                "Œuvres publiques. Passions privées.",
                true, false, 17,
                interests("Art", "Histoire", "Vin", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1479936343636-73cdc5aae0c3?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=900&q=80"
                ));

        add(237L, "Inaya", "G.", "1994-04-19", "Marseille", "Pharmacienne",
                "Ordonnances strictes. Envies moins protocolaires.",
                true, true, 8,
                interests("Santé", "Yoga", "Cuisine", "Plage"),
                photos(
                        "https://images.unsplash.com/photo-1567532939604-b6b5b0db2604?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1544005313-94ddf0286db2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1508214751196-bcfd4ca60f91?auto=format&fit=crop&w=900&q=80"
                ));

        add(238L, "Flavie", "H.", "1997-08-11", "Toulouse", "Pilote de ligne",
                "Cockpit le jour. Escales… intimes.",
                true, true, 19,
                interests("Aviation", "Voyage", "Sport", "Langues"),
                photos(
                        "https://images.unsplash.com/photo-1614283233556-f35b0c801cca?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=900&q=80"
                ));

        add(239L, "Apolline", "I.", "1992-12-26", "Lille", "Architecte",
                "Lignes nettes. Intentions floues… volontairement.",
                false, false, 13,
                interests("Architecture", "Design", "Café", "Art"),
                photos(
                        "https://images.unsplash.com/photo-1475823678248-624fc6f2354f?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1593104547489-5cfb3839a3b5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1573497019940-1cfe2dcefaa3?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1548142813-c348350df52b?auto=format&fit=crop&w=900&q=80"
                ));

        add(240L, "Naëlle", "J.", "1998-05-06", "Rennes", "Danseuse classique",
                "Sur pointe le jour. Hors scène, sans filtre.",
                false, true, 7,
                interests("Danse", "Musique", "Fitness", "Théâtre"),
                photos(
                        "https://images.unsplash.com/photo-1464863979621-258859e62245?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?auto=format&fit=crop&w=900&q=80"
                ));

        add(241L, "Cassandre", "K.", "1990-07-30", "Paris", "Éditrice",
                "Je corrige les histoires des autres. La mienne reste offline.",
                true, true, 3,
                interests("Littérature", "Café", "Cinéma", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1450297350677-623de575f31c?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1554151228-14d9def656e4?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1496360167021-56a66845d9c5?auto=format&fit=crop&w=900&q=80"
                ));

        add(242L, "Léna", "L.", "1995-10-21", "Montpellier", "Kinésithérapeute",
                "Je détends les muscles. Toi, tu tends l’atmosphère.",
                true, false, 10,
                interests("Sport", "Santé", "Nature", "Yoga"),
                photos(
                        "https://images.unsplash.com/photo-1525134479668-1bee5e7f0c7a?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1508214751196-bcfd4ca60f91?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524250502761-1ac6f2e30d43?auto=format&fit=crop&w=900&q=80"
                ));

        add(243L, "Solène", "M.", "1993-01-09", "Cannes", "Relations presse",
                "Je vends des images. La mienne reste floutée.",
                true, true, 15,
                interests("Médias", "Mode", "Nightlife", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1489424731084-a5d8b21aab78?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80"
                ));

        add(244L, "Élodie", "N.", "1996-06-15", "Dijon", "Chef pâtissière",
                "Sucré en vitrine. Salé en privé.",
                false, true, 12,
                interests("Cuisine", "Vin", "Art", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1619895862022-09114b46fad2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1548142813-c348350df52b?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1485893086445-ed75865251e0?auto=format&fit=crop&w=900&q=80"
                ));

        add(245L, "Thaïs", "O.", "1999-09-02", "Grenoble", "Étudiante en psychologie",
                "J’analyse tout… sauf mon prochain rendez-vous.",
                false, true, 16,
                interests("Psycho", "Café", "Randonnée", "Lecture"),
                photos(
                        "https://images.unsplash.com/photo-1598550871331-59587e940022?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524638431109-93d95c968f03?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1502823403499-6ccfcf4fb453?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=900&q=80"
                ));

        add(246L, "Bérénice", "P.", "1991-03-27", "Aix-en-Provence", "Galerieiste",
                "Vernissages publics. Toasts… privés.",
                true, false, 18,
                interests("Art", "Vin", "Mode", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1552693551-cf0470a4d7f9?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1496360167021-56a66845d9c5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&w=900&q=80"
                ));

        add(247L, "Mélissa", "Q.", "1994-08-08", "Rouen", "Infirmière anesthésiste",
                "Je endors les autres. Toi, tu me réveilles.",
                true, true, 9,
                interests("Santé", "Sport", "Cinéma", "Cuisine"),
                photos(
                        "https://images.unsplash.com/photo-1544717297-fa95b6ee9643?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1544005313-94ddf0286db2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1531123897727-8f129e1688ce?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1589156280159-27698a70f29e?auto=format&fit=crop&w=900&q=80"
                ));

        add(248L, "Oriane", "R.", "1997-12-14", "Paris", "Compositrice",
                "Partitions le jour. Harmonies secrètes la nuit.",
                false, true, 2,
                interests("Musique", "Jazz", "Vin", "Art"),
                photos(
                        "https://images.unsplash.com/photo-1560365163-3e8d0e927764?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=900&q=80"
                ));

        add(249L, "Garance", "S.", "1992-05-01", "Lyon", "Consultante luxe",
                "Briefings chics. Après… hors brief.",
                true, true, 8,
                interests("Luxe", "Mode", "Voyage", "Business"),
                photos(
                        "https://images.unsplash.com/photo-1557053910-d9eadeed1c58?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1469334031218-e382a71b716b?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1607746882045-444222591f0f?auto=format&fit=crop&w=900&q=80"
                ));

        add(250L, "Prune", "T.", "1998-02-17", "Bordeaux", "Photographe mode",
                "Je capture les autres. Personne ne me capture.",
                false, false, 11,
                interests("Photo", "Mode", "Voyage", "Art"),
                photos(
                        "https://images.unsplash.com/photo-1588516903720-8ceb67f9ef84?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=900&q=80"
                ));

        add(251L, "Alix", "U.", "1995-07-24", "Nice", "Hôtesse VIP",
                "Je sers le champagne. Toi, tu restes discret.",
                true, true, 5,
                interests("Luxe", "Voyage", "Langues", "Nightlife"),
                photos(
                        "https://images.unsplash.com/photo-1604004555489-723a93d6ce74?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1616683693504-3ea7e9ad6fec?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1544005313-94ddf0286db2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=900&q=80"
                ));

        add(252L, "Justine", "V.", "1993-10-12", "Nantes", "Avocate pénaliste",
                "Plaidoiries le jour. Aveux… ailleurs.",
                true, false, 14,
                interests("Droit", "Café", "Fitness", "Lecture"),
                photos(
                        "https://images.unsplash.com/photo-1573497019236-17f669ba4832?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1551836022-d5d88e9218df?auto=format&fit=crop&w=900&q=80"
                ));

        add(253L, "Céleste", "W.", "1996-04-05", "Toulouse", "Astrophysicienne",
                "Étoiles le jour. Attraction la nuit.",
                false, true, 20,
                interests("Science", "Tech", "Musique", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1594744803329-e58b31de8bf5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1531123897727-8f129e1688ce?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1508214751196-bcfd4ca60f91?auto=format&fit=crop&w=900&q=80"
                ));

        add(254L, "Faustine", "X.", "1991-09-29", "Lille", "Directrice artistique",
                "Moodboards publics. Moods privés.",
                true, true, 7,
                interests("Design", "Art", "Mode", "Nightlife"),
                photos(
                        "https://images.unsplash.com/photo-1554727242-741c14fa561c?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1487412720507-e7ab37603c6f?auto=format&fit=crop&w=900&q=80"
                ));

        add(255L, "Lila", "Y.", "1998-11-16", "Marseille", "Yacht stewardess",
                "Mer le jour. Cabines… si tu sais te taire.",
                false, true, 21,
                interests("Voile", "Plage", "Voyage", "Langues"),
                photos(
                        "https://images.unsplash.com/photo-1506863530036-1efeddceb993?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1524250502761-1ac6f2e30d43?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1496360167021-56a66845d9c5?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?auto=format&fit=crop&w=900&q=80"
                ));

        add(256L, "Roxane", "Z.", "1994-02-03", "Paris", "Psychanalyste",
                "Divan le jour. Désirs hors cadre le soir.",
                true, false, 4,
                interests("Psycho", "Vin", "Lecture", "Art"),
                photos(
                        "https://images.unsplash.com/photo-1567532939604-b6b5b0db2604?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1554151228-14d9def656e4?auto=format&fit=crop&w=900&q=80"
                ));

        add(257L, "Nina", "A.", "1997-06-20", "Strasbourg", "Violoniste",
                "Concerts publics. Encores… privés.",
                false, true, 12,
                interests("Musique", "Classique", "Café", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1479936343636-73cdc5aae0c3?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1546961329-78bef0414d7c?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1492106087820-71f1a125d4c4?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1548142813-c348350df52b?auto=format&fit=crop&w=900&q=80"
                ));

        add(258L, "Adèle", "B.", "1990-12-08", "Rennes", "Médecin urgentiste",
                "Urgences le jour. Calme… avec toi.",
                true, true, 10,
                interests("Santé", "Sport", "Vin", "Voyage"),
                photos(
                        "https://images.unsplash.com/photo-1614283233556-f35b0c801cca?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1573497019940-1cfe2dcefaa3?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1593104547489-5cfb3839a3b5?auto=format&fit=crop&w=900&q=80"
                ));

        add(259L, "Léonie", "C.", "1999-01-25", "Grenoble", "Snowboardeuse pro",
                "Pistes le jour. Après-ski… confidentiel.",
                false, true, 23,
                interests("Ski", "Sport", "Nature", "Festivals"),
                photos(
                        "https://images.unsplash.com/photo-1475823678248-624fc6f2354f?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1525134479668-1bee5e7f0c7a?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1450297350677-623de575f31c?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1489424731084-a5d8b21aab78?auto=format&fit=crop&w=900&q=80"
                ));

        add(260L, "Valentine", "D.", "1992-08-16", "Paris", "Directrice d'hôtel palace",
                "Suites pour les clients. Suites… pour nous.",
                true, true, 3,
                interests("Luxe", "Voyage", "Vin", "Business"),
                photos(
                        "https://images.unsplash.com/photo-1619895862022-09114b46fad2?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1557053910-d9eadeed1c58?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1588516903720-8ceb67f9ef84?auto=format&fit=crop&w=900&q=80",
                        "https://images.unsplash.com/photo-1607746882045-444222591f0f?auto=format&fit=crop&w=900&q=80"
                ));
    }

    private void add(Long id, String first, String last, String dob, String city, String job,
                     String bio, boolean verified, boolean online, int km,
                     List<String> interests, List<String> photos) {
        ProfileCard p = new ProfileCard();
        p.setId(id);
        p.setFirstName(first);
        p.setLastName(last);
        p.setDateOfBirth(dob);
        p.setCity(city);
        p.setOccupation(job);
        p.setBio(bio);
        p.setVerified(verified);
        // Faux profils toujours « en ligne » pour l’ambiance live
        p.setOnline(true);
        p.setInterests(interests);
        p.setPhotos(photos);
        p.setProfilePicture(photos.get(0));
        CityCoordinates.LatLng coords = CityCoordinates.of(city);
        p.setLatitude(coords.lat());
        p.setLongitude(coords.lng());
        // Distance par défaut depuis Paris (sera recalculée avec la géoloc du viewer)
        p.setDistanceKm(CityCoordinates.distanceKm(48.8566, 2.3522, coords.lat(), coords.lng()));
        if (p.getDistanceKm() < 1) {
            p.setDistanceKm(Math.max(1, km));
        }
        // Preview un peu plus léger (toujours correcte à l’affichage)
        List<String> blurred = new ArrayList<>();
        for (String url : photos) {
            blurred.add(url.replace("w=900&q=80", "w=640&q=70"));
        }
        p.setBlurredPhotos(blurred);
        p.setPhotosLocked(true);
        profiles.add(p);
    }

    private static List<String> interests(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    private static List<String> photos(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }
}
