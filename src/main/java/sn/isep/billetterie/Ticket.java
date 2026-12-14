package sn.isep.billetterie;

import java.time.OffsetDateTime;

public record Ticket(String telephone, int zone, int prix, OffsetDateTime achat) {
}
