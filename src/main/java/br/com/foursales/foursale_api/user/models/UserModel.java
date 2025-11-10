package br.com.foursales.foursale_api.user.models;

import br.com.foursales.foursale_api.user.User;
import br.com.foursales.foursale_api.user.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class UserModel {

    private Long id;
    private String name;
    private String username;
    private String password;
    private String email;
    private String token;
    private String refreshToken;
    private UserRole role;

    public static UserModel fromUserBasicInfo(User user) {
        return UserModel.builder()
            .name(user.getName())
            .username(user.getUsername())
            .email(user.getEmail())
            .role(user.getRole())
        .build();
    }

    public static UserModel fromUserLogin(String token, String refreshToken) {
        return UserModel.builder()
            .token(token)
            .refreshToken(refreshToken)
        .build();
    }

    public static UserModel fromUserAccessInfo(User user) {
        return UserModel.builder()
            .name(user.getName())
            .username(user.getUsername())
            .email(user.getEmail())
        .build();
    }

}
