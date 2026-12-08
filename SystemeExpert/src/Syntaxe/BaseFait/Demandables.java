package Syntaxe.BaseFait;

import java.util.HashSet;

public class Demandables 
{
    HashSet<String> demandables;

    public String toString()
    {       
        String result = "--Demandables--\n\n  ";
        for (String demandable : demandables) {
            result += demandable + "\n  ";
        }
        return result += "\n--Demandables--\n";
    }



    public Demandables(HashSet<String> demandables) {
        this.demandables = demandables;
    }

    public HashSet<String> getDemandables() {
        return demandables;
    }

    public void setDemandables(HashSet<String> demandables) {
        this.demandables = demandables;
    }

    
}
