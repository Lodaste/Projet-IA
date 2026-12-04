package ZEROPLUS;

public record Fait0PLUS(String mot, TypeOperation operation, Valeur valeur, boolean VraiOuFaux)
{
    public Fait0PLUS(String mot, TypeOperation operation, Valeur valeur)
    {
        this(mot, operation, valeur, true);
    }

    @Override
    public String toString()
    {
        return VraiOuFaux ? mot + " " +operation.toString() +  " " + valeur : "NON " + mot + " " +operation.toString() +  " " + valeur ;
    }
}
