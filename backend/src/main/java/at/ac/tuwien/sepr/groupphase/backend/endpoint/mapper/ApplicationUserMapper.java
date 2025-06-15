package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserManagmentDataDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegistrationDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.ReadNewsByUserDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDataDto;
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


    @Mapping(target = "email", source = "email")
    @Mapping(target = "password", source = "password")
    UserLoginDto userRegistrationDtoToUserLoginDto(UserRegistrationDto userRegistrationDto);


    @Mapping(target = "id", source = "id")
    @Mapping(target = "readNews", source = "readNews")
    ReadNewsByUserDto applicationUserToReadNewsByUserDto(ApplicationUser applicationUser);


    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "city", source = "city")
    @Mapping(target = "street", source = "street")
    @Mapping(target = "houseNr", source = "houseNr")
    @Mapping(target = "zipCode", source = "zipCode")
    @Mapping(target = "country", source = "country")
    UserDataDto applicationUserToUserDataDto(ApplicationUser applicationUser);

    @Mapping(target = "id",       source     = "id")
    @Mapping(target = "unsername", expression = "java(user.getFirstName() + \" \" + user.getLastName())")
    @Mapping(target = "email",    source     = "email")
    @Mapping(target = "role",     expression = "java(user.isAdmin() ? \"admin\" : \"customer\")")
    @Mapping(target = "status",   expression = "java(user.isBanned() ? \"banned\" : \"active\")")
    UserManagmentDataDto applicationUserToUserManagmentDataDto(ApplicationUser user);

}
