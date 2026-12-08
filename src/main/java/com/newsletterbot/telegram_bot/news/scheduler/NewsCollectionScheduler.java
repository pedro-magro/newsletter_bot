package com.newsletterbot.telegram_bot.news.scheduler;

import com.newsletterbot.telegram_bot.news.service.CollectionSlotService;
import com.newsletterbot.telegram_bot.news.service.NewsCollectorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "news.collector.enabled", havingValue = "true")
public class NewsCollectionScheduler {

    private static final Logger log = LoggerFactory.getLogger(NewsCollectionScheduler.class);

    private final NewsCollectorService collector;
    private final CollectionSlotService slots;

    private static final Map<String, String> CONSULTAS = Map.of("tecnologia", "tecnolologia",
            "cibersegurança", "cibersegurança",
            "economia", "economia",
            "ciencia", "ciencia",
            "inteligencia-artificial", "\"inteligencia-artificial\"");

    public NewsCollectionScheduler(NewsCollectorService collector, CollectionSlotService slots) {
        this.collector = collector;
        this.slots = slots;
    }

    @Scheduled(cron = "${news.collector.cron}", zone = "${news.collector.zone:UTC}")
    public void executarColeta(){
        Instant agora = Instant.now();
        ZonedDateTime utc = agora.atZone(ZoneOffset.UTC);
        int horaInicial = (utc.getHour() / 6) * 6;

        Instant inicioIntervalo = utc.toLocalDate().atTime(horaInicial, 0)
                .toInstant(ZoneOffset.UTC);

        for (var entrada : CONSULTAS.entrySet()){
            String slug = entrada.getKey();
            String consulta = entrada.getValue();

            if(!slots.reservar(slug, inicioIntervalo)){
                continue;
            }

            try{
                int inseridas = collector.coletar(slug, consulta, "GNEWS");
                slots.atualizarStatus(slug, inicioIntervalo, "SUCCESS");
                log.info("Assunto={} novasNoticias={}", slug, inseridas);
            }
            catch (Exception e){
                slots.atualizarStatus(slug, inicioIntervalo, "FAILED");
                log.warn("Falha na coleta do assunto={} tipo={}", slug, e.getClass().getSimpleName());
            }
            try{
                Thread.sleep(1200);
            }catch(InterruptedException e){
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
