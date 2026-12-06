package Syntaxe.Fait;

public sealed interface Valeur permits Valeur.Entier, Valeur.Booleen, Valeur.Texte, Valeur.Reel
{
    record Entier(int valeur) implements Valeur {
        @Override
        public String toString() {
            return String.valueOf(valeur);
        }
    }

    record Booleen(boolean valeur) implements Valeur {
        @Override
        public String toString() {
            return String.valueOf(valeur);
        }
    }

    record Texte(String valeur) implements Valeur {
        @Override
        public String toString() {
            return valeur;
        }
    }

    record Reel(double valeur) implements Valeur {
        @Override
        public String toString() {
            return String.valueOf(valeur);
        }
    }

    default int comparer(Valeur autre)
    {
        if (this.estNumerique() && autre.estNumerique())
        {
            return Double.compare(this.enDouble(), autre.enDouble());
        }
        throw new IllegalArgumentException("Comparaison d'ordre impossible : " + this + " / " + autre);
    }

    default double enDouble()
    {
        return switch (this)
        {
            case Entier e -> e.valeur();
            case Reel r  -> r.valeur();
            default -> throw new IllegalStateException("Valeur non numérique : " + this);
        };
    }

    /** Évalue : this <op> ref */
    default boolean evaluer(TypeOperation op, Valeur ref)
    {
        // Booleen / Texte (ou types mélangés) : seulement = et !=
        if (!(this.estNumerique() && ref.estNumerique()))
        {
            return switch (op)
            {
                case EGAL      -> this.equals(ref);
                case DIFFERENT -> !this.equals(ref);
                default        -> false; // < > <= >= n'ont pas de sens ici
            };
        }

        int c = this.comparer(ref);
        return switch (op)
        {
            case SUPERIEUR     -> c > 0;
            case SUPERIEUREGAL -> c >= 0;
            case INFERIEUR     -> c < 0;
            case INFERIEUREGAL -> c <= 0;
            case EGAL          -> c == 0;
            case DIFFERENT     -> c != 0;   
        };
    }


    
    default boolean memeFamille(Valeur autre)
    {
        if (this.estNumerique() && autre.estNumerique()) return true;
        return this.getClass() == autre.getClass();
    }
    default boolean estNumerique() { return this instanceof Entier || this instanceof Reel; }
}
