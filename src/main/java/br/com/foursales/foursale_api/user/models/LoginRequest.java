package br.com.foursales.foursale_api.user.models;

import lombok.Data;

@Data
public class LoginRequest {
    
    private String access;
    private String password;
    private String refreshToken;

}
