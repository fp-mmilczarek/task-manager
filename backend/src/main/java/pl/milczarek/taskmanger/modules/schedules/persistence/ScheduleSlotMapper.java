package pl.milczarek.taskmanger.modules.schedules.persistence;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pl.milczarek.taskmanger.modules.schedules.domain.ScheduleSlot;
import pl.milczarek.taskmanger.modules.schedules.domain.Weekday;

/**
 * MapStruct mapper between ScheduleSlot domain model and ScheduleSlotEntity persistence record.
 */
@Mapper(componentModel = "spring")
public interface ScheduleSlotMapper {
    
    @Mapping(target = "weekday", expression = "java(mapWeekday(entity.weekdayId()))")
    ScheduleSlot toDomain(ScheduleSlotEntity entity);
    
    @Mapping(target = "weekdayId", expression = "java(domain.getWeekday().getId())")
    ScheduleSlotEntity toEntity(ScheduleSlot domain);
    
    default Weekday mapWeekday(Short weekdayId) {
        return Weekday.fromId(weekdayId);
    }
}
