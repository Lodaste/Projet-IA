import java.util.LinkedList;
import java.util.List;

import MOTEURS.MoteurZERO;
import MOTEURS.MoteurZEROPLUS;
import MOTEURS.NiveauLog;
import Syntaxe.TypeBF;
import Syntaxe.BaseFait.BaseFait0PLUS;
import Syntaxe.BaseFait.BaseFaits0;

import Syntaxe.BaseRegle.BaseRegle0PLUS;
import Syntaxe.Fait.Fait0PLUS;
import Syntaxe.Fait.TypeOperation;
import Syntaxe.Fait.Valeur;
import Syntaxe.Regle.Regle0PLUS;

public class App 
{
    static BaseRegle0PLUS baseRegles;
    public static void main(String[] args) throws Exception 
    {
        System.out.println("\n\n---Base de règles 0+ créée---\n\n");
        baseRegles = new BaseRegle0PLUS(
            CreationBaseRegles.creerBaseRegles(CreationBaseRegles.cheminBaseParDefaut())
        );
        System.out.println(baseRegles);


        System.out.println("---Chainage Avant ---");
        TestAvant0PLUS();
        System.out.println("---Chainage Avant ---");

        System.out.println("---Chainage Arrière ---");
        TestArrierre0PLUS();
        System.out.println("---Chainage Arrière ---");
    }


    private static Fait0PLUS f(String mot, TypeOperation op, Valeur v)  { return new Fait0PLUS(mot, op, v); }
    private static Fait0PLUS nf(String mot, TypeOperation op, Valeur v) { return new Fait0PLUS(mot, op, v, false); } // NON
    //(String mot, TypeOperation operation, Valeur valeur, boolean VraiOuFaux) implements Fait
    //Valeur permits Valeur.Entier, Valeur.Booleen, Valeur.Texte, Valeur.Reel
    static void TestAvant0PLUS()
    {
      
        BaseFait0PLUS BF = new BaseFait0PLUS(TypeBF.FAITS_INITIAUX);
        BF.add(f("temperature", TypeOperation.EGAL, new Valeur.Entier(3)));
        BF.add(f("quantite_pluie", TypeOperation.EGAL, new Valeur.Reel(20.0)));
        BF.add(nf("Ciel", TypeOperation.EGAL, new Valeur.Texte("Clair")));          // Ciel != Clair
        BF.add(f("vitesse_vent", TypeOperation.EGAL, new Valeur.Entier(70)));
        BF.add(nf("humidite", TypeOperation.EGAL, new Valeur.Reel(21.5)));          // NON Neige
        BF.add(f("Saison", TypeOperation.EGAL, new Valeur.Texte("Hiver")));
        BF.add(f("Visibilité(km)", TypeOperation.SUPERIEUR, new Valeur.Reel(5.0))); // contrainte

        MoteurZEROPLUS moteur = new MoteurZEROPLUS(baseRegles, BF);

        moteur.setNiveauLog(NiveauLog.COMPLET);
        moteur.chainageAvant();
    }

    static void TestArrierre0PLUS()
    {
      
        BaseFait0PLUS BF = new BaseFait0PLUS(TypeBF.FAITS_INITIAUX);
        BF.add(f("temperature", TypeOperation.EGAL, new Valeur.Entier(3)));
        BF.add(f("quantite_pluie", TypeOperation.EGAL, new Valeur.Reel(20.0)));
        BF.add(nf("Ciel", TypeOperation.EGAL, new Valeur.Texte("Clair")));          // Ciel != Clair
        BF.add(f("vitesse_vent", TypeOperation.EGAL, new Valeur.Entier(70)));
        BF.add(nf("humidite", TypeOperation.EGAL, new Valeur.Reel(21.5)));          // NON Neige
        BF.add(f("Saison", TypeOperation.EGAL, new Valeur.Texte("Hiver")));
        BF.add(f("Visibilité(km)", TypeOperation.SUPERIEUR, new Valeur.Reel(5.0))); // contrainte

        MoteurZEROPLUS moteur = new MoteurZEROPLUS(baseRegles, BF);
        moteur.setNiveauLog(NiveauLog.COMPLET);
        moteur.chainageArriere(f("Alerte", TypeOperation.EGAL, new Valeur.Texte("Rester chez soi")));
    }

}


