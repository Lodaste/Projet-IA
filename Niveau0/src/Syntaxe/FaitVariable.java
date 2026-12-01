package Syntaxe;


public record FaitVariable(String mot, boolean VraiOuFaux, String variable)
{
    @Override
    public String toString()
    {
        return VraiOuFaux ? mot : "NON " + mot + " (" + variable + ")";
    }

    public FaitVariable(String mot,String variable)
    {
        this(mot, true,variable);
    }
}
