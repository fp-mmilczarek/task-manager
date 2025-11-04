package pl.milczarek.taskmanger.modules.tasks.persistence;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pl.milczarek.taskmanger.modules.tasks.domain.Task;
import pl.milczarek.taskmanger.modules.tasks.domain.TaskStatus;

/**
 * MapStruct mapper between Task domain model and TaskEntity persistence record.
 * TaskEntity stores only IDs for color and status (following Spring Data JDBC aggregate principles).
 */
@Mapper(componentModel = "spring")
public interface TaskMapper {
    
    @Mapping(target = "status", expression = "java(mapStatus(entity.statusId()))")
    Task toDomain(TaskEntity entity);
    
    @Mapping(target = "statusId", expression = "java(mapStatusId(domain.getStatus()))")
    TaskEntity toEntity(Task domain);
    
    default TaskStatus mapStatus(Short statusId) {
        if (statusId == null) {
            return TaskStatus.ACTIVE;
        }
        return switch (statusId.intValue()) {
            case 1 -> TaskStatus.ACTIVE;
            case 2 -> TaskStatus.INACTIVE;
            case 3 -> TaskStatus.ARCHIVED;
            default -> TaskStatus.ACTIVE;
        };
    }
    
    default Short mapStatusId(TaskStatus status) {
        if (status == null) {
            return 1;
        }
        return switch (status) {
            case ACTIVE -> 1;
            case INACTIVE -> 2;
            case ARCHIVED -> 3;
        };
    }
}
