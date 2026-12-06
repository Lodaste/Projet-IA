import java.util.Iterator;
import java.util.List;

import Syntaxe.TypeBF;
import Syntaxe.BaseFait.BaseFait0PLUS;
import Syntaxe.BaseRegle.BaseRegle0PLUS;
import Syntaxe.Fait.Fait0PLUS;
import Syntaxe.Fait.TypeOperation;
import Syntaxe.Fait.Valeur;
import Syntaxe.Regle.Regle0PLUS;

public class MoteurZEROPLUS
{
    BaseRegle0PLUS BR;
    BaseFait0PLUS BF;

    private BaseFait0PLUS demandables; // Faire un type propre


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
        Fait0PLUS f = simplifierBooleen(fait.normaliser());
        Fait0PLUS c = simplifierBooleen(condition.normaliser());

        if (!f.mot().equalsIgnoreCase(c.mot()))
        {
            return false;
        }

        if (!f.valeur().memeFamille(c.valeur()))
        {
            return false;
        }


        Valeur vf = f.valeur();
        Valeur vc = c.valeur();

        // Cas principal : valeur exacte connue (pluie = 40)
        if (f.operation() == TypeOperation.EGAL)
        {
            return vf.evaluer(c.operation(), vc);
        }

        // Le fait est lui-même une contrainte non numérique
        if (!(vf.estNumerique() && vc.estNumerique()))
        {
            return f.operation() == c.operation() && vf.equals(vc);
        }

        // Contrainte vs contrainte (ex : pluie > 50 implique pluie > 30)
        int cmp = vf.comparer(vc);

        return switch (f.operation())
        {
            case SUPERIEUR -> switch (c.operation())
            {
                case SUPERIEUR, SUPERIEUREGAL, DIFFERENT -> cmp >= 0;
                default -> false;
            };
            case SUPERIEUREGAL -> switch (c.operation())
            {
                case SUPERIEUR, DIFFERENT -> cmp > 0;
                case SUPERIEUREGAL        -> cmp >= 0;
                default -> false;
            };
            case INFERIEUR -> switch (c.operation())
            {
                case INFERIEUR, INFERIEUREGAL, DIFFERENT -> cmp <= 0;
                default -> false;
            };
            case INFERIEUREGAL -> switch (c.operation())
            {
                case INFERIEUR, DIFFERENT -> cmp < 0;
                case INFERIEUREGAL        -> cmp <= 0;
                default -> false;
            };
            case DIFFERENT -> c.operation() == TypeOperation.DIFFERENT && cmp == 0;
            case EGAL -> false; // déjà traité plus haut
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
}
