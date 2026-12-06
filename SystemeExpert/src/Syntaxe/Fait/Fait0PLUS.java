package Syntaxe.Fait;



public record Fait0PLUS(String mot, TypeOperation operation, Valeur valeur, boolean VraiOuFaux) implements Fait
{
    public Fait0PLUS(String mot, TypeOperation operation, Valeur valeur)
    {
        this(mot, operation, valeur, true);
    }

    /** Forme canonique : VraiOuFaux toujours à true. */
    public Fait0PLUS normaliser()
    {
        return VraiOuFaux ? this : new Fait0PLUS(mot, operation.inverse(), valeur, true);
    }

    public boolean equivaut(Fait0PLUS autre)
    {
        return normaliser().equals(autre.normaliser());
    }

    @Override
    public String toString()
    {
        return VraiOuFaux ? mot + " " +operation.toString() +  " " + valeur : "NON " + mot + " " +operation.toString() +  " " + valeur ;
    }
}
