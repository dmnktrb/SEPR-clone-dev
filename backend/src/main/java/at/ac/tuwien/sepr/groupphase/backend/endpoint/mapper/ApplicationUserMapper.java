package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReadNewsByUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UpdateUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface ApplicationUserMapper {
    UserLoginDto applicationUserToLoginDto(ApplicationUser applicationUser);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "loyaltyPoints", constant = "0")
    @Mapping(target = "failedLoginAttempts", constant = "0")
    @Mapping(target = "admin", constant = "false")
    @Mapping(target = "banned", constant = "false")
    @Mapping(target = "readNews", ignore = true)
    @Mapping(target = "cart", ignore = true)
    ApplicationUser userRegistrationDtoToApplicationUser(UserRegistrationDto userRegistrationDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "loyaltyPoints", constant = "0")
    @Mapping(target = "failedLoginAttempts", constant = "0")
    @Mapping(target = "admin", constant = "false")
    @Mapping(target = "banned", constant = "false")
    @Mapping(target = "readNews", ignore = true)
    @Mapping(target = "cart", ignore = true)
    ApplicationUser userUpdateDtoToApplicationUser(UpdateUserDto userRegistrationDto);

    @Mapping(target = "email", source = "email")
    @Mapping(target = "password", source = "password")
    UserLoginDto userRegistrationDtoToUserLoginDto(UserRegistrationDto userRegistrationDto);

    @Mapping(target = "email", source = "email")
    @Mapping(target = "password", source = "password")
    UserLoginDto userUpdateDtoToUserLoginDto(UpdateUserDto userRegistrationDto);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "readNews", source = "readNews")
    ReadNewsByUserDto applicationUserToReadNewsByUserDto(ApplicationUser applicationUser);


    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "street", source = "street")
    @Mapping(target = "houseNr", source = "houseNr")
    @Mapping(target = "zipCode", source = "zipCode")
    @Mapping(target = "country", source = "country")
    UserUpdateDto applicationUserToUserUpdateDto(ApplicationUser applicationUser);



}
