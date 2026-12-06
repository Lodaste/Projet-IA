package Syntaxe.BaseRegle;

import java.util.List;

import Syntaxe.Regle.Regle0;

public class BaseRegle0 implements BaseRegle
{
    List<Regle0> regles;

    public BaseRegle0 (List<Regle0> regles)
    {
        this.regles = regles;
    }

    @Override 
    public String toString()
    {
        String result ="--Règles--\n\n";

        for (Regle0 regle : regles) 
        {
            result += regle.toString()+"\n";
        }

        return result += "\n--Règles--\n";
    }
    
    public List<Regle0> getRegles()
    {
        return regles;
    }
}
