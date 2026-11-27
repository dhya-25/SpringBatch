package com.stackwaze.exercice2.batch;

import com.stackwaze.exercice2.model.UnemploymentRate;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UnemploymentRateRepository {

    /** Requête partagée par les deux modes (insert unitaire et JdbcBatchItemWriter). */
    public static final String INSERT_SQL = """
            INSERT INTO unemployment_rate
                (country_code, country_name, sex, year, rate, mode, imported_at)
            VALUES
                (:countryCode, :countryName, :sex, :year, :rate, :mode, :importedAt)
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public void insert(UnemploymentRate rate) {
        jdbc.update(INSERT_SQL, new BeanPropertySqlParameterSource(rate));
    }
}
