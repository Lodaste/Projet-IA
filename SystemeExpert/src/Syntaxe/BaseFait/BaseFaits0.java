package Syntaxe.BaseFait;

import java.util.ArrayList;
import java.util.List;

import Syntaxe.TypeBF;
import Syntaxe.Fait.Fait0;

public class BaseFaits0  implements BaseFait
{
    List<Fait0> faits;
    TypeBF type;

    public BaseFaits0(List<Fait0> faits, TypeBF type)
    {
        this.faits = faits;
        this.type = type;
    }

    public BaseFaits0(TypeBF type)
    {
        faits = new ArrayList<>();
        this.type = type;
    }

    public void add(Fait0 fait)
    {
        faits.addLast(fait);
    }

    public boolean contains(String mot) //retourne Vrai si le mot est dans dans la base de fait
    {
        for (Fait0 fait : faits) {
            if(fait.mot().equals(mot))
                return true;
        }
        return false;
    }

    public boolean belongs(Fait0 but)
    {
        for (Fait0 fait : faits) 
        {
            if(fait.mot().equals(but.mot()) && fait.VraiOuFaux() == but.VraiOuFaux())
                return true;
        }
        return false;
    }

    public boolean VF (String mot)
    {
        for (Fait0 fait : faits) {
            if(fait.mot().equals(mot))
                return fait.VraiOuFaux();
        }
        return false;
    }

    @Override 
    public String toString()
    {
        String typeS ="";
        switch (type)
        {
            case FAITS_INITIAUX ->  typeS = "Fait initiaux";
            case DEMANDABLES -> typeS = "Demandables";
            case FAITS_FINAUX -> typeS = "Faits finaux";
        
            default -> typeS = "Erreur Type";    
        }
      
            
        String result = "--"+typeS+"--\n\n  ";
        for (Fait0 fait : faits) {
            result += fait.toString() + "\n  ";
        }
        return result += "\n--"+typeS+"--\n";
    }

    public List<Fait0> getFaits()
    {
        return faits;
    }

    public void setType(TypeBF type)
    {
        this.type = type;
    }

}
