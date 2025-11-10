package br.com.foursales.foursale_api.user.models;

import br.com.foursales.foursale_api.user.enums.UserRole;

public interface UserProjection {

    Long getId();
    String getName();
    String getUsername();
    String getEmail();
    UserRole getRole();

    default UserModel toUserModelBaseInfo() {
        return UserModel.builder()
            .id(getId())
            .name(getName())
            .username(getUsername())
            .email(getEmail())
            .role(getRole())
        .build();
    }

}
