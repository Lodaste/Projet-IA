import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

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

public class MoteurZEROPLUS
{
    BaseRegle0PLUS BR;
    BaseFait0PLUS BF;

    private HashSet<String> demandables; // Faire un type propre


    public MoteurZEROPLUS(List<Regle0PLUS> BR, BaseFait0PLUS BF) 
    {
        this.BR = new BaseRegle0PLUS(BR); //A faire proprement avec les paquets de règles
        this.BF = BF;
    }

    private static Fait0PLUS simplifierBooleen(Fait0PLUS f)
    {
        if (f.valeur() instanceof Valeur.Booleen b && f.operation() == TypeOperation.DIFFERENT)
        {
            return new Fait0PLUS(f.mot(), TypeOperation.EGAL, new Valeur.Booleen(!b.valeur()));
        }
        return f;
    }
    

    /** Vrai si le fait connu garantit la condition. */
    public static boolean satisfait(Fait0PLUS fait, Fait0PLUS condition)
    {
        //Normaliser les faits
        Fait0PLUS f = simplifierBooleen(fait.normaliser());
        Fait0PLUS c = simplifierBooleen(condition.normaliser());

        //Vérifier le mot
        if (!f.mot().equalsIgnoreCase(c.mot()))
        {
            return false;
        }

        //Vérifier la sorte de valeur : Booléen, text, et (Entier | Réel)
        if (!f.valeur().memeFamille(c.valeur()))
        {
            return false;
        }

        //Alors Seulement on peut considérer la valeur
        Valeur vf = f.valeur();
        Valeur vc = c.valeur();

        // Cas principal (Fait = unTruc) : valeur exacte connue (pluie(mm) = 20)
        if (f.operation() == TypeOperation.EGAL)
        {   //On veut savoir condition = autreTruc | condition > autreTruc ...
            //Et on retourne le résultat avec 
            return vf.evaluer(c.operation(), vc);
        }

        // Fait plus une valeur exacte ni un nombre
        if (!(vf.estNumerique() && vc.estNumerique()))
        {
            return f.operation() == c.operation() && vf.equals(vc);
            //Si c'est le même opérateur pour les deux on vérifie si c'est la même valeur
            // Oui age > beaucoup . Oui age > beaucoup renvoie Vrai 
        }


        // Contrainte vs contrainte (ex : pluie > 50 implique pluie > 30)
        double a = vf.enDouble();
        double b = vc.enDouble();

        return switch (f.operation())
        {
            case SUPERIEUR -> switch (c.operation())
            {
                case SUPERIEUR, SUPERIEUREGAL, DIFFERENT -> a >= b;
                /*                      Exemple
                    Fait connu	Condition	Raisonnement	                                Transposition	Résultat
                    x > 20	    x != 20	    20 est exclu, donc x ne peut pas valoir 20	    20 >= 20	    Vrai
                    x > 20	    x != 10	    10 est exclu, donc x ne peut pas valoir 10	    20 >= 10	    Vrai
                    x > 20	    x != 30	    30 est permis, donc x peut valoir 30 ou non	    20 >= 30	Incertain/Faux
                */
                default -> false;
            };
            case SUPERIEUREGAL -> switch (c.operation())
            {
                case SUPERIEUR, DIFFERENT -> a > b;
                case SUPERIEUREGAL -> a >= b;
                default -> false;
            };
            case INFERIEUR -> switch (c.operation())
            {
                case INFERIEUR, INFERIEUREGAL, DIFFERENT -> a <= b;
                default -> false;
            };
            case INFERIEUREGAL -> switch (c.operation())
            {
                case INFERIEUR, DIFFERENT -> a < b;
                case INFERIEUREGAL -> a <= b;
                default -> false;
            };
            case DIFFERENT -> c.operation() == TypeOperation.DIFFERENT && a == b;
            case EGAL -> false;
            };
    }
    
    private boolean inference;
    private int nbrInf;

    public void chainageAvant()
    {
        BF.setType(TypeBF.FAITS_INITIAUX);
        System.out.println(BF.toString());
        System.out.println(BR.toString());
        inference = true;
        nbrInf = 0;
        Regle0PLUS regle;
        while (inference)
        {
            inference = false;
            Iterator<Regle0PLUS> iterator = BR.getRegles().iterator(); //Utilisation Iterator car possible suppression d'une règle de la BR plus tard

            while (iterator.hasNext()) 
            {
                regle = iterator.next();
                boolean declenchable = true; //règle déclenchable ?

                for (Fait0PLUS fait : regle.antecedent()) 
                {
                    if (declenchable) //----------------------
                    {
                        if(!BF.contains(fait.mot()) || !satisfait(BF.faitFromBF(fait.mot()), fait))
                            declenchable = false;   
                    }       
                }

                if (declenchable)
                {
                    for (Fait0PLUS fait : regle.consequent())  //Ajout des conséquents dans la base de fait
                    {
                        BF.add(fait);
                    }
                    
                    iterator.remove(); //retirer la règle courante si déclenchée

                    inference = true;
                    
                    ++ nbrInf;
                }

            }
        }

        BF.setType(TypeBF.FAITS_FINAUX);
        System.out.println("----\n" +BF.toString());

    }

    public void chainageArriere(Fait0PLUS but)
    {
        System.out.println(BF.toString());
        System.out.println(BR.toString());
        demandables = new HashSet<>(faitsDemandables());
        System.out.println(demandables.toString());

        System.out.println("  --> On veut prouver : " + but.toString());

        if(demo(but))
            System.out.println("Le fait " + but.toString() + " est bien déductible"); 
        else
            System.out.println("Le fait " + but.toString() + " n'a pas pu être déduis"); 
    }

    private boolean demo(Fait0PLUS but)
    {
        boolean dem = false;

        //*Premier cas évident
        dem = conditionVraie(but); // Si le but est dans la BF -> vrai sinon faux

        //*Deuxième cas : rechercher si b détectible à partir de BR UNION BF
        for (Regle0PLUS regle : BR.getRegles()) //pour tout r qui appartient à la BR
        {
            if (peutConclure(regle, but)) // et b qui appartient aux Conséquents de la règle courante
            {
                //TANT que dem = faux : dem <-VERIF
                if(!dem)
                {
                    dem = verif(regle.antecedent());
                }
            }
        }

        //*Troisième cas : sinon : voir si b est demandable */
        if(!dem && demandables.contains(but.mot())) //-Si le but est dans les demandables
        {//Plus des faits mais des mots (par rapport au niveau 0) donc ->
            demandables.remove(but.mot());          // ne jamais redemander
            Fait0PLUS reponse = question(but.mot());
            if (reponse != null)
                BF.add(reponse);
            return conditionVraie(but); 
        }


        if(dem)
            BF.add(but);
        
        return dem;
    }

    private boolean verif(List<Fait0PLUS> B)
    {
        
        boolean verite = true;

        for (Fait0PLUS fait : B) 
        {
            if (verite)
            {
                verite = demo(fait);
            }
                
        }
        return verite;
    }

    private final Scanner clavier = new Scanner(System.in);

private Fait0PLUS question(String mot)
{
    System.out.print(mot + " ? ");
    String saisie = clavier.nextLine().trim();
    if (saisie.isEmpty())
        return null; // l'utilisateur ne sait pas

    return new Fait0PLUS(mot, TypeOperation.EGAL, parserValeur(saisie));
}

private Valeur parserValeur(String s)
{
    if (s.equalsIgnoreCase("oui") || s.equalsIgnoreCase("true"))  return new Valeur.Booleen(true);
    if (s.equalsIgnoreCase("non") || s.equalsIgnoreCase("false")) return new Valeur.Booleen(false);
    try { return new Valeur.Entier(Integer.parseInt(s)); }    catch (NumberFormatException e) {}
    try { return new Valeur.Reel(Double.parseDouble(s)); }    catch (NumberFormatException e) {}
    return new Valeur.Texte(s);
}

    public HashSet<String> faitsDemandables() 
    {
        HashSet<String> demandables = new HashSet<>();
        boolean estConsequence = false;
        ArrayList<Fait0PLUS> antecedents = new ArrayList<>();

        for(Regle0PLUS regle : BR.getRegles())
        {
            for (Fait0PLUS fait : regle.antecedent())
            {
                antecedents.add(fait);
            }
        }

        for (Fait0PLUS fait : antecedents) 
        {
            for(Regle0PLUS regle : BR.getRegles()) 
            {
                if(regle.belongsInConsequent(fait) || BF.belongs(fait)) 
                estConsequence = true;
            }
            if(!estConsequence) 
                demandables.add(fait.mot());
            estConsequence = false;
        }
        return demandables;
    }

    private boolean conditionVraie(Fait0PLUS condition)
    {
        for (Fait0PLUS connu : BF.getFaits()) // à adapter à ta BaseFait0PLUS
        {
            if (satisfait(connu, condition))
            {
                return true;
            }
        }
        return false;
    }

    private boolean peutConclure(Regle0PLUS regle, Fait0PLUS but)
    {
        for (Fait0PLUS cons : regle.consequent())
        {
            if (satisfait(cons, but))
                return true;
        }
        return false;
    }


                //if(regle.belongsInConsequent(fait) || BF.belongs(fait)) 
                //estConsequence = true;
}
