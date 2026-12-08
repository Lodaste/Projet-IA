package Syntaxe.BaseFait;

import java.util.ArrayList;
import java.util.List;

import Syntaxe.TypeBF;
import Syntaxe.Fait.Fait0;
import Syntaxe.Fait.Fait0PLUS;
import Syntaxe.Fait.Valeur;

public class BaseFait0PLUS implements BaseFait
{
    List<Fait0PLUS> faits;
    TypeBF type;



    
    public BaseFait0PLUS(List<Fait0PLUS> faits, TypeBF type) {
        this.faits = faits;
        this.type = type;
    }

    public BaseFait0PLUS(TypeBF type) {
        faits = new ArrayList<>();
        this.type = type;
    }

    public Fait0PLUS faitFromBF (String mot)
    {
        for (Fait0PLUS fait : faits) 
        {
            if(fait.mot().equals(mot))
                return fait;
        }
        throw new IllegalArgumentException("Mot absent : " + mot); //Si aucun mot n'est trouvé ce n'est pas normal
    }

    public boolean contains(String mot) //retourne Vrai si le mot est dans dans la base de fait
    {
        for (Fait0PLUS fait : faits) {
            if(fait.mot().equals(mot))
                return true;
        }
        return false;
    }

    public void add(Fait0PLUS fait)
    {
        faits.addLast(fait);
    }

    public void setType(TypeBF type)
    {
        this.type = type;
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
        for (Fait0PLUS fait : faits) {
            result += fait.toString() + "\n  ";
        }
        return result += "\n--"+typeS+"--\n";
    }

    public List<Fait0PLUS> getFaits() {
        return faits;
    }

    public boolean belongs(Fait0PLUS but)
    {
        for (Fait0PLUS fait : faits) 
        {
            if(fait.mot().equals(but.mot()))
                return true;
        }
        return false;
    }
    
}
