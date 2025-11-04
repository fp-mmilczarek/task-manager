package pl.milczarek.taskmanger.modules.users.persistence;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pl.milczarek.taskmanger.modules.users.domain.User;

/**
 * MapStruct mapper between User domain model and UserEntity persistence record.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {
    
    @Mapping(target = "active", source = "isActive")
    User toDomain(UserEntity entity);
    
    @Mapping(target = "isActive", source = "active")
    UserEntity toEntity(User domain);
}
