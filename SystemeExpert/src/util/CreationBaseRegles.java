package util;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import Syntaxe.*;


//charge BaseRegles.txt et transforme ses lignes en instances de Regle dans une liste numerotee
public class CreationBaseRegles{/* 
    //lit le fichier et construit une regle par ligne
    public static List<Regle> creerBaseRegles(Path chemin) throws IOException {
        List<Regle> regles = new ArrayList<>();
        int numeroRegle = 1;
        int numeroLigne = 0;

        try (var lecteur = Files.newBufferedReader(chemin)) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                numeroLigne++;
                String contenu = ligne.trim();
                
                if (!contenu.isEmpty()) { //il ya des lignes vides pour que soit plus structuré
                    //chaque regle a la forme SI ... ALORS ... .
                    int positionAlors = contenu.indexOf(" ALORS ");
                    if (!contenu.startsWith("SI ") || positionAlors < 0|| positionAlors != contenu.lastIndexOf(" ALORS "))
                        throw erreurSyntaxe(numeroLigne, "une règle doit respecter la forme 'SI condition ALORS conclusion'.");

                    try {
                        String texteAntecedents = contenu.substring(3, positionAlors).trim();
                        String texteConclusions = contenu.substring(positionAlors + " ALORS ".length()).trim();
                        List<Fait> antecedents = lireFaits(texteAntecedents, true);
                        List<Fait> conclusions = lireFaits(texteConclusions, false);
                        regles.add(new Regle("R" + numeroRegle, antecedents, conclusions));
                        ++numeroRegle;
                    } catch (IllegalArgumentException erreur) {
                        throw erreurSyntaxe(numeroLigne, erreur.getMessage());
                    }
                }
            }
        }

        return regles;
    }

    //transforme une partie de regle en faits
    private static List<Fait> lireFaits(String partie, boolean antecedent) {
        List<String> elements = new ArrayList<>();
        int debut = 0;
        int position;
        //separe les faits reliés par ET
        while ((position = partie.indexOf(" ET ", debut)) >= 0) {
            elements.add(partie.substring(debut, position).trim());
            debut = position + " ET ".length();
        }
        elements.add(partie.substring(debut).trim());

        List<Fait> faits = new ArrayList<>();
        for (String element : elements) {
            if (element.isEmpty()) {
                throw new IllegalArgumentException("fait vide.");
            }

            boolean vrai = true; //vrai de base
            String mot = element;
            if (antecedent && mot.startsWith("NON ")) {
                vrai = false;
                mot = mot.substring(4).trim();
            }
            if (mot.isEmpty()) {
                throw new IllegalArgumentException("fait vide.");
            }

            faits.add(new Fait(mot, vrai));//cree le fait
        }
        return faits;
    }

    private static IOException erreurSyntaxe(int numeroLigne, String message) {
        return new IOException("Syntaxe invalide à la ligne " + numeroLigne + " : " + message);
    }

    public static void main(String[] args) throws IOException {
        // Affiche les règles chargées pour permettre de vérifier le résultat du parsing.
        for (Regle regle : creerBaseRegles(Path.of("Niveau0/src/BaseRegles.txt"))) {
            System.out.println(regle);
        }
    }
*/}