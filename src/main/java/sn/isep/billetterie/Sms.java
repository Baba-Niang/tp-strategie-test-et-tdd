package sn.isep.billetterie;

/** Passerelle SMS (externe : à simuler dans les tests). */
public interface Sms {
    void envoyer(String telephone, String message);
}
