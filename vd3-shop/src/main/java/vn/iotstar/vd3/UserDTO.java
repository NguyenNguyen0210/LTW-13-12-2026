package vn.iotstar.vd3;

public record UserDTO(Long id, String username, String email, String fullName, String roleName, boolean enabled) {}
