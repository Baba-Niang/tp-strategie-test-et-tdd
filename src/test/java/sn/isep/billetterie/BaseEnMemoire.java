package sn.isep.billetterie;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import org.h2.jdbcx.JdbcDataSource;

/**
 * Fourni : une base H2 neuve, en mémoire, avec les tables de l'application.
 * Elle vit tant que sa connexion « gardienne » est ouverte.
 */
class BaseEnMemoire implements AutoCloseable {

    private final JdbcDataSource source = new JdbcDataSource();
    private final Connection gardienne;

    BaseEnMemoire() throws SQLException {
        source.setURL("jdbc:h2:mem:test-" + UUID.randomUUID());
        gardienne = source.getConnection();
        try (Statement s = gardienne.createStatement()) {
            s.execute("runscript from 'classpath:schema.sql'");
        }
    }

    DataSource source() {
        return source;
    }

    /**
     * Fourni : lance une requête select et rend ses lignes.
     * Chaque ligne associe le nom de la colonne (en minuscules) à sa valeur.
     */
    List<Map<String, Object>> lignes(String requete) throws SQLException {
        List<Map<String, Object>> lignes = new ArrayList<>();
        try (Statement s = gardienne.createStatement(); ResultSet r = s.executeQuery(requete)) {
            int colonnes = r.getMetaData().getColumnCount();
            while (r.next()) {
                Map<String, Object> ligne = new LinkedHashMap<>();
                for (int i = 1; i <= colonnes; i++) {
                    Object valeur = r.getObject(i);
                    if (valeur instanceof Timestamp t) {
                        valeur = t.toInstant().atOffset(ZoneOffset.UTC);
                    }
                    ligne.put(r.getMetaData().getColumnLabel(i).toLowerCase(), valeur);
                }
                lignes.add(ligne);
            }
        }
        return lignes;
    }

    @Override
    public void close() throws SQLException {
        gardienne.close();
    }
}
