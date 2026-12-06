package Syntaxe.BaseRegle;

import java.util.List;
import Syntaxe.Regle.Regle0PLUS;

public class BaseRegle0PLUS implements BaseRegle
{
    List<Regle0PLUS> regles;

    public BaseRegle0PLUS(List<Regle0PLUS> regles) 
    {
        this.regles = regles;
    }

    public List<Regle0PLUS> getRegles()
    {
        return regles;
    }

    @Override 
    public String toString()
    {
        String result ="--Règles--\n\n";

        for (Regle0PLUS regle : regles) 
        {
            result += regle.toString()+"\n";
        }

        return result += "\n--Règles--\n";
    }

    
}
