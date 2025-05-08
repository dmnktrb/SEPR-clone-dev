package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReadNewsByUserDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ApplicationUserMapper {
    UserLoginDto applicationUserToLoginDto(ApplicationUser applicationUser);

    ReadNewsByUserDto applicationUserToReadNewsByUserDto(ApplicationUser applicationUser);
}
