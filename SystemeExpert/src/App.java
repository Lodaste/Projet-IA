import java.util.List;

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
        System.out.println("\n\n---Chainage avant---\n\n");
        
        System.out.println("\n\n---Chainage arrière---\n\n");
        //TestArriere0();
        System.out.println("\n\n---Chainage arrière---\n\n");

        TestAvant0PLUS();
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





    //(String mot, TypeOperation operation, Valeur valeur, boolean VraiOuFaux) implements Fait
    //Valeur permits Valeur.Entier, Valeur.Booleen, Valeur.Texte, Valeur.Reel
    static void TestAvant0PLUS()
    {
        Fait0PLUS fait1 = new Fait0PLUS("Pluie(mm)", TypeOperation.EGAL, new Valeur.Reel(20.0));
        Fait0PLUS fait2 = new Fait0PLUS("Ciel", TypeOperation.EGAL, new Valeur.Texte("Clair"), false);  
        Fait0PLUS fait3 = new Fait0PLUS("Vent", TypeOperation.EGAL, new Valeur.Booleen(true));
        BaseFait0PLUS BF = new BaseFait0PLUS(TypeBF.FAITS_INITIAUX);
        BF.add(fait1);
        BF.add(fait2);
        BF.add(fait3);
    
        Regle0PLUS regle1 = new Regle0PLUS("R1", List.of(new Fait0PLUS("Pluie(mm)", TypeOperation.SUPERIEUREGAL, new Valeur.Reel(20.0))),
            List.of(new Fait0PLUS("Nécessité Parapluie", TypeOperation.EGAL, new Valeur.Booleen(true))));

        Regle0PLUS regle2 = new Regle0PLUS("R2", List.of(new Fait0PLUS("Nécessité Parapluie", TypeOperation.EGAL, new Valeur.Booleen(true)), 
            new Fait0PLUS("Vent", TypeOperation.EGAL, new Valeur.Booleen(true))),
            List.of(new Fait0PLUS("Parapluie", TypeOperation.EGAL, new Valeur.Texte("Retourné"))));

        Regle0PLUS regle3 = new Regle0PLUS("R3", List.of(new Fait0PLUS("Ciel", TypeOperation.EGAL, new Valeur.Texte("Gris"))),
        List.of(new Fait0PLUS("Pluie(mm)", TypeOperation.EGAL, new Valeur.Reel(20.0))));


        
        List<Regle0PLUS> BR = new LinkedList<>();
        BR.add(regle1);
        BR.add(regle2);
        //BR.add(regle3);
        


        MoteurZEROPLUS moteur = new MoteurZEROPLUS(BR, BF);
        moteur.chainageAvant();
    }
}

