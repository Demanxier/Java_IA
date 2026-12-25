package com.demanxier.JavaIA;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AssistentToolsTest {

    private final AssistentTools tools = new AssistentTools();

    @Test
    void deveCalcularCotacaoParaCategoriaComAcento() {
        String resultado = tools.calculateQuotation("Econômico", 3);
        assertThat(resultado).contains("economico").contains("3 dias").contains("472,50");
    }

    @Test
    void deveCalcularCotacaoParaCategoriaSuv() {
        String resultado = tools.calculateQuotation("suv", 2);
        assertThat(resultado).contains("suv").contains("2 dias").contains("604,80");
    }

    @Test
    void deveRetornarMensagemAmigavelParaCategoriaInvalida() {
        String resultado = tools.calculateQuotation("luxo", 5);
        assertThat(resultado).contains("não encontrada");
    }

    @Test
    void deveValidarQuantidadeDeDiasInvalida() {
        String resultado = tools.calculateQuotation("premium", 0);
        assertThat(resultado).contains("maior que zero");
    }
}
