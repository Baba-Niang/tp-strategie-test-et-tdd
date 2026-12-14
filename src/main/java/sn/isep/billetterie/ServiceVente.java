package sn.isep.billetterie;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** Vend un ticket : calcule le prix, encaisse, confirme par SMS. */
public class ServiceVente {

    private static final System.Logger LOG = System.getLogger(ServiceVente.class.getName());

    private final CalculTarif tarif;
    private final Paiement paiement;
    private final Sms sms;
    private final Clock horloge;

    public ServiceVente(CalculTarif tarif, Paiement paiement, Sms sms, Clock horloge) {
        this.tarif = tarif;
        this.paiement = paiement;
        this.sms = sms;
        this.horloge = horloge;
    }

    public Ticket vendre(String telephone, int zone, int age, boolean etudiant) {
        if (telephone == null || telephone.isBlank()) {
            throw new IllegalArgumentException("Telephone obligatoire");
        }
        int prix = tarif.prix(zone, age, etudiant);
        if (prix > 0) {
            encaisser(telephone, prix);
        }
        Ticket ticket = new Ticket(telephone, zone, prix, OffsetDateTime.now(horloge).withOffsetSameInstant(ZoneOffset.UTC));
        confirmer(ticket);
        return ticket;
    }

    private void encaisser(String telephone, int prix) {
        boolean accepte;
        try {
            accepte = paiement.debiter(telephone, prix);
        } catch (RuntimeException panne) {
            throw new PaiementRefuseException("Paiement indisponible", panne);
        }
        if (!accepte) {
            throw new PaiementRefuseException("Paiement refuse");
        }
    }

    /** Le ticket reste valide même si le SMS échoue. */
    private void confirmer(Ticket ticket) {
        try {
            sms.envoyer(ticket.telephone(),
                    "Ticket zone " + ticket.zone() + " : " + ticket.prix() + " FCFA");
        } catch (RuntimeException panne) {
            LOG.log(System.Logger.Level.WARNING, "SMS non envoye", panne);
        }
    }
}
