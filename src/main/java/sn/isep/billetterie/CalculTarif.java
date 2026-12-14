package sn.isep.billetterie;

/** Calcule le prix d'un ticket de bus, en FCFA. */
public class CalculTarif {

    public int prix(int zone, int age, boolean etudiant) {
        if (age < 0) {
            throw new IllegalArgumentException("Age negatif : " + age);
        }
        int prixPlein = prixPlein(zone);
        if (age < 5) {
            return 0;
        }
        int reduction = 0;
        // Bloc étudiant AVANT le bloc senior : pour un étudiant de 60 ans et plus,
        // le bloc senior écrase les 25 % par 50 % (une seule réduction, la plus forte).
        if (etudiant) {
            reduction = 25;
        }
        if (age >= 60) {
            reduction = 50;
        }
        return prixPlein * (100 - reduction) / 100;
    }

    private int prixPlein(int zone) {
        return switch (zone) {
            case 1 -> 200;
            case 2 -> 400;
            case 3 -> 600;
            default -> throw new IllegalArgumentException("Zone inconnue : " + zone);
        };
    }
}
