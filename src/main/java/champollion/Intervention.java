package champollion;

import java.util.Date;

/**
 * Une séance planifiée : un enseignant intervient dans une UE, dans une salle,
 * à une date donnée, pour une certaine durée et un certain type (CM, TD, TP).
 */
public class Intervention {
    private Date debut;
    private int duree;
    private boolean annulee = false;
    private int heureDebut;

    private Salle lieu;
    private final UE matiere;
    private final Enseignant intervenant;
    private final TypeIntervention type;

    public Intervention(Salle lieu, UE matiere, Enseignant intervenant, Date debut,
                        int duree, int heureDebut, TypeIntervention type) {
        this.lieu = lieu;
        this.matiere = matiere;
        this.intervenant = intervenant;
        this.debut = debut;
        this.duree = duree;
        this.heureDebut = heureDebut;
        this.type = type;
    }

    public Date getDebut() {
        return debut;
    }

    public void setDebut(Date debut) {
        this.debut = debut;
    }

    public int getDuree() {
        return duree;
    }

    public void setDuree(int duree) {
        this.duree = duree;
    }

    public boolean isAnnulee() {
        return annulee;
    }

    public void setAnnulee(boolean annulee) {
        this.annulee = annulee;
    }

    public int getHeureDebut() {
        return heureDebut;
    }

    public Salle getLieu() {
        return lieu;
    }

    public void setLieu(Salle lieu) {
        this.lieu = lieu;
    }

    public UE getMatiere() {
        return matiere;
    }

    public Enseignant getIntervenant() {
        return intervenant;
    }

    public TypeIntervention getType() {
        return type;
    }
}
