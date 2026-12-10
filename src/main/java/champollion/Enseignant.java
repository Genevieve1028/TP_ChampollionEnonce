package champollion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    private static final int SEUIL_SOUS_SERVICE = 192;

    private final Map<UE, ServicePrevu> servicesPrevus = new HashMap<>();
    private final List<Intervention> interventions = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double heures = 0;
        for (ServicePrevu service : servicesPrevus.values()) {
            heures += heuresEquivalentTD(service);
        }
        return (int) Math.round(heures);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu service = servicesPrevus.get(ue);
        if (service == null) {
            return 0;
        }
        return (int) Math.round(heuresEquivalentTD(service));
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        Objects.requireNonNull(ue, "L'UE est obligatoire");
        ServicePrevu precedent = servicesPrevus.get(ue);
        if (precedent == null) {
            servicesPrevus.put(ue, new ServicePrevu(volumeCM, volumeTD, volumeTP));
        } else {
            servicesPrevus.put(ue, new ServicePrevu(
                    precedent.getVolumeCM() + volumeCM,
                    precedent.getVolumeTD() + volumeTD,
                    precedent.getVolumeTP() + volumeTP));
        }
    }

    /**
     * Ajoute une intervention planifiée si elle reste dans le volume prévu.
     *
     * @param intervention l'intervention à ajouter
     * @throws IllegalArgumentException si l'intervention dépasse le volume prévu
     */
    public void ajouteIntervention(Intervention intervention) {
        Objects.requireNonNull(intervention, "L'intervention est obligatoire");
        if (intervention.getDuree() > resteAPlanifier(intervention.getUE(), intervention.getType())) {
            throw new IllegalArgumentException("Le volume prévu pour cette intervention est dépassé");
        }
        interventions.add(intervention);
    }

    /**
     * Calcule le nombre d'heures encore disponibles pour une UE et un type.
     *
     * @param ue l'UE concernée
     * @param type le type d'intervention
     * @return la différence entre le volume prévu et les interventions planifiées
     */
    public int resteAPlanifier(UE ue, TypeIntervention type) {
        ServicePrevu service = servicesPrevus.get(ue);
        int volumePrevu = service == null ? 0 : service.getVolume(type);
        int volumePlanifie = 0;
        for (Intervention intervention : interventions) {
            if (intervention.getUE().equals(ue) && intervention.getType() == type) {
                volumePlanifie += intervention.getDuree();
            }
        }
        return volumePrevu - volumePlanifie;
    }

    /**
     * Indique si cet enseignant est en sous-service.
     *
     * @return {@code true} si le service prévu est inférieur à 192 heures équivalent TD
     */
    public boolean sousService() {
        return heuresPrevues() < SEUIL_SOUS_SERVICE;
    }

    private double heuresEquivalentTD(ServicePrevu service) {
        return service.getVolumeCM() * 1.5
                + service.getVolumeTD()
                + service.getVolumeTP() * 0.75;
    }

}
