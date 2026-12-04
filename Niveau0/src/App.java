import java.util.List;

import Syntaxe.BaseFaits;
import Syntaxe.Fait0;
import Syntaxe.Regle;
import Syntaxe.TypeBF;

import java.util.LinkedList;

public class App 
{
    public static void main(String[] args) throws Exception 
    {
        System.out.println("\n\n---Chainage avant---\n\n");
        TestAvant0();
        System.out.println("\n\n---Chainage avant---\n\n");
        
        System.out.println("\n\n---Chainage arrière---\n\n");
        TestArriere0();
        System.out.println("\n\n---Chainage arrière---\n\n");
    } 
    
    static void TestAvant0()
    {
        Fait0 fait1 = new Fait0("Il pleut", true);
        Fait0 fait2 = new Fait0("Le ciel est gris", true);  
        Fait0 fait3 = new Fait0("Il y a du vent", false);
        BaseFaits BF = new BaseFaits(TypeBF.FAITS_INITIAUX);
        BF.add(fait1);
        BF.add(fait2);
        BF.add(fait3);
    
        Regle regle1 = new Regle("R1", List.of(new Fait0("Il pleut")), List.of(new Fait0("Prendre un parapluie")));
        Regle regle2 = new Regle("R2", List.of(new Fait0("Prendre un parapluie"), 
            new Fait0("Il y a du vent", true)), List.of(new Fait0("Le parapluie se retournera")));
        Regle regle3 = new Regle("R3", List.of(new Fait0("Le ciel est gris")), List.of(new Fait0("Il va pleuvoir")));
        Regle regle4 = new Regle("R4", List.of(new Fait0("Il pleut")), List.of(new Fait0("Il pleut", false)));
        List<Regle> BR = new LinkedList<>();
        BR.add(regle1);
        BR.add(regle2);
        BR.add(regle3);
        BR.add(regle4);


        MoteurZERO moteur = new MoteurZERO(BR, BF);
        moteur.chainageAvant();
    }
    
    static void TestArriere0()
    {
        BaseFaits BF2 = new BaseFaits(TypeBF.FAITS_INITIAUX);
        
        //Fait faitCielGris = new Fait("Le ciel est gris");
        Fait0 faitCielBleu = new Fait0("Le ciel est bleu", false);
        Fait0 faitSolMouille = new Fait0("Le sol est mouillé");

        //BF2.add(faitCielGris);
        BF2.add(faitCielBleu);
        //BF2.add(faitSolMouille);


        List<Regle> BR2 = new LinkedList<>();
        
        // Regle regle1 = new Regle("R1", List.of(new Fait("Le ciel est gris")), List.of(new Fait("Temps pluvieux")));
        Regle regle1 = new Regle("R1", List.of(new Fait0("Le ciel est bleu", false)), List.of(new Fait0("Temps pluvieux")));
        // Regle regle2 = new Regle("R2", List.of(new Fait("Temps pluvieux"), new Fait("Il a plut hier")), List.of(new Fait("Il pleut")));
        Regle regle2 = new Regle("R2", List.of(new Fait0("Temps pluvieux"), new Fait0("Il a plut hier")), List.of(new Fait0("Il fait sec", false)));
        Regle regle3 = new Regle("R3", List.of(new Fait0("Le sol est mouillé")), List.of(new Fait0("Il a plut hier")));
        
        BR2.add(regle1);
        BR2.add(regle2);
        BR2.add(regle3);
        MoteurZERO moteur2 = new MoteurZERO(BR2, BF2);

        Fait0 but = new Fait0("Il fait sec", false);

        //moteur2.chainageArriere(new Fait("Il pleut"));
        moteur2.chainageArriere(but);
    }
}
