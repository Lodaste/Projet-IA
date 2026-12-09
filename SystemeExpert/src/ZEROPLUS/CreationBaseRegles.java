import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import Syntaxe.Fait.Fait0PLUS;
import Syntaxe.Fait.TypeOperation;
import Syntaxe.Fait.Valeur;
import Syntaxe.Regle.Regle0PLUS;


//Charge BaseRegles.txt
public class CreationBaseRegles {
    private static final Pattern FAIT = Pattern.compile(
        "^(NON\\s+)?(.+?)\\s*(>=|<=|!=|=|>|<)\\s*(.+)$" //regex :NON variable operateur valeur
    );

    //lit le fichier et construit une règle 0+ par ligne non vide
    public static List<Regle0PLUS> creerBaseRegles(Path chemin) throws IOException {
        List<Regle0PLUS> regles = new ArrayList<>();
        int numeroRegle = 1;
        int numeroLigne = 0;

        try (var lecteur = Files.newBufferedReader(chemin)) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                numeroLigne++;
                String contenu = ligne.trim();
                
                if (!contenu.isEmpty()) {
                    int positionAlors = contenu.indexOf(" ALORS ");
                    if (!contenu.startsWith("SI ") || positionAlors < 0
                            || positionAlors != contenu.lastIndexOf(" ALORS ")) {
                        throw erreurSyntaxe(numeroLigne,
                            "une règle doit respecter la forme 'SI condition ALORS conclusion'.");
                    }

                    try {
                        String texteAntecedents = contenu.substring(3, positionAlors).trim();
                        String texteConclusions = contenu.substring(positionAlors + " ALORS ".length()).trim();
                        List<Fait0PLUS> antecedents = lireFaits(texteAntecedents);
                        List<Fait0PLUS> conclusions = lireFaits(texteConclusions);
                        regles.add(new Regle0PLUS("R" + numeroRegle, antecedents, conclusions));
                        ++numeroRegle;
                    } catch (IllegalArgumentException erreur) {
                        throw erreurSyntaxe(numeroLigne, erreur.getMessage());
                    }
                }
            }
        }

        return regles;
    }

    //transforme une partie de règle en faits 0+
    private static List<Fait0PLUS> lireFaits(String partie) {
        List<Fait0PLUS> faits = new ArrayList<>();
        for (String element : partie.split("\\s+ET\\s+", -1)) {
            String fait = element.trim();
            if (fait.isEmpty()) {
                throw new IllegalArgumentException("fait vide.");
            }

            Matcher matcher = FAIT.matcher(fait);
            if (!matcher.matches()) {
                throw new IllegalArgumentException(
                    "un fait doit respecter la forme '[NON] variable opérateur valeur' : " + element
                );
            }

            boolean vrai = matcher.group(1) == null;
            String mot = matcher.group(2).trim();
            if (mot.isEmpty()) {
                throw new IllegalArgumentException("variable vide.");
            }
            TypeOperation operation = lireOperation(matcher.group(3));
            Valeur valeur = lireValeur(matcher.group(4).trim());
            faits.add(new Fait0PLUS(mot, operation, valeur, vrai));
        }
        return faits;
    }

    private static TypeOperation lireOperation(String symbole) {
        return switch (symbole) {
            case ">" -> TypeOperation.SUPERIEUR;
            case ">=" -> TypeOperation.SUPERIEUREGAL;
            case "<" -> TypeOperation.INFERIEUR;
            case "<=" -> TypeOperation.INFERIEUREGAL;
            case "=" -> TypeOperation.EGAL;
            case "!=" -> TypeOperation.DIFFERENT;
            default -> throw new IllegalArgumentException("opérateur inconnu : " + symbole);
        };
    }

    private static Valeur lireValeur(String texte) {
        if (texte.isEmpty()) {
            throw new IllegalArgumentException("valeur vide.");
        }

        if ((texte.startsWith("\"") && texte.endsWith("\""))
                || (texte.startsWith("'") && texte.endsWith("'"))) {
            return new Valeur.Texte(texte.substring(1, texte.length() - 1));
        }
        if (texte.equalsIgnoreCase("true") || texte.equalsIgnoreCase("false")) {
            return new Valeur.Booleen(Boolean.parseBoolean(texte));
        }
        try {
            return new Valeur.Entier(Integer.parseInt(texte));
        } catch (NumberFormatException ignored) {
            // Une valeur non entière peut être un réel ou du texte.
        }
        try {
            if (texte.matches("[+-]?(?:\\d+\\.\\d*|\\.\\d+|\\d+[eE][+-]?\\d+)(?:[eE][+-]?\\d+)?")) {
                return new Valeur.Reel(Double.parseDouble(texte));
            }
        } catch (NumberFormatException ignored) {
            // Le texte reste une valeur symbolique.
        }
        return new Valeur.Texte(texte);
    }

    private static IOException erreurSyntaxe(int numeroLigne, String message) {
        return new IOException("Syntaxe invalide à la ligne " + numeroLigne + " : " + message);
    }

    public static Path cheminBaseParDefaut() throws IOException {//modifier a la main si on change deplace/fichier
        List<Path> chemins = List.of(
            Path.of("src", "ZEROPLUS", "BaseRegles.txt"),
            Path.of("SystemeExpert", "src", "ZEROPLUS", "BaseRegles.txt"),
            Path.of("Projet-IA", "SystemeExpert", "src", "ZEROPLUS", "BaseRegles.txt")
        );
        return chemins.stream().filter(Files::isRegularFile).findFirst()
            .orElseThrow(() -> new IOException("Fichier BaseRegles.txt introuvable."));
    }

}