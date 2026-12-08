package com.newsletterbot.telegram_bot.news.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CollectionSlotService {

    private final JdbcTemplate jdbcTemplate;
    public CollectionSlotService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean reservar(String topicSlug, Instant inicioIntervalo){
        int linhas = jdbcTemplate.update(
                """
                INSERT INTO news_collection_slots (
                    topic_slug,
                    slot_start,
                    status
                )
                VALUES (?, ?, 'CLAIMED')
                ON CONFLICT (topic_slug, slot_start)
                DO NOTHING
                """,
                topicSlug,
                java.sql.Timestamp.from(inicioIntervalo)
        );
        return linhas == 1;
    }

    public void atualizarStatus(String topicSlug, Instant inicioIntervalo, String status){
        jdbcTemplate.update(
                """
                    UPDATE news_collection_slots
                    SET status = ?
                    WHERE topic_slug = ?
                      AND slot_start = ?
                    """,
                status,
                topicSlug,
                java.sql.Timestamp.from(inicioIntervalo)
        );
    }
}
