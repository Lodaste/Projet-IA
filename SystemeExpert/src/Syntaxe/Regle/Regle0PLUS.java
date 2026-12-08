package Syntaxe.Regle;

import java.util.List;
import java.util.stream.Collectors;

import Syntaxe.Fait.Fait0;
import Syntaxe.Fait.Fait0PLUS;

public record Regle0PLUS (String nom, List<Fait0PLUS> antecedent, List<Fait0PLUS> consequent) implements Regle
{
    @Override
    public String toString() {
        return nom + ": SI "
            + antecedent.stream().map(Fait0PLUS::toString).collect(Collectors.joining(" ET "))
            + " ALORS "
            + consequent.stream().map(Fait0PLUS::toString).collect(Collectors.joining(" ET "));
    }

    public boolean belongsInConsequent(Fait0PLUS but)
    {
        for (Fait0PLUS fait : consequent) 
        {
            if(fait.mot().equals(but.mot()))
                return true;
        }
        return false;
    }
}
