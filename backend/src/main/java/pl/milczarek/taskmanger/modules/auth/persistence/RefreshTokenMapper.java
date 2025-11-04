package pl.milczarek.taskmanger.modules.auth.persistence;

import org.mapstruct.Mapper;
import pl.milczarek.taskmanger.modules.auth.domain.RefreshToken;

/**
 * MapStruct mapper between RefreshToken domain model and RefreshTokenEntity persistence record.
 */
@Mapper(componentModel = "spring")
public interface RefreshTokenMapper {
    
    RefreshToken toDomain(RefreshTokenEntity entity);
    
    RefreshTokenEntity toEntity(RefreshToken domain);
}
