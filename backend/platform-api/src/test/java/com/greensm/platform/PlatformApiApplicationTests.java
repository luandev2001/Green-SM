package com.greensm.platform;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PlatformApiApplicationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {
    }

    @Test
    void flywayCreatesPostgisLocationSchema() {
        String postgisVersion = jdbcTemplate.queryForObject(
                "SELECT PostGIS_Full_Version()",
                String.class
        );
        Integer locationTables = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = 'public'
                  AND table_name IN (
                    'driver_devices',
                    'driver_availability_sessions',
                    'driver_location_batches',
                    'driver_location_history',
                    'driver_latest_locations'
                  )
                """, Integer.class);
        Integer spatialIndexes = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM pg_indexes
                WHERE schemaname = 'public'
                  AND indexname IN (
                    'idx_location_history_location_gist',
                    'idx_latest_locations_location_gist'
                  )
                """, Integer.class);

        assertThat(postgisVersion).containsIgnoringCase("postgis");
        assertThat(locationTables).isEqualTo(5);
        assertThat(spatialIndexes).isEqualTo(2);
    }
}
