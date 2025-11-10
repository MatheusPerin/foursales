package br.com.foursales.foursale_api.user;

import br.com.foursales.foursale_api.user.enums.UserRole;
import br.com.foursales.foursale_api.user.models.*;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    
    @PostMapping("/auth/login")
    public ResponseEntity<UserModel> authLogin(@RequestBody UserModel request) {
        return ResponseEntity.ok(userService.authLogin(request));
    }
    
    @PostMapping("/auth/register")
    public ResponseEntity<UserModel> authRegister(@RequestBody UserModel register) {
        return ResponseEntity.ok(userService.authRegister(register));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me")
    public ResponseEntity<UserModel> me() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(UserModel.fromUserAccessInfo(user));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/alter-role")
    public ResponseEntity<UserModel> alterRole(@RequestParam String username, @RequestParam UserRole role) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return ResponseEntity.ok(userService.alterRole(username, role, user));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/search")
    public ResponseEntity<Page<UserModel>> searchUsers(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) UserRole role,
            @RequestParam Integer page
    ) {
        return ResponseEntity.ok(userService.searchUsers(searchTerm, role, page));
    }

}
