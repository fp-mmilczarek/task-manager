package pl.milczarek.taskmanger.modules.timetracking.persistence;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

/**
 * Spring Data JDBC repository for TimeEntry aggregate root.
 * Manages time tracking entries for tasks.
 */
@Repository
public interface TimeEntryRepository extends CrudRepository<TimeEntryEntity, UUID> {
    
    /**
     * Find all time entries for a user.
     */
    @Query("SELECT * FROM time_entries WHERE user_id = :userId ORDER BY started_at DESC")
    Iterable<TimeEntryEntity> findAllByUserId(@Param("userId") UUID userId);
    
    /**
     * Find all time entries for a specific task.
     */
    @Query("SELECT * FROM time_entries WHERE task_id = :taskId ORDER BY started_at DESC")
    Iterable<TimeEntryEntity> findAllByTaskId(@Param("taskId") UUID taskId);
    
    /**
     * Find time entries in a date range for a user.
     */
    @Query("""
        SELECT * FROM time_entries 
        WHERE user_id = :userId 
          AND started_at >= :startDate 
          AND ended_at <= :endDate
        ORDER BY started_at DESC
        """)
    Iterable<TimeEntryEntity> findByUserIdAndDateRange(
            @Param("userId") UUID userId,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate
    );
}

