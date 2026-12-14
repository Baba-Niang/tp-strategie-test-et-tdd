package sn.isep.billetterie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/** Enregistre et relit les tickets en base, avec JDBC. */
public class DepotTickets {

    private static final String LECTURE = "select telephone, zone, prix, achat from tickets ";

    private final DataSource source;

    public DepotTickets(DataSource source) {
        this.source = source;
    }

    /** @return l'identifiant attribué par la base. */
    public long enregistrer(Ticket ticket) {
        String requete = "insert into tickets (telephone, zone, prix, achat) values (?, ?, ?, ?)";
        try (Connection c = source.getConnection();
             PreparedStatement s = c.prepareStatement(requete, Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, ticket.telephone());
            s.setInt(2, ticket.zone());
            s.setInt(3, ticket.prix());
            s.setTimestamp(4, Timestamp.from(ticket.achat().toInstant()));
            s.executeUpdate();
            try (ResultSet cles = s.getGeneratedKeys()) {
                cles.next();
                return cles.getLong(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Enregistrement impossible", e);
        }
    }

    public Optional<Ticket> chercher(long id) {
        try (Connection c = source.getConnection();
             PreparedStatement s = c.prepareStatement(LECTURE + "where id = ?")) {
            s.setLong(1, id);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? Optional.of(lire(r)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture impossible", e);
        }
    }

    public List<Ticket> parTelephone(String telephone) {
        try (Connection c = source.getConnection();
             PreparedStatement s = c.prepareStatement(LECTURE + "where telephone = ?")) {
            s.setString(1, telephone);
            try (ResultSet r = s.executeQuery()) {
                List<Ticket> tickets = new ArrayList<>();
                while (r.next()) {
                    tickets.add(lire(r));
                }
                return tickets;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture impossible", e);
        }
    }

    /** @return la somme des prix vendus dans la zone, 0 sans vente. */
    public int recetteDeLaZone(int zone) {
        String requete = "select coalesce(sum(prix), 0) from tickets where zone = ?";
        try (Connection c = source.getConnection();
             PreparedStatement s = c.prepareStatement(requete)) {
            s.setInt(1, zone);
            try (ResultSet r = s.executeQuery()) {
                r.next();
                return r.getInt(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture impossible", e);
        }
    }

    private static Ticket lire(ResultSet r) throws SQLException {
        return new Ticket(r.getString("telephone"), r.getInt("zone"), r.getInt("prix"),
                r.getTimestamp("achat").toInstant().atOffset(ZoneOffset.UTC));
    }
}
