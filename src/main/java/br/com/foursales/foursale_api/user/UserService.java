package br.com.foursales.foursale_api.user;

import static java.util.Optional.ofNullable;

import br.com.foursales.foursale_api.user.models.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import br.com.foursales.foursale_api.exceptions.LoginException;
import br.com.foursales.foursale_api.exceptions.ValidationException;
import br.com.foursales.foursale_api.user.enums.UserRole;
import br.com.foursales.foursale_api.config.ConfigTokenProvider;
import lombok.RequiredArgsConstructor;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class UserService {

    private final ConfigTokenProvider configJwtProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserModel authLogin(UserModel acess) {
        return Optional.ofNullable(acess.getRefreshToken())
            .flatMap(refreshToken -> {
                try {
                    String token = configJwtProvider.getValueByToken(refreshToken);
                    return userRepository.findByToken(token);
                } catch (Exception e) {
                    throw new LoginException("Access invalid");
                }
            }).or(() ->
                Optional.ofNullable(acess.getUsername())
                    .flatMap(userRepository::findByUsername)
                    .or(() -> userRepository.findByEmail(acess.getEmail()))
            ).map(user -> {
                if (ObjectUtils.isEmpty(acess.getRefreshToken())) {
                    if (!passwordEncoder.matches(acess.getPassword(), user.getPassword()))
                        throw new LoginException("Access invalid");
                }

                try {
                    String token = configJwtProvider.createToken(user.getUsername());
                    String refreshToken = configJwtProvider.createRefreshToken(token);

                    user.setToken(token);
                    userRepository.save(user);

                    return UserModel.fromUserLogin(token, refreshToken);
                } catch (Exception e) {
                    throw new LoginException("Login error");
                }
            }).orElseThrow(() -> new LoginException("Access invalid"));
    }

    public UserModel authRegister(UserModel register) {
        return ofNullable(register)
            .map(r -> {
                User user = new User();
                
                user.setName(r.getName());
                user.setUsername(r.getUsername());
                user.setEmail(r.getEmail());
                user.setPassword(passwordEncoder.encode(r.getPassword()));
                user.setRole(UserRole.USER);

                return UserModel.fromUserAccessInfo(save(user));
            }).orElseThrow(() -> new ValidationException("User already exists"));
    }

    public User save(User user) {
        if (ObjectUtils.isEmpty(user.getName()))
            throw new ValidationException("Name is required");

        if (ObjectUtils.isEmpty(user.getUsername()))
            throw new ValidationException("User name is required");

        if (ObjectUtils.isEmpty(user.getEmail())) 
            throw new ValidationException("Email is required");

        if (ObjectUtils.isEmpty(user.getPassword())) 
            throw new ValidationException("Password is required");

        if (ObjectUtils.isEmpty(user.getRole())) 
            throw new ValidationException("Role is required");

        if (ObjectUtils.isEmpty(user.getId())) {
            final boolean existsEmail = userRepository.existsByEmail(user.getEmail());
            final boolean existsName = userRepository.existsByUsername(user.getName());

            if (existsEmail) 
                throw new ValidationException("Email already exists");

            if (existsName) 
                throw new ValidationException("Name already exists");
        }

        return userRepository.save(user);
    }

    public UserModel alterRole(String username, UserRole role, User user) {
        return userRepository
            .findByUsername(username)
            .map(userAlter -> {
                if (userAlter.getId().equals(user.getId()))
                    throw new ValidationException("It is not possible to alter your own role");

                userAlter.setRole(role);

                return userRepository.save(userAlter);
            }).map(UserModel::fromUserBasicInfo)
            .orElseThrow(() -> new ValidationException("User not found"));
    }

    public Page<UserModel> searchUsers(String searchTerm, UserRole role, Integer page) {
        return userRepository
            .searchUsersProjection(searchTerm, role, PageRequest.of(page, 10))
            .map(UserProjection::toUserModelBaseInfo);
    }
    
}
