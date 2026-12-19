package com.yonder.backend.repositories;

import com.yonder.backend.models.Cost;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Class name: CostsRepository
 * Date: 11/20/2026
 * Programmer: Christian Bartle
 * 
 * Description: Handles database access for cost records using JdbcTemplate. (Not spring data like user and profile)
 * Reads cost ranges and currencies from the costs table and inserts new costs.
 *
 * Functions:
 * - findById(Long): Takes a cost ID and returns an Optional<Cost> containing
 *   the matching cost, or an empty Optional if no row matches.
 * - save(Cost): Takes a Cost and inserts its lower amount, upper amount, and
 *   currency into the costs table; returns the generated cost ID.
 *
 * Data structures: Uses Cost to represent a lower and upper amount with a
 * currency, List<Cost> to hold query results, and Optional<Cost> to represent
 * whether a matching row was found.
 *
 * Algorithm: findById executes a parameterized SELECT, maps returned row
 * values to a Cost, and returns the first result if present. save executes a
 * parameterized INSERT and uses RETURNING to obtain the generated cost ID.
 * Database queries and updates are delegated to JdbcTemplate.
 * 
 * Note: this table was created when we applied normalization to several of the 
 * trip-dependant tables, which all had repeated parameters. these repeated 
 * parameters were taken out and made into its own many-to-one table.
 * 
 */

@Repository
public class CostsRepository {
    private final JdbcTemplate jdbcTemplate;

    public CostsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    //costID is a foreign key on the tables that use cost, so it is provided by whatever method wants to retrieve costs from database. Optinal is in case it doesnt find anything.
    public Optional<Cost> findById(Long costId) {
        String sql = """
                SELECT lower_end, upper_end, currency
                FROM costs
                WHERE cost_id = ?
                """;

        List<Cost> costs = jdbcTemplate.query(sql, (rs, rowNum) ->
                new Cost(
                        rs.getBigDecimal("lower_end"),
                        rs.getBigDecimal("upper_end"),
                        rs.getString("currency")),
                costId);

        return costs.stream().findFirst();
    }

    public Long save(Cost cost) {
        String sql = """
                INSERT INTO costs (lower_end, upper_end, currency)
                VALUES (?, ?, ?)
                RETURNING cost_id
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Long.class,
                cost.getLowerEnd(),
                cost.getUpperEnd(),
                cost.getCurrency());
    }
}