package pl.milczarek.taskmanger.modules.tasks.persistence;

import org.mapstruct.Mapper;
import pl.milczarek.taskmanger.modules.tasks.domain.TaskColor;

/**
 * MapStruct mapper between TaskColor domain model and TaskColorEntity persistence record.
 */
@Mapper(componentModel = "spring")
public interface TaskColorMapper {
    
    TaskColor toDomain(TaskColorEntity entity);
    
    default TaskColor toDomain(TaskColorRef ref) {
        if (ref == null) {
            return null;
        }
        return new TaskColor(ref.id(), ref.code(), ref.hexValue(), ref.name());
    }
    
    default TaskColorRef toRef(TaskColorEntity entity) {
        if (entity == null) {
            return null;
        }
        return new TaskColorRef(entity.id(), entity.code(), entity.hexValue(), entity.name());
    }
}
