package pl.milczarek.taskmanger.modules.timetracking.persistence;

import org.mapstruct.Mapper;
import pl.milczarek.taskmanger.modules.timetracking.domain.TimeEntry;

/**
 * MapStruct mapper between TimeEntry domain model and TimeEntryEntity persistence record.
 */
@Mapper(componentModel = "spring")
public interface TimeEntryMapper {
    
    TimeEntry toDomain(TimeEntryEntity entity);
    
    TimeEntryEntity toEntity(TimeEntry domain);
}
