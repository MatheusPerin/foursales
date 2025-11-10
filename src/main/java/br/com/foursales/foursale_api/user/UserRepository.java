package br.com.foursales.foursale_api.user;

import br.com.foursales.foursale_api.user.enums.UserRole;
import br.com.foursales.foursale_api.user.models.UserProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);

    Optional<User> findByToken(String token);

    Optional<User> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    @Query(
        """
        SELECT u.name as name,
               u.username as username,
               u.email as email,
               u.role as role
          FROM User u
         WHERE (
                    :searchTerm IS NULL OR
                    LOWER(u.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                    LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                    LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
                )
            AND (:role IS NULL OR u.role = :role)
        """
    )
    Page<UserProjection> searchUsersProjection(
            @Param("searchTerm") String searchTerm,
            @Param("role") UserRole role,
            Pageable pageable
    );
    
}
