package com.newsletterbot.telegram_bot.provider.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
public class ProviderQuotaService {

    private final JdbcTemplate jdbcTemplate;
    private final int dailyLimit;
    private final int dailyBudget;

    public ProviderQuotaService(
            JdbcTemplate jdbcTemplate,
            @Value("${news.provider.gnews.daily-limit}")
            int dailyLimit,
            @Value("${news.provider.gnews.daily-budget}")
            int dailyBudget
    ){
        if (dailyBudget < 1 || dailyBudget > dailyLimit) {
            throw new IllegalArgumentException("Orcamento Gnews invalido");
        }

        this.jdbcTemplate = jdbcTemplate;
        this.dailyLimit = dailyLimit;
        this.dailyBudget = dailyBudget;
    }

    public boolean reservarRequisicao(String providerCode){
        if(!"GNEWS".equals(providerCode)){
            throw new IllegalArgumentException("Provedor sem politica de cotas: " +  providerCode);
        }

        LocalDate dataUtc = LocalDate.now(ZoneOffset.UTC);

        String sql = """
            INSERT INTO provider_daily_usage (
                provider_code,
                usage_date,
                requests_reserved
            )
            VALUES (?, ?, 1)
            
            ON CONFLICT (provider_code, usage_date)
            DO UPDATE SET
                requests_reserved =
                    procider_daily_usage.requests_reserved + 1
                    
            WHERE provider_daily_usage.request_reserved < ?
            
            """;
        int linhas = jdbcTemplate.update(sql, providerCode, dataUtc, dailyBudget);

        return linhas == 1;
    }

    public int consultarConsumo(String providerCode){
        Integer consumo = jdbcTemplate.queryForObject(
        """
            SELECT COALSESCE(
                (
                    SELECT requests_reserved
                    FROM provider_daily_usage
                    WHERE provider_code = ?
                      AND usage_date = ?
                ), 0
            )
            """,
            Integer.class,
            providerCode,
            LocalDate.now(ZoneOffset.UTC)
        );

        return consumo == null ? 0 : consumo;
    }
}
