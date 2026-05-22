package com.autotransact.service;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class CardMaskingServiceTest {

    private final CardMaskingService maskingService = new CardMaskingService();

    @Test
    void testMaskStandardCard() {
        String masked = maskingService.mask("4405631234567890");
        assertThat(masked).isEqualTo("440563******7890");
    }

    @Test
    void testMaskShortCard() {
        String masked = maskingService.mask("12345");
        assertThat(masked).isEqualTo("12***");
    }

    @Test
    void testMaskWithSpaces() {
        String masked = maskingService.mask("4405 6312 3456 7890");
        assertThat(masked).isEqualTo("440563******7890");
    }
}
