package pl.milczarek.taskmanger.modules.tasks.persistence;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Spring Data JDBC repository for Task aggregate root.
 * Tasks contain embedded color and status references as part of the aggregate.
 */
@Repository
public interface TaskRepository extends CrudRepository<TaskEntity, UUID> {
    
    /**
     * Find all tasks for a specific user with embedded color and status.
     * Uses explicit JOIN to fetch all data in single query (avoiding N+1).
     */
    @Query("""
        SELECT 
            t.id, t.user_id, t.name,
            t.status_changed_at, t.created_at, t.updated_at,
            tc.id as color_id, tc.code as color_code, 
            tc.hex_value as color_hex_value, tc.name as color_name,
            ts.id as status_id, ts.code as status_code, ts.name as status_name
        FROM tasks t
        LEFT JOIN task_colors tc ON t.color_id = tc.id
        LEFT JOIN task_statuses ts ON t.status_id = ts.id
        WHERE t.user_id = :userId
        """)
    Iterable<TaskEntity> findAllByUserId(@Param("userId") UUID userId);
    
    /**
     * Find active tasks for a user.
     */
    @Query("""
        SELECT 
            t.id, t.user_id, t.name,
            t.status_changed_at, t.created_at, t.updated_at,
            tc.id as color_id, tc.code as color_code, 
            tc.hex_value as color_hex_value, tc.name as color_name,
            ts.id as status_id, ts.code as status_code, ts.name as status_name
        FROM tasks t
        LEFT JOIN task_colors tc ON t.color_id = tc.id
        LEFT JOIN task_statuses ts ON t.status_id = ts.id
        WHERE t.user_id = :userId AND ts.code = 'ACTIVE'
        """)
    Iterable<TaskEntity> findActiveByUserId(@Param("userId") UUID userId);
}

