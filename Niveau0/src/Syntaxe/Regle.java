package Syntaxe;

import java.util.List;
import java.util.stream.Collectors;


public record Regle(String nom, List<Fait0> antecedent, List<Fait0> consequent) {
    @Override
    public String toString() {
        return nom + ": SI "
            + antecedent.stream().map(Fait0::toString).collect(Collectors.joining(" ET "))
            + " -> "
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