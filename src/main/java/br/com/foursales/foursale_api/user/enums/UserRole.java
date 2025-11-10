package br.com.foursales.foursale_api.user.enums;

import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.core.GrantedAuthority;

public enum UserRole implements GrantedAuthority {

    ADMIN,
    USER,
    PUBLIC;

    @Override
    public String getAuthority() {
        return "ROLE_".concat(name());
    }

    public static RoleHierarchy hierarchy() {
        UserRole[] roles = values();

        if (roles.length == 1)
            return RoleHierarchyImpl.fromHierarchy(roles[0].name());

        StringBuilder hierarchy = new StringBuilder();

        for (int i = 0; i < roles.length - 1.; i++) {
            UserRole role = roles[i];
            UserRole nextRole = roles[i + 1];

            String hierarchyLevel = role.getAuthority().concat(" > ").concat(nextRole.getAuthority());
            
            if (hierarchy.isEmpty())
                hierarchy.append(hierarchyLevel);
            else
                hierarchy.append("\n").append(hierarchyLevel);
        }
        
        return RoleHierarchyImpl.fromHierarchy(hierarchy.toString());
    }

}
