package pl.milczarek.taskmanger.shared.config;

import org.postgresql.util.PGobject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;
import pl.milczarek.taskmanger.modules.schedules.persistence.DateRange;

import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.OffsetTime;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Configuration for custom JDBC converters.
 * Handles PostgreSQL-specific types like citext, daterange, and time with time zone.
 * 
 * Registers converters as beans to avoid circular dependency with Liquibase.
 */
@Configuration
public class JdbcConvertersConfig {
    
    /**
     * Registers custom JDBC converters for PostgreSQL-specific types.
     * This bean will be automatically picked up by Spring Data JDBC.
     */
    @Bean
    public JdbcCustomConversions jdbcCustomConversions() {
        return new JdbcCustomConversions(
                Arrays.asList(
                        new PGObjectToStringConverter(),
                        new StringToPGObjectConverter(),
                        new PGObjectToDateRangeConverter(),
                        new DateRangeToPGObjectConverter(),
                        new OffsetTimeToTimeConverter(),
                        new TimeToOffsetTimeConverter()
                )
        );
    }
    
    /**
     * Converter from PostgreSQL PGobject (citext) to String.
     */
    private static class PGObjectToStringConverter implements Converter<PGobject, String> {
        @Override
        public String convert(PGobject source) {
            return source.getValue();
        }
    }
    
    /**
     * Converter from String to PostgreSQL PGobject (citext).
     */
    private static class StringToPGObjectConverter implements Converter<String, PGobject> {
        @Override
        public PGobject convert(String source) {
            PGobject pgObject = new PGobject();
            pgObject.setType("citext");
            try {
                pgObject.setValue(source);
            } catch (SQLException e) {
                throw new IllegalArgumentException("Failed to convert string to citext", e);
            }
            return pgObject;
        }
    }
    
    /**
     * Converter from PostgreSQL PGobject (daterange) to DateRange.
     */
    @ReadingConverter
    private static class PGObjectToDateRangeConverter implements Converter<PGobject, DateRange> {
        // PostgreSQL daterange format: [start,end) where ) means exclusive end
        private static final Pattern DATERANGE_PATTERN = Pattern.compile("\\[(.*?),(.*?)\\)");

        @Override
        public DateRange convert(PGobject source) {
            if (source == null || source.getValue() == null) {
                return null;
            }
            
            String value = source.getValue();
            Matcher matcher = DATERANGE_PATTERN.matcher(value);
            
            if (matcher.matches()) {
                LocalDate start = LocalDate.parse(matcher.group(1));
                // PostgreSQL exclusive end date is stored as-is (next day after inclusive end)
                // We subtract 1 day to get the inclusive end date
                LocalDate end = LocalDate.parse(matcher.group(2)).minusDays(1);
                return new DateRange(start, end);
            }
            
            throw new IllegalArgumentException("Invalid daterange format: " + value);
        }
    }

    /**
     * Converter from DateRange to PostgreSQL PGobject (daterange).
     */
    @WritingConverter
    private static class DateRangeToPGObjectConverter implements Converter<DateRange, PGobject> {
        @Override
        public PGobject convert(DateRange source) {
            PGobject pgObject = new PGobject();
            pgObject.setType("daterange");
            try {
                // PostgreSQL daterange format: [start,end) where ) means exclusive end
                // We add 1 day to the inclusive end to get the exclusive end
                LocalDate exclusiveEnd = source.end().plusDays(1);
                pgObject.setValue(String.format("[%s,%s)", source.start(), exclusiveEnd));
            } catch (SQLException e) {
                throw new IllegalArgumentException("Failed to convert DateRange to PGobject", e);
            }
            return pgObject;
        }
    }
    
    /**
     * Converter from OffsetTime to SQL Time for PostgreSQL time with time zone.
     */
    private static class OffsetTimeToTimeConverter implements Converter<OffsetTime, Time> {
        @Override
        public Time convert(OffsetTime source) {
            // Convert OffsetTime to Time (time with zone information is handled by PostgreSQL)
            return Time.valueOf(source.toLocalTime());
        }
    }
    
    /**
     * Converter from SQL Time to OffsetTime.
     */
    private static class TimeToOffsetTimeConverter implements Converter<Time, OffsetTime> {
        @Override
        public OffsetTime convert(Time source) {
            // Convert Time to OffsetTime with UTC offset
            return OffsetTime.of(source.toLocalTime(), java.time.ZoneOffset.UTC);
        }
    }
}

