package sn.isep.billetterie;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CalculTarifTest {

    private final CalculTarif calcul = new CalculTarif();

    @Test
    void un_adulte_en_zone_1_paie_200_francs() {
        // Arrange : le calculateur est prêt (champ ci-dessus)
        // Act
        int prix = calcul.prix(1, 30, false);
        // Assert
        assertThat(prix).isEqualTo(200);
    }

    // TODO chapitre 2 : un test par ligne du tableau des tarifs.
    // TODO chapitre 3 : paramétrer les limites (4 et 5 ans, 59 et 60 ans) et les refus.
}
