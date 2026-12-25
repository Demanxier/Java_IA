package com.demanxier.JavaIA;

import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;

@Component
public class AssistentTools {

    // Tabela simples em memória (em produção viria de um banco de dados)
    private static final Map<String, Double> DAILY_BASE_PRICE = Map.of(
            "economico", 150.0,
            "suv",       280.0,
            "premium",   420.0
    );

    private static final Map<String, Double> INSURANCE_RATE = Map.of(
            "economico", 0.05,
            "suv",       0.08,
            "premium",   0.12
    );

    @Tool("Calcula o valor total do aluguel corporativo com base na categoria do carro (economico, suv ou premium) e número de dias.")
    public String calculateQuotation(String category, int days) {
        if (category == null || category.isBlank()) {
            return "Categoria não informada. Informe uma das opções disponíveis: economico, suv ou premium.";
        }
        if (days <= 0) {
            return "O número de dias deve ser maior que zero.";
        }

        String normalized = normalizeCategory(category);
        Double base = DAILY_BASE_PRICE.get(normalized);
        Double rate = INSURANCE_RATE.get(normalized);

        if (base == null || rate == null) {
            return String.format(
                    "Categoria '%s' não encontrada. Categorias disponíveis: economico, suv e premium.",
                    category
            );
        }

        double total = (base * days) * (1 + rate);
        return String.format(
                Locale.forLanguageTag("pt-BR"),
                "Cotação: %s por %d dias -> R$ %.2f (inclui seguro %.0f%%)",
                normalized, days, total, rate * 100
        );
    }

    private String normalizeCategory(String raw) {
        return Normalizer.normalize(raw.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }
}
