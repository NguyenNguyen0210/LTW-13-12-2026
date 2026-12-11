package vn.iotstar.vd3;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "roleName", source = "role.name")
    UserDTO toDto(User user);

    @Mapping(target = "username", expression = "java(form.normalizedUsername())")
    @Mapping(target = "email", expression = "java(form.normalizedEmail())")
    @Mapping(target = "fullName", expression = "java(form.fullName().strip())")
    @Mapping(target = "password", source = "encodedPassword")
    @Mapping(target = "enabled", source = "form.enabled")
    @Mapping(target = "role", source = "role")
    User toEntity(UserForm form, String encodedPassword, Role role);
}
