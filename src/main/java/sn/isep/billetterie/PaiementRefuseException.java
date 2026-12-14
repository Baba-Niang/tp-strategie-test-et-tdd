package sn.isep.billetterie;

public class PaiementRefuseException extends RuntimeException {

    public PaiementRefuseException(String message) {
        super(message);
    }

    public PaiementRefuseException(String message, Throwable cause) {
        super(message, cause);
    }
}
