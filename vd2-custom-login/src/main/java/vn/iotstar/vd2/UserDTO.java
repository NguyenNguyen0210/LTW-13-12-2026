package vn.iotstar.vd2;

public record UserDTO(Long id, String username, String email, String fullName, String images, String roleName, boolean enabled) {}
