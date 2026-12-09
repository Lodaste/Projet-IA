import Syntaxe.Fait.Fait0PLUS;


import MOTEURS.MoteurZEROPLUS;
import Syntaxe.Fait.TypeOperation;
import Syntaxe.Fait.Valeur;


public class Tests
{
    public static void main(String[] args) throws Exception 
    {
        TestImplique();
    }

    private static Fait0PLUS f(String mot, TypeOperation op, Valeur v) { return new Fait0PLUS(mot, op, v); }
    private static Fait0PLUS nf(String mot, TypeOperation op, Valeur v) { return new Fait0PLUS(mot, op, v, false); } // NON
    
    private static Valeur n(int v)       { return new Valeur.Entier(v); }
    private static Valeur r(double v)    { return new Valeur.Reel(v); }
    private static Valeur t(String v)    { return new Valeur.Texte(v); }
    private static Valeur b(boolean v)   { return new Valeur.Booleen(v); }

    private static int echecs = 0;

    private static void verifier(String description, boolean attendu, Fait0PLUS connu, Fait0PLUS vise)
    {
        boolean obtenu = MoteurZEROPLUS.implique(connu, vise);
        if (obtenu != attendu) echecs++;
        System.out.println((obtenu == attendu ? "OK     " : "ÉCHEC  ")
            + description + "   [" + connu + "  =>  " + vise + "]   attendu=" + attendu + ", obtenu=" + obtenu);
    }

    static void TestImplique()
    {
        TypeOperation 
        EGAL = TypeOperation.EGAL, 
        DIFF = TypeOperation.DIFFERENT,
        SUP = TypeOperation.SUPERIEUR, 
        SUPEG = TypeOperation.SUPERIEUREGAL,
        INF = TypeOperation.INFERIEUR, 
        INFEG = TypeOperation.INFERIEUREGAL;

        System.out.println("--- A. Valeur exacte connue ---");
        verifier("40 > 30",                 true,  f("pluie", EGAL, n(40)),  f("pluie", SUP, n(30)));
        verifier("20 > 30",                 false, f("pluie", EGAL, n(20)),  f("pluie", SUP, n(30)));
        verifier("30 >= 30",                true,  f("pluie", EGAL, n(30)),  f("pluie", SUPEG, n(30)));
        verifier("30 > 30",                 false, f("pluie", EGAL, n(30)),  f("pluie", SUP, n(30)));
        verifier("30 = 30",                 true,  f("pluie", EGAL, n(30)),  f("pluie", EGAL, n(30)));
        verifier("30 != 25",                true,  f("pluie", EGAL, n(30)),  f("pluie", DIFF, n(25)));
        verifier("Entier 40 > Réel 30.5",   true,  f("pluie", EGAL, n(40)),  f("pluie", SUP, r(30.5)));
        verifier("Réel 20.0 = Entier 20",   true,  f("pluie", EGAL, r(20.0)), f("pluie", EGAL, n(20)));

        System.out.println("--- B. Contrainte numérique vers contrainte numérique ---");
        verifier("> 50 implique > 30",      true,  f("x", SUP, n(50)),   f("x", SUP, n(30)));
        verifier("> 30 n'implique pas > 50",false, f("x", SUP, n(30)),   f("x", SUP, n(50)));
        verifier("> 20 implique >= 20",     true,  f("x", SUP, n(20)),   f("x", SUPEG, n(20)));
        verifier(">= 20 n'implique pas > 20", false, f("x", SUPEG, n(20)), f("x", SUP, n(20)));
        verifier(">= 30 implique > 29",     true,  f("x", SUPEG, n(30)), f("x", SUP, n(29)));
        verifier("> 20 implique != 20",     true,  f("x", SUP, n(20)),   f("x", DIFF, n(20)));
        verifier("> 20 implique != 10",     true,  f("x", SUP, n(20)),   f("x", DIFF, n(10)));
        verifier("> 20 n'implique pas != 30", false, f("x", SUP, n(20)), f("x", DIFF, n(30)));
        verifier(">= 20 n'implique pas != 20", false, f("x", SUPEG, n(20)), f("x", DIFF, n(20)));
        verifier("< 10 implique <= 10",     true,  f("x", INF, n(10)),   f("x", INFEG, n(10)));
        verifier("<= 10 n'implique pas < 10", false, f("x", INFEG, n(10)), f("x", INF, n(10)));
        verifier("< 10 implique != 15",     true,  f("x", INF, n(10)),   f("x", DIFF, n(15)));
        verifier("> 20 n'implique pas < 30 (sens opposé)", false, f("x", SUP, n(20)), f("x", INF, n(30)));
        verifier("!= 20 implique != 20",    true,  f("x", DIFF, n(20)),  f("x", DIFF, n(20)));
        verifier("!= 20 n'implique pas > 10", false, f("x", DIFF, n(20)), f("x", SUP, n(10)));

        System.out.println("--- C. Avec NON ---");
        verifier("NON > 30 implique <= 30", true,  nf("pluie", SUP, n(30)),  f("pluie", INFEG, n(30)));
        verifier("NON > 30 implique < 40",  true,  nf("pluie", SUP, n(30)),  f("pluie", INF, n(40)));
        verifier("NON = 40 implique != 40", true,  nf("pluie", EGAL, n(40)), f("pluie", DIFF, n(40)));
        verifier("NON = 40 n'implique pas > 30", false, nf("pluie", EGAL, n(40)), f("pluie", SUP, n(30)));
        verifier("= 20 implique NON > 30",  true,  f("pluie", EGAL, n(20)),  nf("pluie", SUP, n(30)));

        System.out.println("--- D. Texte ---");
        verifier("Clair = Clair",           true,  f("ciel", EGAL, t("Clair")),  f("ciel", EGAL, t("Clair")));
        verifier("Clair != Gris",           true,  f("ciel", EGAL, t("Clair")),  f("ciel", DIFF, t("Gris")));
        verifier("Clair n'est pas Gris",    false, f("ciel", EGAL, t("Clair")),  f("ciel", EGAL, t("Gris")));
        verifier("!= Clair implique != Clair", true, f("ciel", DIFF, t("Clair")), f("ciel", DIFF, t("Clair")));
        verifier("NON = Clair implique != Clair", true, nf("ciel", EGAL, t("Clair")), f("ciel", DIFF, t("Clair")));
        verifier("!= Clair n'implique pas = Gris", false, f("ciel", DIFF, t("Clair")), f("ciel", EGAL, t("Gris")));
        verifier("Casse des valeurs : Clair != clair", false, f("ciel", EGAL, t("Clair")), f("ciel", EGAL, t("clair")));
        verifier("Pas d'ordre sur le texte", false, f("ciel", EGAL, t("Clair")), f("ciel", SUP, t("A")));
        verifier("> beaucoup implique > beaucoup", true,  f("pluie", SUP, t("beaucoup")), f("pluie", SUP, t("beaucoup")));
        verifier("> beaucoup n'implique pas >= beaucoup (pas d'ordre)", false, f("pluie", SUP, t("beaucoup")), f("pluie", SUPEG, t("beaucoup")));
        verifier("= beaucoup n'implique pas > beaucoup", false, f("pluie", EGAL, t("beaucoup")), f("pluie", SUP, t("beaucoup")));

        System.out.println("--- E. Booléens ---");
        verifier("true = true",             true,  f("vent", EGAL, b(true)),  f("vent", EGAL, b(true)));
        verifier("true != false",           false, f("vent", EGAL, b(true)),  f("vent", EGAL, b(false)));
        verifier("NON Neige=true implique Neige=false", true, nf("neige", EGAL, b(true)), f("neige", EGAL, b(false)));
        verifier("Neige=false implique NON Neige=true", true, f("neige", EGAL, b(false)), nf("neige", EGAL, b(true)));
        verifier("Vent=true n'implique pas NON Vent=true", false, f("vent", EGAL, b(true)), nf("vent", EGAL, b(true)));

        System.out.println("--- F. Mots et familles de valeurs ---");
        verifier("Mots différents",         false, f("pluie", EGAL, n(40)),  f("vent", SUP, n(30)));
        verifier("Casse du mot ignorée",    true,  f("PLUIE", EGAL, n(40)),  f("pluie", SUP, n(30)));
        verifier("Booléen vs Texte",        false, f("vent", EGAL, b(true)), f("vent", EGAL, t("oui")));
        verifier("Nombre vs Texte",         false, f("pluie", EGAL, n(40)),  f("pluie", EGAL, t("40")));

        System.out.println("--- G. Limites connues (false = incertain, pas forcément faux) ---");
        verifier(">= 30 seul ne prouve pas = 30", false, f("x", SUPEG, n(30)), f("x", EGAL, n(30)));
        verifier("<= 30 seul ne prouve pas = 30", false, f("x", INFEG, n(30)), f("x", EGAL, n(30)));
        verifier("Entiers : > 5 vs >= 6 (vrai pour des entiers, faux pour des réels)", false, f("x", SUP, n(5)), f("x", SUPEG, n(6)));
        verifier(">20 seul ne prouve pas != 30)", false, f("x", SUP, n(20)), f("x", DIFF, n(30)));

        System.out.println("\n" + (echecs == 0 ? "Tout est conforme." : echecs + " cas en échec."));
    }
}