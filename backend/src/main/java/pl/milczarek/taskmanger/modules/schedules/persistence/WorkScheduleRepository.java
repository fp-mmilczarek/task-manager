package pl.milczarek.taskmanger.modules.schedules.persistence;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JDBC repository for WorkSchedule aggregate root.
 * WorkSchedule is an aggregate containing ScheduleSlot children.
 * Spring Data JDBC automatically handles the relationship via @MappedCollection.
 */
@Repository
public interface WorkScheduleRepository extends CrudRepository<WorkScheduleEntity, UUID> {
    
    /**
     * Find all schedules for a user.
     * Spring Data JDBC automatically fetches slots via @MappedCollection.
     */
    @Query("SELECT * FROM work_schedules WHERE user_id = :userId")
    Iterable<WorkScheduleEntity> findAllByUserId(@Param("userId") UUID userId);
    
    /**
     * Find active schedules for a user.
     */
    @Query("""
        SELECT ws.* FROM work_schedules ws
        JOIN schedule_statuses ss ON ws.status_id = ss.id
        WHERE ws.user_id = :userId AND ss.code = 'ACTIVE'
        """)
    Iterable<WorkScheduleEntity> findActiveByUserId(@Param("userId") UUID userId);
    
    /**
     * Find schedule valid for a specific date.
     * Uses PostgreSQL daterange @> operator to check if date is within range.
     */
    @Query("""
        SELECT ws.* FROM work_schedules ws
        WHERE ws.user_id = :userId 
          AND ws.date_range @> :date::date
        """)
    Optional<WorkScheduleEntity> findValidForDate(
            @Param("userId") UUID userId,
            @Param("date") LocalDate date
    );
}

