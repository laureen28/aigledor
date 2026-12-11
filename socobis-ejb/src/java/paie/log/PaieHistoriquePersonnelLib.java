package paie.log;

import bean.ClassEtat;

import java.sql.Date;

public class PaieHistoriquePersonnelLib extends ClassEtat {
    private String id;
    private String idpersonnel;
    private String matricule;
    private String nom;
    private String prenom;
    private String typeMouvement;
    private Date dateEffet;
    private Date dateFin;
    private String idFonctionAncienne;
    private String idFonctionNouvelle;
    private String idDepartementAncien;
    private String fonctionAncienne;
    private String fonctionNouvelle;
    private String idDepartementNouveau;
    private String departementAncien;
    private String departementNouveau;
    private String idMagasinAncien;
    private String idMagasinNouveau;
    private String magasinAncien;
    private String magasinNouveau;
    private String directionAncienne;
    private String directionAncienneVal;
    private String directionNouvelle;
    private String directionNouvelleVal;
    private String serviceAncien;
    private String serviceNouveau;
    private String motif;
    private String refdecision;

    public PaieHistoriquePersonnelLib() {
        setNomTable("PAIE_HISTORIQUE_PERSONNEL_LIB");
    }

    @Override
    public String getTuppleID() { return getId(); }

    @Override
    public String getAttributIDName() { return "id"; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdpersonnel() { return idpersonnel; }
    public void setIdpersonnel(String idpersonnel) { this.idpersonnel = idpersonnel; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getTypeMouvement() { return typeMouvement; }
    public void setTypeMouvement(String typeMouvement) { this.typeMouvement = typeMouvement; }
    public Date getDateEffet() { return dateEffet; }
    public void setDateEffet(Date dateEffet) { this.dateEffet = dateEffet; }
    public Date getDateFin() { return dateFin; }
    public void setDateFin(Date dateFin) { this.dateFin = dateFin; }
    public String getIdFonctionAncienne() { return idFonctionAncienne; }
    public void setIdFonctionAncienne(String idFonctionAncienne) { this.idFonctionAncienne = idFonctionAncienne; }
    public String getIdFonctionNouvelle() { return idFonctionNouvelle; }
    public void setIdFonctionNouvelle(String idFonctionNouvelle) { this.idFonctionNouvelle = idFonctionNouvelle; }
    public String getIdDepartementAncien() { return idDepartementAncien; }
    public void setIdDepartementAncien(String idDepartementAncien) { this.idDepartementAncien = idDepartementAncien; }
    public String getFonctionAncienne() { return fonctionAncienne; }
    public void setFonctionAncienne(String fonctionAncienne) { this.fonctionAncienne = fonctionAncienne; }
    public String getFonctionNouvelle() { return fonctionNouvelle; }
    public void setFonctionNouvelle(String fonctionNouvelle) { this.fonctionNouvelle = fonctionNouvelle; }
    public String getIdDepartementNouveau() { return idDepartementNouveau; }
    public void setIdDepartementNouveau(String idDepartementNouveau) { this.idDepartementNouveau = idDepartementNouveau; }
    public String getDepartementAncien() { return departementAncien; }
    public void setDepartementAncien(String departementAncien) { this.departementAncien = departementAncien; }
    public String getDepartementNouveau() { return departementNouveau; }
    public void setDepartementNouveau(String departementNouveau) { this.departementNouveau = departementNouveau; }
    public String getIdMagasinAncien() { return idMagasinAncien; }
    public void setIdMagasinAncien(String idMagasinAncien) { this.idMagasinAncien = idMagasinAncien; }
    public String getIdMagasinNouveau() { return idMagasinNouveau; }
    public void setIdMagasinNouveau(String idMagasinNouveau) { this.idMagasinNouveau = idMagasinNouveau; }
    public String getMagasinAncien() { return magasinAncien; }
    public void setMagasinAncien(String magasinAncien) { this.magasinAncien = magasinAncien; }
    public String getMagasinNouveau() { return magasinNouveau; }
    public void setMagasinNouveau(String magasinNouveau) { this.magasinNouveau = magasinNouveau; }
    public String getDirectionAncienne() { return directionAncienne; }
    public void setDirectionAncienne(String directionAncienne) { this.directionAncienne = directionAncienne; }
    public String getDirectionAncienneVal() { return directionAncienneVal; }
    public void setDirectionAncienneVal(String directionAncienneVal) { this.directionAncienneVal = directionAncienneVal; }
    public String getDirectionNouvelle() { return directionNouvelle; }
    public void setDirectionNouvelle(String directionNouvelle) { this.directionNouvelle = directionNouvelle; }
    public String getDirectionNouvelleVal() { return directionNouvelleVal; }
    public void setDirectionNouvelleVal(String directionNouvelleVal) { this.directionNouvelleVal = directionNouvelleVal; }
    public String getServiceAncien() { return serviceAncien; }
    public void setServiceAncien(String serviceAncien) { this.serviceAncien = serviceAncien; }
    public String getServiceNouveau() { return serviceNouveau; }
    public void setServiceNouveau(String serviceNouveau) { this.serviceNouveau = serviceNouveau; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public String getRefdecision() { return refdecision; }
    public void setRefdecision(String refdecision) { this.refdecision = refdecision; }
}
