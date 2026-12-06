package Syntaxe.Regle;

import java.util.List;
import java.util.stream.Collectors;

import Syntaxe.Fait.Fait0;


public record Regle0(String nom, List<Fait0> antecedent, List<Fait0> consequent) implements Regle
{
    @Override
    public String toString() {
        return nom + ": SI "
            + antecedent.stream().map(Fait0::toString).collect(Collectors.joining(" ET "))
            + " ALORS "
            + consequent.stream().map(Fait0::toString).collect(Collectors.joining(" ET "));
    }

    public boolean belongsInConsequent(Fait0 but)
    {
        for (Fait0 fait : consequent) 
        {
            if(fait.mot().equals(but.mot()) && fait.VraiOuFaux() == but.VraiOuFaux())
                return true;
        }
        return false;
    }
}