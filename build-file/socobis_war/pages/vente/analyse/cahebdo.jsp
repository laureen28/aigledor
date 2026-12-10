<%--
  Created by IntelliJ IDEA.
  User: tokiniaina_judicael
  Date: 11/04/2025
  Time: 10:45
--%>
<%@ page import="java.util.HashMap" %>
<%@ page import="utils.CalendarUtil" %>
<%@ page import="vente.CaHebdo" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="java.time.format.DateTimeFormatter" %>

<style>
    .table-container { max-width: 100%; max-height: 80vh; overflow-y: auto; overflow-x: auto; border: 1px solid #ccc; padding: 0; }
    table { border-collapse: collapse; width: 100%; min-width: fit-content; }
    th, td { border: 1px solid #999; padding: 8px; text-align: right; font-size: 13px; }
    th { background-color: #f2f2f2; text-align: center; position: sticky; top: 0; z-index: 2; }
    .semaine-cell { text-align: center; font-weight: bold; background-color: #e6e6e6; position: sticky; left: 0; z-index: 1; width: 100px; }
    .montant { text-align: right; }
    .total { font-weight: bold; background-color: #f9f9f9; }
</style>

<%
    try {
        String lien = (String) session.getValue("lien");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String dateEncours = request.getParameter("d");
        LocalDate dtJour = LocalDate.now();
        if (dateEncours != null) {
            dateEncours = CalendarUtil.castDateToFormat(dateEncours, DateTimeFormatter.ofPattern("yyyy-MM-dd"), formatter);
            dtJour = LocalDate.parse(dateEncours, formatter);
        }
        if (dateEncours == null || dateEncours.trim().isEmpty()) {
           dateEncours = dtJour.format(formatter);
        } 

        String debutEtFinDeSemaine[] = CalendarUtil.getDebutFinAnnee(dtJour, request.getParameter("moisDebut"), request.getParameter("anneeDebut"), request.getParameter("moisFin"), request.getParameter("anneeFin"));

        CaHebdo eta = new CaHebdo(debutEtFinDeSemaine[0], debutEtFinDeSemaine[1]);

        String[] listeMois = eta.getListeMois();
        HashMap<String, Double> totalParMois = eta.getTotalParMois();
        HashMap<String, Double> moyenneParMois = eta.getMoyenParMois();

        String bute = "vente/analyse/cahebdo.jsp";
        String[] mois = {"Janvier", "F&eacute;vrier", "Mars", "Avril", "Mai", "Juin", "Juillet", "Aout", "Septembre", "Octobre", "Novembre", "D&eacute;cembre"};
        String defaultYear = String.valueOf(LocalDate.now().getYear());
%>
<div class="content-wrapper">
    <section class="content-header">
        <h1>Tableau CA Hebdomadaire</h1>
    </section>

    <div style="width: 100%; display: flex; justify-content: space-between; align-items: end">
        <form class="col-md-6 col-xs-12 nopadding" action="<%=lien%>?but=<%= bute %>" method="Get" style="border-radius: 8px; display: flex; align-items: end;">
            <div class="form-input col-md-4 col-xs-12 nopadding">
                <label class="input-label">Mois & Ann&eacute;e D&eacute;but</label>
                <span style="display: flex; gap: 2px">
                    <select class="form-control" name="moisDebut">
                        <% for (int i = 0; i < mois.length; i++) {
                            String isSelected = "";
                            String moisDebutParam = request.getParameter("moisDebut");
                            if (moisDebutParam != null && moisDebutParam.equals(String.valueOf(i+1))) isSelected = "selected";
                        %>
                            <option value="<%=i+1%>" <%=isSelected%>><%=mois[i]%></option>
                        <% } %>
                    </select>
                    <input class="form-control" type="number" name="anneeDebut" value="<%= (request.getParameter("anneeDebut") != null && !request.getParameter("anneeDebut").trim().isEmpty()) ? request.getParameter("anneeDebut") : defaultYear %>">
                </span>
            </div>
            <div class="form-input col-md-4 col-xs-12">
                <label class="input-label">Mois & Ann&eacute;e Fin</label>
                <span style="display: flex; gap: 2px">
                    <select class="form-control" name="moisFin">
                        <% for (int i = 0; i < mois.length; i++) {
                            String isSelected = "";
                            String moisFinParam = request.getParameter("moisFin");
                            if (moisFinParam != null && moisFinParam.equals(String.valueOf(i+1))) isSelected = "selected";
                        %>
                            <option value="<%=i+1%>" <%=isSelected%>><%=mois[i]%></option>
                        <% } %>
                    </select>
                    <input class="form-control" type="number" name="anneeFin" value="<%= (request.getParameter("anneeFin") != null && !request.getParameter("anneeFin").trim().isEmpty()) ? request.getParameter("anneeFin") : defaultYear %>">
                </span>
            </div>
            <input type='hidden' value='<%=bute%>' name='but'>
            <div class="form-input col-md-4 col-xs-12">
                <button class="btn btn-primary btn-small" style="width: 70%; height: 32px; text-align: center" type="submit">Afficher</button>
            </div>
        </form>
    </div>

    <div class="table-container" style="margin-top: 20px;">
        <table>
            <thead>
                <tr>
                    <th class="semaine-cell">Semaines</th>
                    <% for (String moisNom : listeMois) { %>
                        <th><%= moisNom.toUpperCase() %></th>
                    <% } %>
                </tr>
            </thead>
            <tbody>
                <% for (int s = 1; s <= 6; s++) {
                    String nomSemaine = "S" + s;
                    
                    // Vérifier si la semaine existe dans au moins un mois affiché
                    boolean semaineExiste = false;
                    for (String moisNom : listeMois) {
                        if (eta.semaineExiste(moisNom, nomSemaine)) {
                            semaineExiste = true;
                            break;
                        }
                    }
                    if (!semaineExiste) continue;
                %>
                <tr>
                    <td class="semaine-cell"><%= nomSemaine %></td>
                    <% for (String moisNom : listeMois) {
                        // On récupère l'objet contenant le montant ET le nombre de ventes
                        vente.CaHebdo.LigneCa ligne = eta.getLigneMoisSemaine(moisNom, nomSemaine);
                    %>
                        <td class="montant">
                            <%= (ligne.montant > 0) ? String.format("%,.2f", ligne.montant) : "-" %>
                            <% if (ligne.nombreVentes > 0) { %>
                                <span style="color: #888; font-size: 11px; display: block;">(<%= ligne.nombreVentes %> ventes)</span>
                            <% } %>
                        </td>
                    <% } %>
                </tr>
                <% } %>
            </tbody>
            <tfoot>
                <tr class="total">
                    <td class="semaine-cell">TOTAL CA AR</td>
                    <% for (String moisNom : listeMois) {
                        double total = totalParMois.getOrDefault(moisNom, 0.0);
                    %>
                        <td class="montant">
                            <%= (total > 0) ? String.format("%,.2f", total) : "-" %>
                        </td>
                    <% } %>
                </tr>
                <tr class="total">
                    <td class="semaine-cell">MOYENNE</td>
                    <% for (String moisNom : listeMois) {
                        double moy = moyenneParMois.getOrDefault(moisNom, 0.0);
                    %>
                        <td class="montant">
                            <%= (moy > 0) ? String.format("%,.2f", moy) : "-" %>
                        </td>
                    <% } %>
                </tr>
            </tfoot>
        </table>
    </div>
</div>
<%
    } catch (Exception e) {
        e.printStackTrace();
    }
%>