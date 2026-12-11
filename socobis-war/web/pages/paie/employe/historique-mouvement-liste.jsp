<%@page import="paie.log.PaieHistoriquePersonnelLib"%>
<%@page import="affichage.Liste"%>
<%@page import="bean.TypeObjet"%>
<%@page import="affichage.PageRecherche"%>

<%
    try {
        PaieHistoriquePersonnelLib historique = new PaieHistoriquePersonnelLib();
        String[] listeCrt = {
            "id", "matricule", "nom", "prenom", "typeMouvement",
            "dateEffet", "idFonctionNouvelle", "idDepartementNouveau",
            "idMagasinNouveau"
        };
        String[] listeInt = {"dateEffet"};
        String[] libEntete = {
            "id", "dateEffet", "dateFin", "matricule", "nom", "prenom",
            "typeMouvement", "fonctionAncienne", "fonctionNouvelle",
            "departementAncien", "departementNouveau", "magasinAncien",
            "magasinNouveau", "directionAncienneVal", "directionNouvelleVal",
            "serviceAncien", "serviceNouveau", "motif", "refdecision"
        };
        PageRecherche pr = new PageRecherche(
                historique, request, listeCrt, listeInt, 3, libEntete, libEntete.length);
        pr.setUtilisateur((user.UserEJB) session.getValue("u"));
        pr.setLien((String) session.getValue("lien"));
        pr.setApres("paie/employe/historique-mouvement-liste.jsp");

        Liste[] filtres = new Liste[3];
        Liste typeMouvement = new Liste("typeMouvement");
        String[] typeLibelles = {"Tous", "Embauche", "Affectation", "Débauche"};
        String[] typeValeurs = {"%", "EMBAUCHE", "AFFECTATION", "DEBAUCHE"};
        typeMouvement.ajouterValeur(typeValeurs, typeLibelles);
        filtres[0] = typeMouvement;

        TypeObjet departement = new TypeObjet();
        departement.setNomTable("DEPARTEMENT");
        filtres[1] = new Liste("idDepartementNouveau", departement, "val", "id");

        TypeObjet magasin = new TypeObjet();
        magasin.setNomTable("magasinlib");
        filtres[2] = new Liste("idMagasinNouveau", magasin, "val", "id");
        pr.getFormu().changerEnChamp(filtres);

        pr.getFormu().getChamp("id").setVisible(false);
        pr.getFormu().getChamp("matricule").setLibelle("Matricule");
        pr.getFormu().getChamp("nom").setLibelle("Nom");
        pr.getFormu().getChamp("prenom").setLibelle("Prénom");
        pr.getFormu().getChamp("typeMouvement").setLibelle("Mouvement");
        pr.getFormu().getChamp("dateEffet1").setLibelle("Date d'effet min");
        pr.getFormu().getChamp("dateEffet2").setLibelle("Date d'effet max");
        pr.getFormu().getChamp("idFonctionNouvelle").setLibelle("Nouvelle fonction");
        pr.getFormu().getChamp("idDepartementNouveau").setLibelle("Nouveau département");
        pr.getFormu().getChamp("idMagasinNouveau").setLibelle("Nouveau magasin");
        pr.creerObjetPage(libEntete, null);

        pr.getTableau().setLibelleAffiche(new String[]{
            "ID", "Date d'effet", "Jusqu'au", "Matricule", "Nom", "Prénom",
            "Mouvement", "Ancienne fonction", "Nouvelle fonction",
            "Ancien département", "Nouveau département", "Ancien magasin",
            "Nouveau magasin", "Ancienne direction", "Nouvelle direction",
            "Ancien service", "Nouveau service", "Motif", "Référence"
        });
%>
<div class="content-wrapper">
    <section class="content-header">
        <h1>Historique des mouvements du personnel</h1>
    </section>
    <section class="content">
        <form action="<%=pr.getLien()%>?but=paie/employe/historique-mouvement-liste.jsp"
              method="post" name="historiquePersonnel" id="historiquePersonnel">
            <%
                out.println(pr.getFormu().getHtmlEnsemble());
            %>
        </form>
        <%
            out.println(pr.getTableauRecap().getHtml());
            out.println(pr.getTableau().getHtml());
            out.println(pr.getBasPage());
        %>
    </section>
</div>
<%
    } catch (Exception e) {
        e.printStackTrace();
%>
<script language="JavaScript">
    alert('<%=e.getMessage()%>');
    history.back();
</script>
<% } %>
