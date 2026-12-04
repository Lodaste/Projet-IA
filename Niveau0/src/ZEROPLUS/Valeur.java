package ZEROPLUS;

public sealed interface Valeur permits Valeur.Entier, Valeur.Booleen, Valeur.Texte, Valeur.Float
{
    record Entier(int valeur) implements Valeur {}
    record Booleen(boolean vvaleur) implements Valeur {}
    record Texte(String vvaleur) implements Valeur {}
    record Float(float vvaleur) implements Valeur {}
}
