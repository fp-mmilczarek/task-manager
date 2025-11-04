package pl.milczarek.taskmanger.modules.schedules.persistence;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pl.milczarek.taskmanger.modules.schedules.domain.ScheduleStatus;
import pl.milczarek.taskmanger.modules.schedules.domain.WorkSchedule;

import java.time.LocalDate;

/**
 * MapStruct mapper between WorkSchedule domain model and WorkScheduleEntity persistence record.
 */
@Mapper(componentModel = "spring", uses = {ScheduleSlotMapper.class})
public interface WorkScheduleMapper {
    
    @Mapping(target = "status", expression = "java(mapStatus(entity.statusId()))")
    @Mapping(target = "dateRangeStart", expression = "java(entity.dateRange().start())")
    @Mapping(target = "dateRangeEnd", expression = "java(entity.dateRange().end())")
    @Mapping(target = "slots", source = "slots")
    WorkSchedule toDomain(WorkScheduleEntity entity);
    
    @Mapping(target = "statusId", expression = "java(mapStatusId(domain.getStatus()))")
    @Mapping(target = "dateRange", expression = "java(mapDateRange(domain.getDateRangeStart(), domain.getDateRangeEnd()))")
    @Mapping(target = "slots", source = "slots")
    WorkScheduleEntity toEntity(WorkSchedule domain);
    
    default ScheduleStatus mapStatus(Short statusId) {
        return switch (statusId) {
            case 1 -> ScheduleStatus.ACTIVE;
            case 2 -> ScheduleStatus.INACTIVE;
            case 3 -> ScheduleStatus.ARCHIVED;
            default -> throw new IllegalArgumentException("Unknown status ID: " + statusId);
        };
    }
    
    default Short mapStatusId(ScheduleStatus status) {
        return switch (status) {
            case ACTIVE -> 1;
            case INACTIVE -> 2;
            case ARCHIVED -> 3;
        };
    }
    
    default DateRange mapDateRange(LocalDate start, LocalDate end) {
        return new DateRange(start, end);
    }
}
