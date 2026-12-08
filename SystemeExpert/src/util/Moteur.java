package util;
import java.util.ArrayList;
import java.util.List;

import BaseFaits;
import Syntaxe.*;

public abstract class Moteur {  //differente syntaxe pour les faits
    private List<Regle> BR;
    private BaseFaits BF;
    private ArrayList<Fait> faitsDemandables; //inutile
    private boolean inference;
    private int nbrInf;   

    
    //Constructeurs
    public Moteur(List<Regle> BR, BaseFaits BF) 
    {
        this.BR = BR;
        this.BF = BF;
    }

    public Moteur(List<Regle> BR, BaseFaits BF, ArrayList<Fait> demandables) 
    {
        this.BR = BR;
        this.BF = BF;
        this.faitsDemandables = demandables;
    }

    
    //Methode du cours
    public boolean VF (Fait f) {return BF.VF(f.mot());}

    public boolean VA (String mot, Regle r)
    {
        for (Fait f : r.antecedent()) //Chercher le mot dans les antécédants de la règle
        {
            if (f.mot().equals(mot)) 
                return f.VraiOuFaux(); //Retourner sa valeur
        }
        throw new IllegalArgumentException("Mot absent : " + mot); //Si aucun mot n'est trouvé ce n'est pas normal
    }

    public boolean VC (String mot, Regle r)
    {
        for (Fait f : r.consequent()) //Chercher le mot dans les conséquents de la règle
        {
            if (f.mot().equals(mot)) 
                return f.VraiOuFaux(); //Retourner sa valeur
        }
        throw new IllegalArgumentException("Mot absent : " + mot); //Si aucun mot n'est trouvé ce n'est pas normal
    }

    public abstract void chainageAvant();
    public abstract void chainageArriere(Fait but);

    /*
    public boolean coherence(BaseRegles BR){
        boolean estCoherent = true;
        for(Regle R : BR.getRegles()){
            for(Fait ant : R.antecedent()){
                for(Fait cons : R.consequent()){
                    if(ant.variable != cons.variable){  //il pleut a Angers -> ca glisse a Nantes
                        estCoherent = false;
                    }
                }
            }    
        }
        return estCoherent;
    };
    */
}
