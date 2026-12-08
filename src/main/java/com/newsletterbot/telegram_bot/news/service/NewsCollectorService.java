package com.newsletterbot.telegram_bot.news.service;

import com.newsletterbot.telegram_bot.news.provider.NewsProvider;
import com.newsletterbot.telegram_bot.provider.service.ProviderQuotaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NewsCollectorService {

    private final List<NewsProvider> providers;
    private final NewsPersistenceService persistencia;
    private final ProviderQuotaService quotas;

    public NewsCollectorService(List<NewsProvider> providers, NewsPersistenceService persistencia, ProviderQuotaService quotas) {
        this.providers = providers;
        this.persistencia = persistencia;
        this.quotas = quotas;
    }

    public int coletar(String slug, String consulta, String codigoProvedor){
        NewsProvider provider = providers.stream()
                .filter(p-> p.getCodigo().equals(codigoProvedor))
                .findFirst()
                .orElseThrow(()-> new IllegalArgumentException("Provedor não reconhecido"));

        if(!quotas.reservarRequisicao(codigoProvedor)){
            throw new IllegalArgumentException(
                    "Orcamento diario esgotado: " + codigoProvedor
            );
        }

        var artigos = provider.buscarNoticias(consulta);

        return persistencia.salvar(
                slug,
                provider.getCodigo(),
                artigos
        );
    }


}
