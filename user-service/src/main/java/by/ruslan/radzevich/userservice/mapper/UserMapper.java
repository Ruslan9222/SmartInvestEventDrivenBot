package by.ruslan.radzevich.userservice.mapper;

import by.ruslan.radzevich.commons.dto.UserDto;
import by.ruslan.radzevich.userservice.domain.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserDto toDto(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "chatId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "lastActivityAt", ignore = true)
    void updateEntityFromParams(
        Long telegramUserId,
        String username,
        String firstName,
        String lastName,
        @MappingTarget User user
    );
}
