package MOTEURS;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

import Syntaxe.TypeBF;
import Syntaxe.BaseFait.BaseFaits0;
import Syntaxe.BaseRegle.BaseRegle0;
import Syntaxe.Fait.Fait0;
import Syntaxe.Regle.Regle0;
public class MoteurZERO
{
    public MoteurZERO(List<Regle0> BR, BaseFaits0 BF) 
    {
        this.BR = new BaseRegle0(BR); //A faire proprement avec les paquets de règles
        this.BF = BF;
    }

   BaseRegle0 BR;
    BaseFaits0 BF;

    BaseFaits0 demandables; // Faire un type propre


    public boolean VF (Fait0 f) {return BF.VF(f.mot());}

    public boolean VA (String mot, Regle0 r)
    {
        for (Fait0 f : r.antecedent()) //Chercher le mot dans les antécédants de la règle
        {
            if (f.mot().equals(mot)) 
                return f.VraiOuFaux(); //Retourner sa valeur
        }
        throw new IllegalArgumentException("Mot absent : " + mot); //Si aucun mot n'est trouvé ce n'est pas normal
    }

    public boolean VC (String mot, Regle0 r)
    {
        for (Fait0 f : r.consequent()) //Chercher le mot dans les conséquents de la règle
        {
            if (f.mot().equals(mot)) 
                return f.VraiOuFaux(); //Retourner sa valeur
        }
        throw new IllegalArgumentException("Mot absent : " + mot); //Si aucun mot n'est trouvé ce n'est pas normal
    }

    boolean inference;
    int nbrInf;

    public void chainageAvant()
    {
        BF.setType(TypeBF.FAITS_INITIAUX);
        System.out.println(BF.toString());
        System.out.println(BR.toString());
        inference = true;
        nbrInf = 0;
        Regle0 regle;
        while (inference)
        {
            inference = false;
            Iterator<Regle0> iterator = BR.getRegles().iterator(); //Utilisation Iterator car possible suppression d'une règle de la BR plus tard

            while (iterator.hasNext()) 
            {
                regle = iterator.next();
                boolean declenchable = true; //règle déclenchable ?

                for (Fait0 fait : regle.antecedent()) 
                {
                    if (declenchable) 
                    {
                        if(BF.contains(fait.mot()) && (VF(fait) != VA(fait.mot(), regle)) || (!BF.contains(fait.mot()))) 
                           // !BF.contains(fait.mot()) || VF(fait) != VA(fait.mot(), regle)
                            declenchable = false;   
                    }       
                }

                if (declenchable)
                {
                    for (Fait0 fait : regle.consequent())  //Ajout des conséquents dans la base de fait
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
        System.out.println(BF.toString());

    }

    public void chainageArriere(Fait0 but)
    {
        System.out.println(BF.toString());
        System.out.println(BR.toString());
        demandables = new BaseFaits0(faitsDemandables(), TypeBF.DEMANDABLES);
        System.out.println(demandables.toString());

        System.out.println("  --> On veut prouver : " + but.toString());

        if(demo(but))
            System.out.println("Le fait " + but.toString() + " est bien déductible"); 
        else
            System.out.println("Le fait " + but.toString() + " n'a pas pu être déduis");  
    }

    private boolean demo(Fait0 but)
    {
        boolean dem = false;

        //*Premier cas évident
        dem = BF.belongs(but); // Si le but est dans la BF -> vrai sinon faux

        //*Deuxième cas : rechercher si b détectible à partir de BR UNION BF
        for (Regle0 regle : BR.getRegles()) //pour tout r qui appartient à la BR
        {
            if (regle.belongsInConsequent(but)) // et b qui appartient aux Conséquents de la règle courante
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
        {
            dem = question(but);
        }


        if(dem)
            BF.add(but);
        
        return dem;
    }


    private boolean verif(List<Fait0> B)
    {
        
        boolean verite = true;

        for (Fait0 fait : B) 
        {
            if (verite)
            {
                verite = demo(fait);
            }
                
        }
        return verite;
    }
    // À déclarer une seule fois dans la classe
private static final Scanner scanner = new Scanner(System.in);

private boolean question(Fait0 but)
{
    while (true)
    {
        System.out.print("Quelle valeur apportez-vous au fait " + but.toString() + " ? Vrai (1) ou Faux (0) ? ");

        if (!scanner.hasNextLine())
        {
            System.out.println("Erreur lors de la demande, la valeur du fait a été attribuée à Faux");
            return false;
        }

        String saisie = scanner.nextLine().trim();

        switch (saisie.toLowerCase())
        {
            case "1": case "vrai": case "true":
                return true;
            case "0": case "faux": case "false":
                return false;
            default:
                System.out.println("Saisie invalide, merci de répondre par 1 ou 0.");
        }
    }
}

    public ArrayList<Fait0> faitsDemandables() 
    {
        ArrayList<Fait0> demandables = new ArrayList<>();
        boolean estConsequence = false;
        ArrayList<Fait0> antecedents = new ArrayList<>();

        for(Regle0 regle : BR.getRegles())
        {
            for (Fait0 fait : regle.antecedent())
            {
                antecedents.add(fait);
            }
        }

        for (Fait0 fait : antecedents) 
        {
            for(Regle0 regle : BR.getRegles()) 
            {
                if(regle.belongsInConsequent(fait) || BF.belongs(fait)) 
                estConsequence = true;
            }
            if(!estConsequence) 
                demandables.add(fait);
            estConsequence = false;
        }
        return demandables;
    }


}
