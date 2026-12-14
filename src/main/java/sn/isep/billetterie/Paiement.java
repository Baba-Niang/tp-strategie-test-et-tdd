package sn.isep.billetterie;

/** Service de paiement mobile (externe, lent, payant : à simuler dans les tests). */
public interface Paiement {
    /** @return true si le débit est accepté. */
    boolean debiter(String telephone, int montantFcfa);
}
