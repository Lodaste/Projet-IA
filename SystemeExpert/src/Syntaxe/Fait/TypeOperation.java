package Syntaxe.Fait;

public enum TypeOperation 
{
    SUPERIEUR(">"),
    SUPERIEUREGAL(">="),
    INFERIEUR("<"),
    INFERIEUREGAL("<="),
    EGAL("="),
    DIFFERENT("!=");

    private final String symbole;

    public TypeOperation inverse()
    {
        return switch (this)
        {
            case SUPERIEUR     -> INFERIEUREGAL;
            case SUPERIEUREGAL -> INFERIEUR;
            case INFERIEUR     -> SUPERIEUREGAL;
            case INFERIEUREGAL -> SUPERIEUR;
            case EGAL          -> DIFFERENT;
            case DIFFERENT     -> EGAL;
        };
    }
    
    TypeOperation(String symbole) {
        this.symbole = symbole;
    }

    @Override
    public String toString() {
        return symbole;
    }
}