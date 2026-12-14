package sn.isep.billetterie;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests de CalculTarif — version finale (étape 3). */
class CalculTarifTest {

    private final CalculTarif calcul = new CalculTarif();

    // Chaque ligne attrape au moins un défaut (noté à droite).
    @ParameterizedTest(name = "zone {0}, {1} ans, etudiant={2} : {3} FCFA")
    @CsvSource({
        "3, 30, false, 600",   // prix plein de la zone 3
        "1,  5, false, 200",   // prix zone 1 (sabotage 1) ; 5 ans paie (sabotage 3 : age <= 5)
        "1,  4, false,   0",   // moins de 5 ans gratuit (sabotage 4 : age < 4)
        "2, 59, false, 400",   // prix zone 2 (sabotage 2) ; 59 ans paie plein (sabotage 6 : age >= 59)
        "2, 60, false, 200",   // 60 ans : -50 % (sabotage 5 : age > 60)
        "2, 20, true,  300",   // étudiant : -25 % (sabotage 7 : 20 %)
        "2, 60, true,  200",   // étudiant de 60 ans : la plus forte seulement (sabotage 8 : blocs échangés)
        "3,  0, false,   0"    // 0 an est un âge valide, gratuit (sabotage 9 : age <= 0)
    })
    void le_prix_suit_le_tableau_des_tarifs(int zone, int age, boolean etudiant, int attendu) {
        assertThat(calcul.prix(zone, age, etudiant)).isEqualTo(attendu);
    }

    // Zones hors 1..3 (sabotage 11 : case 4 -> 800)
    @ParameterizedTest(name = "zone {0} : refusee")
    @ValueSource(ints = {0, 4, -1})
    void une_zone_inconnue_est_refusee(int zone) {
        assertThatThrownBy(() -> calcul.prix(zone, 30, false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Zone inconnue : " + zone);
    }

    // Âge négatif (sabotage 10 : contrôle supprimé)
    @Test
    void un_age_negatif_est_refuse() {
        assertThatThrownBy(() -> calcul.prix(1, -1, false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Age negatif : -1");
    }
}
