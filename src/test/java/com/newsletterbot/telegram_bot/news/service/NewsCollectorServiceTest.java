package com.newsletterbot.telegram_bot.news.service;

import com.newsletterbot.telegram_bot.news.dto.NewsArticle;
import com.newsletterbot.telegram_bot.news.provider.NewsProvider;
import com.newsletterbot.telegram_bot.provider.service.ProviderQuotaService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NewsCollectorServiceTest {

    @Test
    void deveColetarQuandoExisteOrcamento() {

        NewsProvider provider = mock(NewsProvider.class);

        NewsPersistenceService persistencia =
                mock(NewsPersistenceService.class);

        ProviderQuotaService quotas =
                mock(ProviderQuotaService.class);

        NewsArticle artigo = new NewsArticle(
                "Noticia de tecnologia",
                "Descricao da noticia",
                "https://exemplo.com/123",
                "Fonte Exemplo",
                null
        );

        when(provider.getCodigo()).thenReturn("GNEWS");

        when(quotas.reservarRequisicao("GNEWS"))
                .thenReturn(true);

        when(provider.buscarNoticias("tecnologia"))
                .thenReturn(List.of(artigo));

        when(persistencia.salvar(
                eq("tecnologia"),
                eq("GNEWS"),
                anyList()
        )).thenReturn(1);

        NewsCollectorService service =
                new NewsCollectorService(
                        List.of(provider),
                        persistencia,
                        quotas
                );

        int resultado = service.coletar(
                "tecnologia",
                "tecnologia",
                "GNEWS"
        );

        assertEquals(1, resultado);

        verify(provider).buscarNoticias("tecnologia");
        verify(persistencia).salvar(
                "tecnologia",
                "GNEWS",
                List.of(artigo)
        );
    }

    @Test
    void naoDeveConsultarApiSemOrcamento() {

        NewsProvider provider = mock(NewsProvider.class);

        NewsPersistenceService persistencia =
                mock(NewsPersistenceService.class);

        ProviderQuotaService quotas =
                mock(ProviderQuotaService.class);

        when(provider.getCodigo()).thenReturn("GNEWS");

        when(quotas.reservarRequisicao("GNEWS"))
                .thenReturn(false);

        NewsCollectorService service =
                new NewsCollectorService(
                        List.of(provider),
                        persistencia,
                        quotas
                );

        assertThrows(
                IllegalStateException.class,
                () -> service.coletar(
                        "tecnologia",
                        "tecnologia",
                        "GNEWS"
                )
        );

        verify(provider, never()).buscarNoticias(anyString());

        verifyNoInteractions(persistencia);
    }
}

