package MOTEURS;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

import Syntaxe.TypeBF;
import Syntaxe.BaseFait.BaseFait0PLUS;
import Syntaxe.BaseFait.Demandables;
import Syntaxe.BaseRegle.BaseRegle0PLUS;
import Syntaxe.Fait.Fait0PLUS;
import Syntaxe.Fait.TypeOperation;
import Syntaxe.Fait.Valeur;
import Syntaxe.Regle.Regle0PLUS;

public class MoteurZEROPLUS
{
    BaseRegle0PLUS BR;
    BaseFait0PLUS BF;

    private Demandables demandables; // Faire un type propre


    public MoteurZEROPLUS(List<Regle0PLUS> BR, BaseFait0PLUS BF) 
    {
        this.BR = new BaseRegle0PLUS(BR); //A faire proprement avec les paquets de règles
        this.BF = BF;
        demandables = new Demandables(null);
    }

    /**
     * @param faitConnu Un fait qu'on prend comme base
     * @param faitAProuver Un fait qu'on veut démontrer
     * @return Vrai si le fait connu garantit le fait à prouver (antécédent, but ou conséquent). Faux si ce dernier est faux ou simplement incertain.
     */
    public static boolean implique(Fait0PLUS faitConnu, Fait0PLUS faitAProuver)
    {
        //Normaliser les faits
        Fait0PLUS faitConnuNormalise = simplifierBooleen(faitConnu.normaliser());
        Fait0PLUS faitAProuverNormalise = simplifierBooleen(faitAProuver.normaliser());

        //Vérifier le mot
        if (!faitConnuNormalise.mot().equalsIgnoreCase(faitAProuverNormalise.mot()))
        {
            return false;
        }

        //Vérifier la sorte de valeur : Booléen, text, et (Entier | Réel)
        if (!faitConnuNormalise.valeur().memeFamille(faitAProuverNormalise.valeur()))
        {
            return false;
        }

        //Alors Seulement on peut considérer la valeur
        Valeur valNormaleFaitConnu = faitConnuNormalise.valeur();
        Valeur valNormaleFaitAProuver = faitAProuverNormalise.valeur();

        // Cas principal (faitConnu = unTruc) : valeur exacte connue (pluie(mm) = 20)
        if (faitConnuNormalise.operation() == TypeOperation.EGAL)
        {   //On veut savoir faitAProuver = autreTruc | faitAProuver > autreTruc ...
            //Et on retourne le résultat avec 
            return valNormaleFaitConnu.evaluer(faitAProuverNormalise.operation(), valNormaleFaitAProuver);
        }

        // faitConnu plus une valeur exacte ni un nombre
        if (!(valNormaleFaitConnu.estNumerique() && valNormaleFaitAProuver.estNumerique()))
        {
            return faitConnuNormalise.operation() == faitAProuverNormalise.operation() && valNormaleFaitConnu.equals(valNormaleFaitAProuver);
            //Si c'est le même opérateur pour les deux on vérifie si c'est la même valeur
            // Oui age > beaucoup . Oui age > beaucoup renvoie Vrai 
        }


        // Contrainte vs contrainte (ex : pluie > 50 implique pluie > 30)
        double a = valNormaleFaitConnu.enDouble();
        double b = valNormaleFaitAProuver.enDouble();

        //Couverture du reste des situations numériques
        return switch (faitConnuNormalise.operation())
        {
            case SUPERIEUR -> switch (faitAProuverNormalise.operation())
            {
                case SUPERIEUR, SUPERIEUREGAL, DIFFERENT -> a >= b;
                default -> false;
            };
            case SUPERIEUREGAL -> switch (faitAProuverNormalise.operation())
            {
                case SUPERIEUR, DIFFERENT -> a > b;
                case SUPERIEUREGAL -> a >= b;
                default -> false;
            };
            case INFERIEUR -> switch (faitAProuverNormalise.operation())
            {
                case INFERIEUR, INFERIEUREGAL, DIFFERENT -> a <= b;
                default -> false;
            };
            case INFERIEUREGAL -> switch (faitAProuverNormalise.operation())
            {
                case INFERIEUR, DIFFERENT -> a < b;
                case INFERIEUREGAL -> a <= b;
                default -> false;
            };
            case DIFFERENT -> faitAProuverNormalise.operation() == TypeOperation.DIFFERENT && a == b;
            case EGAL -> false;
            };
    }

    /**
     * @see satisfait ne gérait pas correctement les NON X != Booléen
     * @param f un fait
     * @return soit le fait tel quel; soit si l'opération est != sur un booléen, renvoie son inverse
     */
    private static Fait0PLUS simplifierBooleen(Fait0PLUS f)
    {
        if (f.valeur() instanceof Valeur.Booleen b && f.operation() == TypeOperation.DIFFERENT)
        {
            return new Fait0PLUS(f.mot(), TypeOperation.EGAL, new Valeur.Booleen(!b.valeur()));
        }
        return f;
    }
    
    //Peuvent être déclarés dans chainage avant mais ici pour rester cohérent avec l'exemple du cours
    private boolean inference;
    private int nbrInf;

    /**
     * Fonction principale de chainage avant
     * Toute les règles sont explorées, si une est appliqué elle est sortie, ses conséquents ajoutés à la BF.
     * Puis si au moins une règle a été déclenché on recommence jusqu'à ce qu'il n'y est plus de règle ou plus aucun déclenchement
     */
    public void chainageAvant()
    {
        BF.setType(TypeBF.FAITS_INITIAUX);
        log(NiveauLog.NORMAL, "---- Faits initiaux\n" + BF);
        log(NiveauLog.NORMAL, "---- Règles\n" + BR);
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
                    if (declenchable)
                    {
                        if(!BF.contains(fait.mot()) || !implique(BF.faitFromBF(fait.mot()), fait))
                            declenchable = false;   
                    }       
                }

                if (declenchable)
                {
                    log(NiveauLog.COMPLET, regle + " déclenchée");
                    for (Fait0PLUS fait : regle.consequent())  //Ajout des conséquents dans la base de fait
                    {
                        BF.add(fait);
                        log(NiveauLog.COMPLET, "   + " + fait);
                    }
                    
                    iterator.remove(); //retirer la règle courante si déclenchée

                    inference = true;
                    
                    ++ nbrInf;
                }

            }
        }

        BF.setType(TypeBF.FAITS_FINAUX);
        log(NiveauLog.AUCUN, "---- Faits finaux\n" + BF);
        log(NiveauLog.COMPLET, nbrInf + " règle(s) déclenchée(s)");
    }

    /**
     * Fonction principale appellant les méchanismes du chainage arrière.
     * @param but Fait que l'on veut déduire des règles et de la BF
     */
    public void chainageArriere(Fait0PLUS but)
    {
        log(NiveauLog.NORMAL, BF.toString());
        log(NiveauLog.NORMAL, BR.toString());
        demandables.setDemandables(new HashSet<>(faitsDemandables()));
        log(NiveauLog.NORMAL, demandables.toString());

        log(NiveauLog.NORMAL, "  --> On veut prouver : " + but.toString());

        if(demo(but))
           log(NiveauLog.AUCUN, "Le fait " + but.toString() + " est bien déductible"); 
        else
            log(NiveauLog.AUCUN, "Le fait " + but.toString() + " n'a pas pu être déduis"); 
    }

    /**
     * Fonction principale du chainage arrière.
     * En partant du but on regarde s'il est dans la BF et s'il permet de déduire le but
     * @param but
     * @return
     */
    private boolean demo(Fait0PLUS but)
    {
        log(NiveauLog.COMPLET, "? " + but);

        profondeur++;
        boolean dem = false;

        //Premier cas évident
        dem = conditionVraie(but); // un fait de la BF implique déjà le but -> vrai sinon faux
        if (dem) log(NiveauLog.COMPLET, "déjà établi par la BF");

        //Deuxième cas : le but peut être déduit des règles (BR) à partir de la BF
        for (Regle0PLUS regle : BR.getRegles()) //pour toute règle qui appartient à la BR
        {
            if (peutConclure(regle, but)) // Un conséquent de la règle courante implique le but
            {   log(NiveauLog.COMPLET, "essai avec " + regle);
                //TANT que dem = faux : dem <-VERIF
                // On s'arrête dès qu'une règle a prouvé le but (dem = vrai)
                if(!dem)
                {
                    dem = verif(regle.antecedent());
                    log(NiveauLog.COMPLET, "prouvé : " + but);
                }
            }
            
        }
        

        //*Troisième cas : sinon : voir si b est demandable */
        if(!dem && demandables.getDemandables().contains(but.mot())) //-Si le but est dans les demandables
        {//Plus des faits mais des mots (par rapport au niveau 0) donc ->
            demandables.getDemandables().remove(but.mot());          // ne jamais redemander
            Fait0PLUS reponse = question(but.mot());
            if (reponse != null)
                BF.add(reponse);

            return conditionVraie(but); 
        }

        // But prouvé (cas 1 ou 2) : on le mémorise dans la BF
        if(dem)
            BF.add(but);
        log(NiveauLog.COMPLET, (dem ? "✔ " : "✘ ") + but);
        return dem;
    }

    /**
     * Base récursif du chainage arrière
     * Vérifie que tous les faits de la liste sont prouvables (ET logique).
     * S'arrête au premier échec : les antécédents suivants ne sont pas démontrés
     * @return si on a pu déduire un but / sous but
     */
    private boolean verif(List<Fait0PLUS> B)
    {
        boolean verite = true;

        for (Fait0PLUS fait : B)
        {
            if (verite) // dès qu'un fait est faux, on ne cherche pas à démontrer les suivants
            {
                verite = demo(fait);
            }
        }
        return verite;
    }

    private final Scanner clavier = new Scanner(System.in);

    /**
     * Demande à l'utilisateur la valeur d'un mot (niveau 0+ : on demande la valeur,
     * pas la vérité d'un fait).
     * @return le fait "mot = valeur", ou null si l'utilisateur ne répond rien.
     */
    private Fait0PLUS question(String mot)
    {
        System.out.print("Connaissez-vous la valeur de \"" + mot + "\" ? (oui/non) ");
        if (!clavier.nextLine().trim().equalsIgnoreCase("oui"))
            return null; // l'utilisateur ne sait pas : rien n'est ajouté à la BF

        System.out.print("Saisissez la valeur exacte que vous voulez attribuer au fait " + mot + " : ");
        String saisie = clavier.nextLine().trim();
        if (saisie.isEmpty())
            return null; // il a dit oui mais n'a rien saisi : on traite comme "inconnu"

        return new Fait0PLUS(mot, TypeOperation.EGAL, parserValeur(saisie));
    }

    /**
     * Devine le type de la saisie, dans cet ordre :
     * booléen (oui/non/true/false), entier, réel, puis texte par défaut.
     * @return la valeur
     */
    private Valeur parserValeur(String s)
    {
        if (s.equalsIgnoreCase("oui") || s.equalsIgnoreCase("true"))  return new Valeur.Booleen(true);
        if (s.equalsIgnoreCase("non") || s.equalsIgnoreCase("false")) return new Valeur.Booleen(false);
        try { return new Valeur.Entier(Integer.parseInt(s)); }    catch (NumberFormatException e) {} // pas un entier : on essaie la suite
        try { return new Valeur.Reel(Double.parseDouble(s)); }    catch (NumberFormatException e) {} // pas un réel : ce sera du texte
        return new Valeur.Texte(s);
    }

    /**
     * @return les mots à demander à l'utilisateur : ceux qui apparaissent dans
     * un antécédent, qu'aucune règle ne conclut et que la BF ne connaît pas encore.
     */
    public HashSet<String> faitsDemandables()
    {
        HashSet<String> demandables = new HashSet<>();
        boolean estConsequence = false; // vrai si le mot est déductible (règle) ou déjà connu (BF)
        ArrayList<Fait0PLUS> antecedents = new ArrayList<>();

        // Rassemble les antécédents de toutes les règles
        for(Regle0PLUS regle : BR.getRegles())
        {
            for (Fait0PLUS fait : regle.antecedent())
            {
                antecedents.add(fait);
            }
        }

        for (Fait0PLUS fait : antecedents)
        {
            // Le mot est-il conclu par une règle, ou déjà présent dans la BF ?
            for(Regle0PLUS regle : BR.getRegles())
            {
                if(regle.belongsInConsequent(fait) || BF.belongs(fait))
                estConsequence = true;
            }
            // Ni déductible ni connu : seul l'utilisateur peut le fournir
            if(!estConsequence)
                demandables.add(fait.mot()); // HashSet : un mot n'est ajouté qu'une fois
            estConsequence = false;
        }
        return demandables;
    }

    /**
     * @return vrai si au moins un fait de la BF implique la condition
     * (ex : la BF contient "pluie = 40", la condition est "pluie > 30").
     * Les faits sont testés un par un, sans être combinés entre eux.
     */
    private boolean conditionVraie(Fait0PLUS condition)
    {
        for (Fait0PLUS connu : BF.getFaits()) // à adapter à ta BaseFait0PLUS
        {
            if (implique(connu, condition))
            {
                return true;
            }
        }
        return false;
    }

    /**
     * @return Vrai si la règle peut produire le but : un de ses conséquents implique le but
     * (ex : conséquent "pluie = 40", but "pluie > 30").
     * Ne vérifie pas les antécédents de la règle : c'est le rôle de verif.
     */
    private boolean peutConclure(Regle0PLUS regle, Fait0PLUS but)
    {
        for (Fait0PLUS cons : regle.consequent())
        {
            if (implique(cons, but))
                return true;
        }
        return false;
    }


    private NiveauLog niveauLog = NiveauLog.NORMAL;
    private int profondeur = 0; // pour indenter la trace du chaînage arrière

    public void setNiveauLog(NiveauLog niveau) { this.niveauLog = niveau; }

    /** Affiche le message si le niveau choisi est au moins égal à `minimum`. */
    private void log(NiveauLog minimum, String message)
    {
        if (niveauLog.compareTo(minimum) >= 0)   // AUCUN < NORMAL < COMPLET
            System.out.println("  ".repeat(profondeur) + message);
    }
}
