package com.caio.receivables_api.repository;

import com.caio.receivables_api.model.entity.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, UUID> {

    Optional<ExchangeRate> findTopByFromCurrencyAndToCurrencyOrderByCreatedAtDesc(
            String fromCurrency, String toCurrency);

    // DISTINCT ON é nativo do Postgres — mais eficiente que subquery para greatest-n-per-group
    @Query(value = """
            SELECT DISTINCT ON (from_currency, to_currency) *
            FROM exchange_rates
            ORDER BY from_currency, to_currency, created_at DESC
            """, nativeQuery = true)
    List<ExchangeRate> findLatestForAllPairs();
}
