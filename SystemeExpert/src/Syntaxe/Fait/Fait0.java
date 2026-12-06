package Syntaxe.Fait;

public record Fait0(String mot, boolean VraiOuFaux) implements Fait
{
    @Override
    public String toString()
    {
        return VraiOuFaux ? mot : "NON " + mot;
    }

    public Fait0(String mot)
    {
        this(mot, true);
    }
}