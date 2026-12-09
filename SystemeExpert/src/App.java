import java.util.List;

import MOTEURS.MoteurZERO;
import MOTEURS.MoteurZEROPLUS;
import MOTEURS.NiveauLog;
import Syntaxe.TypeBF;
import Syntaxe.BaseFait.BaseFait0PLUS;
import Syntaxe.BaseFait.BaseFaits0;
import Syntaxe.BaseRegle.BaseRegle0PLUS;
import Syntaxe.Fait.Fait0;
import Syntaxe.Fait.Fait0PLUS;
import Syntaxe.Fait.TypeOperation;
import Syntaxe.Fait.Valeur;
import Syntaxe.Regle.Regle0;
import Syntaxe.Regle.Regle0PLUS;

import java.util.LinkedList;

public class App 
{
    public static void main(String[] args) throws Exception 
    {
        System.out.println("\n\n---Chainage avant---\n\n");
        //TestAvant0();
        TestAvant0PLUS();
        System.out.println("\n\n---Chainage avant---\n\n");
        
        System.out.println("\n\n---Chainage arrière---\n\n");
        //TestArriere0();
        TestArrierre0PLUS();
        System.out.println("\n\n---Chainage arrière---\n\n");

        
    } 
    
    static void TestAvant0()
    {
        Fait0 fait1 = new Fait0("Il pleut", true);
        Fait0 fait2 = new Fait0("Le ciel est gris", true);  
        Fait0 fait3 = new Fait0("Il y a du vent", false);
        BaseFaits0 BF = new BaseFaits0(TypeBF.FAITS_INITIAUX);
        BF.add(fait1);
        BF.add(fait2);
        BF.add(fait3);
    
        Regle0 regle1 = new Regle0("R1", List.of(new Fait0("Il pleut")), List.of(new Fait0("Prendre un parapluie")));
        Regle0 regle2 = new Regle0("R2", List.of(new Fait0("Prendre un parapluie"), 
            new Fait0("Il y a du vent", true)), List.of(new Fait0("Le parapluie se retournera")));
        Regle0 regle3 = new Regle0("R3", List.of(new Fait0("Le ciel est gris")), List.of(new Fait0("Il va pleuvoir")));
        Regle0 regle4 = new Regle0("R4", List.of(new Fait0("Il pleut")), List.of(new Fait0("Il pleut", false)));
        List<Regle0> BR = new LinkedList<>();
        BR.add(regle1);
        BR.add(regle2);
        BR.add(regle3);
        BR.add(regle4);


        MoteurZERO moteur = new MoteurZERO(BR, BF);
        moteur.chainageAvant();
    }
    
    static void TestArriere0()
    {
        BaseFaits0 BF2 = new BaseFaits0(TypeBF.FAITS_INITIAUX);
        
        //Fait faitCielGris = new Fait("Le ciel est gris");
        Fait0 faitCielBleu = new Fait0("Le ciel est bleu", false);
        Fait0 faitSolMouille = new Fait0("Le sol est mouillé");

        //BF2.add(faitCielGris);
        BF2.add(faitCielBleu);
        //BF2.add(faitSolMouille);


        List<Regle0> BR2 = new LinkedList<>();
        
        // Regle regle1 = new Regle("R1", List.of(new Fait("Le ciel est gris")), List.of(new Fait("Temps pluvieux")));
        Regle0 regle1 = new Regle0("R1", List.of(new Fait0("Le ciel est bleu", false)), List.of(new Fait0("Temps pluvieux")));
        // Regle regle2 = new Regle("R2", List.of(new Fait("Temps pluvieux"), new Fait("Il a plut hier")), List.of(new Fait("Il pleut")));
        Regle0 regle2 = new Regle0("R2", List.of(new Fait0("Temps pluvieux"), new Fait0("Il a plut hier")), List.of(new Fait0("Il fait sec", false)));
        Regle0 regle3 = new Regle0("R3", List.of(new Fait0("Le sol est mouillé")), List.of(new Fait0("Il a plut hier")));
        
        BR2.add(regle1);
        BR2.add(regle2);
        BR2.add(regle3);
        MoteurZERO moteur2 = new MoteurZERO(BR2, BF2);

        Fait0 but = new Fait0("Il fait sec", false);

        //moteur2.chainageArriere(new Fait("Il pleut"));
        moteur2.chainageArriere(but);
    }




        private static Fait0PLUS f(String mot, TypeOperation op, Valeur v)  { return new Fait0PLUS(mot, op, v); }
        private static Fait0PLUS nf(String mot, TypeOperation op, Valeur v) { return new Fait0PLUS(mot, op, v, false); } // NON
    //(String mot, TypeOperation operation, Valeur valeur, boolean VraiOuFaux) implements Fait
    //Valeur permits Valeur.Entier, Valeur.Booleen, Valeur.Texte, Valeur.Reel
    static void TestAvant0PLUS()
    {
      
        BaseFait0PLUS BF = new BaseFait0PLUS(TypeBF.FAITS_INITIAUX);
        BF.add(f("Température(°C)", TypeOperation.EGAL, new Valeur.Entier(3)));
        BF.add(f("Pluie(mm)", TypeOperation.EGAL, new Valeur.Reel(20.0)));
        BF.add(nf("Ciel", TypeOperation.EGAL, new Valeur.Texte("Clair")));          // Ciel != Clair
        BF.add(f("Vent", TypeOperation.EGAL, new Valeur.Booleen(true)));
        BF.add(nf("Neige", TypeOperation.EGAL, new Valeur.Booleen(true)));          // NON Neige
        BF.add(f("Saison", TypeOperation.EGAL, new Valeur.Texte("Hiver")));
        BF.add(f("Visibilité(km)", TypeOperation.SUPERIEUR, new Valeur.Reel(5.0))); // contrainte

        // R1 : Entier/Reel, >=  -> se déclenche
        Regle0PLUS r1 = new Regle0PLUS("R1",
            List.of(f("Pluie(mm)", TypeOperation.SUPERIEUREGAL, new Valeur.Entier(20))),
            List.of(f("Nécessité Parapluie", TypeOperation.EGAL, new Valeur.Booleen(true))));

        // R2 : chaînage sur R1 + Booleen -> se déclenche
        Regle0PLUS r2 = new Regle0PLUS("R2",
            List.of(f("Nécessité Parapluie", TypeOperation.EGAL, new Valeur.Booleen(true)),
                    f("Vent", TypeOperation.EGAL, new Valeur.Booleen(true))),
            List.of(f("Parapluie", TypeOperation.EGAL, new Valeur.Texte("Retourné"))));

        // R3 : deux antécédents numériques, Entier < et Reel > -> se déclenche
        Regle0PLUS r3 = new Regle0PLUS("R3",
            List.of(f("Température(°C)", TypeOperation.INFERIEUR, new Valeur.Entier(5)),
                    f("Pluie(mm)", TypeOperation.SUPERIEUR, new Valeur.Reel(10.0))),
            List.of(f("Risque verglas", TypeOperation.EGAL, new Valeur.Booleen(true))));

        // R4 : Texte ET numérique, le 2e antécédent est faux (3 > 0) -> NE se déclenche PAS
        Regle0PLUS r4 = new Regle0PLUS("R4",
            List.of(f("Saison", TypeOperation.EGAL, new Valeur.Texte("Hiver")),
                    f("Température(°C)", TypeOperation.INFERIEUREGAL, new Valeur.Entier(0))),
            List.of(f("Gel", TypeOperation.EGAL, new Valeur.Booleen(true))));

        // R5 : contrainte vs contrainte (>5 implique >2) -> se déclenche
        Regle0PLUS r5 = new Regle0PLUS("R5",
            List.of(f("Visibilité(km)", TypeOperation.SUPERIEUR, new Valeur.Entier(2))),
            List.of(f("Conduite", TypeOperation.EGAL, new Valeur.Texte("Normale"))));

        // R6 : contrainte vs contrainte (>5 n'implique pas >10) -> NE se déclenche PAS
        Regle0PLUS r6 = new Regle0PLUS("R6",
            List.of(f("Visibilité(km)", TypeOperation.SUPERIEUR, new Valeur.Entier(10))),
            List.of(f("Conduite", TypeOperation.EGAL, new Valeur.Texte("Excellente"))));

        // R7 : NON Texte, identique au fait connu -> se déclenche
        Regle0PLUS r7 = new Regle0PLUS("R7",
            List.of(nf("Ciel", TypeOperation.EGAL, new Valeur.Texte("Clair"))),
            List.of(f("Prévision", TypeOperation.EGAL, new Valeur.Texte("Dégradée"))));

        // R8 : Ciel != Clair n'implique pas Ciel = Gris -> NE se déclenche PAS
        Regle0PLUS r8 = new Regle0PLUS("R8",
            List.of(f("Ciel", TypeOperation.EGAL, new Valeur.Texte("Gris"))),
            List.of(f("Orage possible", TypeOperation.EGAL, new Valeur.Booleen(true))));

        // R9 : NON Neige = true  <=>  Neige = false -> se déclenche (teste simplifierBooleen)
        Regle0PLUS r9 = new Regle0PLUS("R9",
            List.of(f("Neige", TypeOperation.EGAL, new Valeur.Booleen(false))),
            List.of(f("Déneigement", TypeOperation.EGAL, new Valeur.Texte("Inutile"))));

        // R10 : types incompatibles (Booleen vs Texte) -> NE se déclenche PAS (teste memeFamille)
        Regle0PLUS r10 = new Regle0PLUS("R10",
            List.of(f("Vent", TypeOperation.EGAL, new Valeur.Texte("oui"))),
            List.of(f("Alerte vent", TypeOperation.EGAL, new Valeur.Booleen(true))));

        // R11 : chaînage sur 3 niveaux (dépend de R2 et R3) -> se déclenche
        Regle0PLUS r11 = new Regle0PLUS("R11",
            List.of(f("Risque verglas", TypeOperation.EGAL, new Valeur.Booleen(true)),
                    f("Parapluie", TypeOperation.EGAL, new Valeur.Texte("Retourné"))),
            List.of(f("Alerte", TypeOperation.EGAL, new Valeur.Texte("Rester chez soi")),
                    f("Trajet", TypeOperation.EGAL, new Valeur.Texte("Annulé"))));   // 2 conséquents

        List<Regle0PLUS> BR = new LinkedList<>();
        BR.addAll(List.of(r1, r2, r3, r4, r5, r6, r7, r8, r9, r10, r11)); // ordre inversé exprès


        MoteurZEROPLUS moteur = new MoteurZEROPLUS(BR, BF);

        moteur.setNiveauLog(NiveauLog.COMPLET);
        moteur.chainageAvant();
    }

    static void TestArrierre0PLUS()
    {
      
        BaseFait0PLUS BF = new BaseFait0PLUS(TypeBF.FAITS_INITIAUX);
        BF.add(f("Température(°C)", TypeOperation.EGAL, new Valeur.Entier(3)));
        //BF.add(f("Pluie(mm)", TypeOperation.EGAL, new Valeur.Reel(20.0)));
        BF.add(nf("Ciel", TypeOperation.EGAL, new Valeur.Texte("Clair")));          // Ciel != Clair
        BF.add(f("Vent", TypeOperation.EGAL, new Valeur.Booleen(true)));
        BF.add(nf("Neige", TypeOperation.EGAL, new Valeur.Booleen(true)));          // NON Neige
        BF.add(f("Saison", TypeOperation.EGAL, new Valeur.Texte("Hiver")));
        BF.add(f("Visibilité(km)", TypeOperation.SUPERIEUR, new Valeur.Reel(5.0))); // contrainte

        // R1 : Entier/Reel, >=  -> se déclenche
        Regle0PLUS r1 = new Regle0PLUS("R1",
            List.of(f("Pluie(mm)", TypeOperation.SUPERIEUREGAL, new Valeur.Entier(20))),
            List.of(f("Nécessité Parapluie", TypeOperation.EGAL, new Valeur.Booleen(true))));

        // R2 : chaînage sur R1 + Booleen -> se déclenche
        Regle0PLUS r2 = new Regle0PLUS("R2",
            List.of(f("Nécessité Parapluie", TypeOperation.EGAL, new Valeur.Booleen(true)),
                    f("Vent", TypeOperation.EGAL, new Valeur.Booleen(true))),
            List.of(f("Parapluie", TypeOperation.EGAL, new Valeur.Texte("Retourné"))));

        // R3 : deux antécédents numériques, Entier < et Reel > -> se déclenche
        Regle0PLUS r3 = new Regle0PLUS("R3",
            List.of(f("Température(°C)", TypeOperation.INFERIEUR, new Valeur.Entier(5)),
                    f("Pluie(mm)", TypeOperation.SUPERIEUR, new Valeur.Reel(10.0))),
            List.of(f("Risque verglas", TypeOperation.EGAL, new Valeur.Booleen(true))));

        // R4 : Texte ET numérique, le 2e antécédent est faux (3 > 0) -> NE se déclenche PAS
        Regle0PLUS r4 = new Regle0PLUS("R4",
            List.of(f("Saison", TypeOperation.EGAL, new Valeur.Texte("Hiver")),
                    f("Température(°C)", TypeOperation.INFERIEUREGAL, new Valeur.Entier(0))),
            List.of(f("Gel", TypeOperation.EGAL, new Valeur.Booleen(true))));

        // R5 : contrainte vs contrainte (>5 implique >2) -> se déclenche
        Regle0PLUS r5 = new Regle0PLUS("R5",
            List.of(f("Visibilité(km)", TypeOperation.SUPERIEUR, new Valeur.Entier(2))),
            List.of(f("Conduite", TypeOperation.EGAL, new Valeur.Texte("Normale"))));

        // R6 : contrainte vs contrainte (>5 n'implique pas >10) -> NE se déclenche PAS
        Regle0PLUS r6 = new Regle0PLUS("R6",
            List.of(f("Visibilité(km)", TypeOperation.SUPERIEUR, new Valeur.Entier(10))),
            List.of(f("Conduite", TypeOperation.EGAL, new Valeur.Texte("Excellente"))));

        // R7 : NON Texte, identique au fait connu -> se déclenche
        Regle0PLUS r7 = new Regle0PLUS("R7",
            List.of(nf("Ciel", TypeOperation.EGAL, new Valeur.Texte("Clair"))),
            List.of(f("Prévision", TypeOperation.EGAL, new Valeur.Texte("Dégradée"))));

        // R8 : Ciel != Clair n'implique pas Ciel = Gris -> NE se déclenche PAS
        Regle0PLUS r8 = new Regle0PLUS("R8",
            List.of(f("Ciel", TypeOperation.EGAL, new Valeur.Texte("Gris"))),
            List.of(f("Orage possible", TypeOperation.EGAL, new Valeur.Booleen(true))));

        // R9 : NON Neige = true  <=>  Neige = false -> se déclenche (teste simplifierBooleen)
        Regle0PLUS r9 = new Regle0PLUS("R9",
            List.of(f("Neige", TypeOperation.EGAL, new Valeur.Booleen(false))),
            List.of(f("Déneigement", TypeOperation.EGAL, new Valeur.Texte("Inutile"))));

        // R10 : types incompatibles (Booleen vs Texte) -> NE se déclenche PAS (teste memeFamille)
        Regle0PLUS r10 = new Regle0PLUS("R10",
            List.of(f("Vent", TypeOperation.EGAL, new Valeur.Texte("oui"))),
            List.of(f("Alerte vent", TypeOperation.EGAL, new Valeur.Booleen(true))));

        // R11 : chaînage sur 3 niveaux (dépend de R2 et R3) -> se déclenche
        Regle0PLUS r11 = new Regle0PLUS("R11",
            List.of(f("Risque verglas", TypeOperation.EGAL, new Valeur.Booleen(true)),
                    f("Parapluie", TypeOperation.EGAL, new Valeur.Texte("Retourné"))),
            List.of(f("Alerte", TypeOperation.EGAL, new Valeur.Texte("Rester chez soi")),
                    f("Trajet", TypeOperation.EGAL, new Valeur.Texte("Annulé"))));   // 2 conséquents

        List<Regle0PLUS> BR = new LinkedList<>();
        BR.addAll(List.of(r1, r2, r3, r4, r5, r6, r7, r8, r9, r10, r11)); // ordre inversé exprès


        MoteurZEROPLUS moteur = new MoteurZEROPLUS(BR, BF);
        moteur.setNiveauLog(NiveauLog.COMPLET);
        moteur.chainageArriere(f("Alerte", TypeOperation.EGAL, new Valeur.Texte("Rester chez soi")));
    }






}


