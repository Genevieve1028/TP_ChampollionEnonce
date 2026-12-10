package champollion;

import java.util.Date;
import java.util.Objects;

public class Intervention {
    private final UE ue;
    private final TypeIntervention type;
    private final Date date;
    private final int heure;
    private final String salle;
    private final int duree;

    public Intervention(UE ue, TypeIntervention type, Date date, int heure, String salle, int duree) {
        this.ue = Objects.requireNonNull(ue, "L'UE est obligatoire");
        this.type = Objects.requireNonNull(type, "Le type d'intervention est obligatoire");
        this.date = new Date(Objects.requireNonNull(date, "La date est obligatoire").getTime());
        this.heure = heure;
        this.salle = Objects.requireNonNull(salle, "La salle est obligatoire");
        this.duree = duree;
    }

    public UE getUE() {
        return ue;
    }

    public TypeIntervention getType() {
        return type;
    }

    public Date getDate() {
        return new Date(date.getTime());
    }

    public int getHeure() {
        return heure;
    }

    public String getSalle() {
        return salle;
    }

    public int getDuree() {
        return duree;
    }
}
