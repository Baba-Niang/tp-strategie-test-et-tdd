package sn.isep.billetterie;

import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

class DepotTicketsTest {

    private static final OffsetDateTime MATIN = OffsetDateTime.of(2026, 12, 1, 8, 30, 0, 0, ZoneOffset.UTC);

    private BaseEnMemoire base;
    private DepotTickets depot;

    @BeforeEach
    void preparer() throws SQLException {
        base = new BaseEnMemoire();
        depot = new DepotTickets(base.source());
    }

    @AfterEach
    void fermer() throws SQLException {
        base.close();
    }

    // TODO chapitre 5 :
    //  1. enregistrer un ticket puis le relire : le ticket complet
    //  2. relire les colonnes avec une requête écrite dans le test
    //  3. parTelephone : seuls les tickets du numéro ; numéro sans achat
    //  4. recetteDeLaZone : zone sans vente, puis plusieurs tickets
    //  5. un ticket sans téléphone est refusé
}
