package sn.isep.billetterie;

/** Exercice sur les décimaux : conversion FCFA vers euros. */
public class Conversion {

    public static final double FCFA_PAR_EURO = 655.957;

    public double enEuros(int montantFcfa) {
        if (montantFcfa < 0) {
            throw new IllegalArgumentException("Montant negatif");
        }
        return montantFcfa / FCFA_PAR_EURO;
    }
}
