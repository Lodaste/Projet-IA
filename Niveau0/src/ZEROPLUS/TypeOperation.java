package ZEROPLUS;

public enum TypeOperation 
{
    SUPERIEUR(">"),
    SUPERIEUREGAL(">="),
    INFERIEUR("<"),
    INFERIEUREGAL("<="),
    EGAL("="),
    DIFFERENT("!=");

    private final String symbole;

    TypeOperation(String symbole) {
        this.symbole = symbole;
    }

    @Override
    public String toString() {
        return symbole;
    }
}