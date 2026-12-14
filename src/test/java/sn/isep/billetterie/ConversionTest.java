package sn.isep.billetterie;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests de Conversion (étape 2, question 7). */
class ConversionTest {

    private final Conversion conversion = new Conversion();

    @Test
    void zero_franc_vaut_zero_euro() {
        assertThat(conversion.enEuros(0)).isZero();
    }

    @Test
    void six_cent_cinquante_cinq_mille_neuf_cent_cinquante_sept_francs_valent_mille_euros() {
        assertThat(conversion.enEuros(655_957)).isCloseTo(1000.0, within(0.0001));
    }

    // isEqualTo(1.5245) échoue : le vrai résultat est 1.5244901723741038.
    // Un double se compare avec une tolérance.
    @Test
    void mille_francs_valent_environ_1_5245_euro() {
        assertThat(conversion.enEuros(1000)).isCloseTo(1.5245, within(0.0001));
    }

    @Test
    void un_montant_negatif_est_refuse() {
        assertThatThrownBy(() -> conversion.enEuros(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Montant negatif");
    }
}
