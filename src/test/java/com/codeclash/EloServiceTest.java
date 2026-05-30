package com.codeclash;

import com.codeclash.service.EloService;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class EloServiceTest {

    private final EloService elo = new EloService();

    @Test
    void equalElo_whiteWins_whiteGains16() {
        var delta = elo.compute(1200, 1200, 1);
        assertThat(delta.deltaWhite()).isEqualTo(16);
        assertThat(delta.deltaBlack()).isEqualTo(-16);
    }

    @Test
    void equalElo_draw_noChange() {
        var delta = elo.compute(1200, 1200, 0);
        assertThat(delta.deltaWhite()).isEqualTo(0);
        assertThat(delta.deltaBlack()).isEqualTo(0);
    }

    @Test
    void higherEloWins_smallGain() {
        // Higher-rated player winning should gain less
        var delta = elo.compute(1600, 1200, 1);
        assertThat(delta.deltaWhite()).isLessThan(16);
        assertThat(delta.deltaWhite()).isGreaterThan(0);
    }

    @Test
    void lowerEloWins_bigGain() {
        var delta = elo.compute(1200, 1600, 1);
        assertThat(delta.deltaWhite()).isGreaterThan(16);
    }

    @Test
    void blackWins_blackGains() {
        var delta = elo.compute(1200, 1200, -1);
        assertThat(delta.deltaWhite()).isEqualTo(-16);
        assertThat(delta.deltaBlack()).isEqualTo(16);
    }

    @Test
    void deltasAlwaysSumToZero() {
        // Elo is zero-sum
        var d1 = elo.compute(1400, 1200, 1);
        assertThat(d1.deltaWhite() + d1.deltaBlack()).isEqualTo(0);

        var d2 = elo.compute(1200, 1400, -1);
        assertThat(d2.deltaWhite() + d2.deltaBlack()).isEqualTo(0);

        var d3 = elo.compute(1200, 1200, 0);
        assertThat(d3.deltaWhite() + d3.deltaBlack()).isEqualTo(0);
    }
}
