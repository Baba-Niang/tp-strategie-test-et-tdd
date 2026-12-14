package sn.isep.billetterie;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServiceVenteTest {

    private static final String TEL = "771234567";

    @Mock Paiement paiement;
    @Mock Sms sms;

    private final Clock horloge =
            Clock.fixed(Instant.parse("2026-12-01T08:30:00Z"), ZoneOffset.UTC);

    // TODO chapitre 4 : construire le vrai ServiceVente avec ces doubles, puis tester :
    //  1. vente payée : ticket complet (date comprise) et SMS exact
    //  2. paiement refusé : exception, aucun SMS
    //  3. panne du paiement : exception traduite
    //  4. ticket gratuit : aucun débit
    //  5. panne du SMS : le ticket reste valide
    //  6. téléphone vide : refus, aucun appel externe
}
