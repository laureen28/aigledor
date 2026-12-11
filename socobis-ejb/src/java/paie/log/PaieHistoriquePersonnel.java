package paie.log;

import bean.ClassMAPTable;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PaieHistoriquePersonnel extends ClassMAPTable {
    private String id;
    private String idpersonnel;
    private String typeMouvement;
    private Date dateEffet;
    private String idfonctionAncienne;
    private String idfonctionNouvelle;
    private String idDepartementAncien;
    private String idDepartementNouveau;
    private String idMagasinAncien;
    private String idMagasinNouveau;
    private String directionAncienne;
    private String directionNouvelle;
    private String serviceAncien;
    private String serviceNouveau;
    private String motif;
    private String refdecision;
    private String sourceType;
    private String sourceId;
    private String iduser;
    private Date dateSaisie;

    public PaieHistoriquePersonnel() {
        setNomTable("PAIE_HISTORIQUE_PERSONNEL");
    }

    public static String getDernierMagasin(String idPersonnel, Connection c) throws Exception {
        String sql = "SELECT IDMAGASINNOUVEAU FROM PAIE_HISTORIQUE_PERSONNEL " +
                "WHERE IDPERSONNEL = ? AND IDMAGASINNOUVEAU IS NOT NULL " +
                "ORDER BY DATEEFFET DESC, CAST(SUBSTRING(ID FROM 4) AS BIGINT) DESC " +
                "LIMIT 1";
        try (PreparedStatement statement = c.prepareStatement(sql)) {
            statement.setString(1, idPersonnel);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString(1) : null;
            }
        }
    }

    public static void enregistrerEmbauche(String idPersonnel, Date dateEffet,
            String idFonction, String idDepartement, String idMagasin,
            String direction, String service, String user, Connection c) throws Exception {
        if (dateEffet == null) {
            throw new Exception("La date d'embauche est obligatoire pour l'historique.");
        }
        enregistrer("EMBAUCHE", idPersonnel, dateEffet,
                null, idFonction, null, idDepartement, null, idMagasin,
                null, direction, null, service, null, null,
                "EMBAUCHE", idPersonnel + ":" + dateEffet.toString(), user, c);
    }

    public static void enregistrerAffectation(String idPersonnel, Date dateEffet,
            String fonctionAncienne, String fonctionNouvelle,
            String departementAncien, String departementNouveau,
            String magasinAncien, String magasinNouveau,
            String directionAncienne, String directionNouvelle,
            String serviceAncien, String serviceNouveau,
            String motif, String refdecision, String sourceId,
            String user, Connection c) throws Exception {
        enregistrer("AFFECTATION", idPersonnel, dateEffet,
                fonctionAncienne, fonctionNouvelle,
                departementAncien, departementNouveau,
                magasinAncien, magasinNouveau,
                directionAncienne, directionNouvelle,
                serviceAncien, serviceNouveau,
                motif, refdecision, "AVANCEMENT", sourceId, user, c);
    }

    public static void enregistrerDebauche(String idPersonnel, Date dateEffet,
            String fonction, String departement, String magasin,
            String direction, String service, String motif, String refdecision,
            String sourceId, String user, Connection c) throws Exception {
        enregistrer("DEBAUCHE", idPersonnel, dateEffet,
                fonction, null, departement, null, magasin, null,
                direction, null, service, null, motif, refdecision,
                "DEBAUCHE", sourceId, user, c);
    }

    private static void enregistrer(String typeMouvement, String idPersonnel, Date dateEffet,
            String fonctionAncienne, String fonctionNouvelle,
            String departementAncien, String departementNouveau,
            String magasinAncien, String magasinNouveau,
            String directionAncienne, String directionNouvelle,
            String serviceAncien, String serviceNouveau,
            String motif, String refdecision, String sourceType, String sourceId,
            String user, Connection c) throws Exception {
        if (idPersonnel == null || idPersonnel.trim().isEmpty() || dateEffet == null) {
            throw new Exception("Le personnel et la date d'effet sont obligatoires pour l'historique.");
        }
        if (sourceId == null || sourceId.trim().isEmpty()) {
            throw new Exception("La reference de l'evenement est obligatoire pour l'historique.");
        }

        String existsSql = "SELECT COUNT(*) FROM PAIE_HISTORIQUE_PERSONNEL WHERE SOURCETYPE = ? AND SOURCEID = ?";
        try (PreparedStatement statement = c.prepareStatement(existsSql)) {
            statement.setString(1, sourceType);
            statement.setString(2, sourceId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next() && result.getInt(1) > 0) {
                    return;
                }
            }
        }

        PaieHistoriquePersonnel historique = new PaieHistoriquePersonnel();
        historique.setIdpersonnel(idPersonnel);
        historique.setTypeMouvement(typeMouvement);
        historique.setDateEffet(dateEffet);
        historique.setIdfonctionAncienne(fonctionAncienne);
        historique.setIdfonctionNouvelle(fonctionNouvelle);
        historique.setIdDepartementAncien(departementAncien);
        historique.setIdDepartementNouveau(departementNouveau);
        historique.setIdMagasinAncien(magasinAncien);
        historique.setIdMagasinNouveau(magasinNouveau);
        historique.setDirectionAncienne(directionAncienne);
        historique.setDirectionNouvelle(directionNouvelle);
        historique.setServiceAncien(serviceAncien);
        historique.setServiceNouveau(serviceNouveau);
        historique.setMotif(motif);
        historique.setRefdecision(refdecision);
        historique.setSourceType(sourceType);
        historique.setSourceId(sourceId);
        historique.setIduser(user);
        historique.setDateSaisie(new Date(System.currentTimeMillis()));
        historique.construirePK(c);
        historique.insertToTableWithHisto(user, c);
    }

    @Override
    public void construirePK(Connection c) throws Exception {
        preparePk("HMP", "GET_SEQ_PAIE_HIST_PERS");
        setId(makePK(c));
    }

    @Override
    public String getTuppleID() {
        return getId();
    }

    @Override
    public String getAttributIDName() {
        return "id";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdpersonnel() { return idpersonnel; }
    public void setIdpersonnel(String idpersonnel) { this.idpersonnel = idpersonnel; }
    public String getTypeMouvement() { return typeMouvement; }
    public void setTypeMouvement(String typeMouvement) { this.typeMouvement = typeMouvement; }
    public Date getDateEffet() { return dateEffet; }
    public void setDateEffet(Date dateEffet) { this.dateEffet = dateEffet; }
    public String getIdfonctionAncienne() { return idfonctionAncienne; }
    public void setIdfonctionAncienne(String idfonctionAncienne) { this.idfonctionAncienne = idfonctionAncienne; }
    public String getIdfonctionNouvelle() { return idfonctionNouvelle; }
    public void setIdfonctionNouvelle(String idfonctionNouvelle) { this.idfonctionNouvelle = idfonctionNouvelle; }
    public String getIdDepartementAncien() { return idDepartementAncien; }
    public void setIdDepartementAncien(String idDepartementAncien) { this.idDepartementAncien = idDepartementAncien; }
    public String getIdDepartementNouveau() { return idDepartementNouveau; }
    public void setIdDepartementNouveau(String idDepartementNouveau) { this.idDepartementNouveau = idDepartementNouveau; }
    public String getIdMagasinAncien() { return idMagasinAncien; }
    public void setIdMagasinAncien(String idMagasinAncien) { this.idMagasinAncien = idMagasinAncien; }
    public String getIdMagasinNouveau() { return idMagasinNouveau; }
    public void setIdMagasinNouveau(String idMagasinNouveau) { this.idMagasinNouveau = idMagasinNouveau; }
    public String getDirectionAncienne() { return directionAncienne; }
    public void setDirectionAncienne(String directionAncienne) { this.directionAncienne = directionAncienne; }
    public String getDirectionNouvelle() { return directionNouvelle; }
    public void setDirectionNouvelle(String directionNouvelle) { this.directionNouvelle = directionNouvelle; }
    public String getServiceAncien() { return serviceAncien; }
    public void setServiceAncien(String serviceAncien) { this.serviceAncien = serviceAncien; }
    public String getServiceNouveau() { return serviceNouveau; }
    public void setServiceNouveau(String serviceNouveau) { this.serviceNouveau = serviceNouveau; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public String getRefdecision() { return refdecision; }
    public void setRefdecision(String refdecision) { this.refdecision = refdecision; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
    public String getIduser() { return iduser; }
    public void setIduser(String iduser) { this.iduser = iduser; }
    public Date getDateSaisie() { return dateSaisie; }
    public void setDateSaisie(Date dateSaisie) { this.dateSaisie = dateSaisie; }
}
