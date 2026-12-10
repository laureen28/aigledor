package vente;

import bean.CGenUtil;
import utilitaire.UtilDB;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

public class CaHebdo {
    
    
    public static class LigneCa {
        public double montant;
        public int nombreVentes;
        
        public LigneCa(double montant, int nombreVentes) {
            this.montant = montant;
            this.nombreVentes = nombreVentes;
        }
    }

    private HashMap<String, HashMap<String, LigneCa>> caParSemaine;
    private HashMap<String, LigneCa> totalParMois; 
    private HashMap<String, Double> moyenParMois;
    private String[] listeMois;

    public CaHebdo(String dtMin, String dtMax) throws Exception {
        Connection c = null;
        try {
            c = new UtilDB().GetConn();
            this.caParSemaine = new LinkedHashMap<>();
            this.totalParMois = new LinkedHashMap<>();
            this.moyenParMois = new LinkedHashMap<>();

            
            CaJourDetailPourCalendrier resCa = new CaJourDetailPourCalendrier();
            String[] colIntCa = {"daty"};
            String[] valIntCa = {dtMin, dtMax};
            HashMap<String, Vector> reservationsCa = CGenUtil.rechercher2D(resCa, colIntCa, valIntCa, "daty", c, "");

           
            VenteCplVisee resVente = new VenteCplVisee();
            String[] colIntVente = {"daty"};
            String[] valIntVente = {dtMin, dtMax};
            
            HashMap<String, Vector> reservationsVentes = CGenUtil.rechercher2D(resVente, colIntVente, valIntVente, "daty", c, "");

            
            this.calculerSemaines(reservationsCa, reservationsVentes, dtMin, dtMax);
            
        } catch (Exception e) {
            throw e;
        } finally {
            if (c != null) c.close();
        }
    }

    private void calculerSemaines(HashMap<String, Vector> reservationsCa, HashMap<String, Vector> reservationsVentes, String dtMin, String dtMax) {
        DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRANCE);
        LinkedHashMap<String, Boolean> moisMap = new LinkedHashMap<>();

        LocalDate debut = LocalDate.parse(dtMin, inputFormat);
        LocalDate fin = LocalDate.parse(dtMax, inputFormat);
        LocalDate courant = debut;
        
        
        while (!courant.isAfter(fin)) {
            String cleMois = courant.getMonth().getDisplayName(TextStyle.FULL, Locale.FRANCE) + " " + courant.getYear();
            moisMap.putIfAbsent(cleMois, true);
            caParSemaine.putIfAbsent(cleMois, new LinkedHashMap<>());
            totalParMois.putIfAbsent(cleMois, new LigneCa(0.0, 0));
            courant = courant.plusMonths(1).withDayOfMonth(1);
        }

        
        if (reservationsCa != null) {
            for (Map.Entry<String, Vector> entry : reservationsCa.entrySet()) {
                String dateStr = entry.getKey();
                Vector<CaJourDetailPourCalendrier> jours = entry.getValue();
                if (jours == null || jours.isEmpty()) continue; 

                LocalDate date = LocalDate.parse(dateStr, inputFormat);
                String cleMois = date.getMonth().getDisplayName(TextStyle.FULL, Locale.FRANCE) + " " + date.getYear();
                String cleSemaine = getSemaineDuMois(date);

                double montantJour = 0;
                for (CaJourDetailPourCalendrier j : jours) {
                    montantJour += j.getMontant();
                }
                
                LigneCa ligneSemaine = caParSemaine.get(cleMois).getOrDefault(cleSemaine, new LigneCa(0.0, 0));
                ligneSemaine.montant += montantJour;
                caParSemaine.get(cleMois).put(cleSemaine, ligneSemaine);

                LigneCa ligneMois = totalParMois.get(cleMois);
                ligneMois.montant += montantJour;
            } 
        }

        
        if (reservationsVentes != null) {
            for (Map.Entry<String, Vector> entry : reservationsVentes.entrySet()) {
                String dateStr = entry.getKey();
                Vector<VenteCplVisee> ventes = entry.getValue();
                if (ventes == null || ventes.isEmpty()) continue; 

                LocalDate date = LocalDate.parse(dateStr, inputFormat);
                String cleMois = date.getMonth().getDisplayName(TextStyle.FULL, Locale.FRANCE) + " " + date.getYear();
                String cleSemaine = getSemaineDuMois(date);

                
                
                int nbVentesJour = ventes.size(); 
                
                LigneCa ligneSemaine = caParSemaine.get(cleMois).getOrDefault(cleSemaine, new LigneCa(0.0, 0));
                ligneSemaine.nombreVentes += nbVentesJour;
                caParSemaine.get(cleMois).put(cleSemaine, ligneSemaine);

                LigneCa ligneMois = totalParMois.get(cleMois);
                ligneMois.nombreVentes += nbVentesJour;
            } 
        }

       
        for (String mois : moisMap.keySet()) {
            int nombreSemaines = caParSemaine.get(mois).size();
            double totalMois = totalParMois.get(mois).montant;
            double moyenne = 0.0;
            if (nombreSemaines > 0) {
                moyenne = totalMois / nombreSemaines;
            }
            moyenParMois.put(mois, moyenne);
        }
        this.listeMois = moisMap.keySet().toArray(new String[]{});
    }

    private String getSemaineDuMois(LocalDate date) {
        int jourDuMois = date.getDayOfMonth();
        LocalDate premierJourMois = date.withDayOfMonth(1);
        
        int jourSemainePremier = premierJourMois.getDayOfWeek().getValue(); 
        int decalagePremierDimanche = 7 - jourSemainePremier;
        if (decalagePremierDimanche == 7) decalagePremierDimanche = 0; 

        int premierDimanche = 1 + decalagePremierDimanche;

        if (jourDuMois <= premierDimanche) {
            return "S1";
        } else {
            int joursDepuisS1 = jourDuMois - premierDimanche - 1;
            int numSemaine = 2 + (joursDepuisS1 / 7);
            return "S" + numSemaine;
        }
    }

    public HashMap<String, Double> getTotalParMois() {
        HashMap<String, Double> totaux = new HashMap<>();
        for(Map.Entry<String, LigneCa> e : totalParMois.entrySet()) {
            totaux.put(e.getKey(), e.getValue().montant);
        }
        return totaux;
    }

    public String[] getListeMois() {
        return listeMois;
    }
    
    public LigneCa getLigneMoisSemaine(String mois, String semaine) {
        if (caParSemaine.containsKey(mois) && caParSemaine.get(mois).containsKey(semaine)) {
            return caParSemaine.get(mois).get(semaine);
        }
        return new LigneCa(0.0, 0);
    }

    public boolean semaineExiste(String mois, String semaine) {
        return caParSemaine.containsKey(mois) && caParSemaine.get(mois).containsKey(semaine);
    }

    public HashMap<String, Double> getMoyenParMois() {
        return moyenParMois;
    }
}