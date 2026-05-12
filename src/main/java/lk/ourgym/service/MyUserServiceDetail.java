package lk.ourgym.service;

import jakarta.transaction.Transactional;
import lk.ourgym.model.Role;
import lk.ourgym.model.User;
import lk.ourgym.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * This service is called by Spring Security during login.
 * It loads the user from the database by their username,
 * and returns their details (password, roles, status) so Spring
 * Security can verify the login attempt.
 */
@Service
public class MyUserServiceDetail implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // Find the user in the database by username
        User loggedUser = userRepository.getByUsername(username);

        // If no user found, throw an exception (Spring Security handles this)
        if (loggedUser == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }

        // Check if user account is active
        if (loggedUser.getStatus() == null || !loggedUser.getStatus()) {
            throw new UsernameNotFoundException("User account is disabled: " + username);
        }

        // Collect all roles assigned to this user
        Set<GrantedAuthority> grantedAuthorities = new HashSet<>();
        
        // Handle null or empty roles list
        if (loggedUser.getRoles() != null) {
            for (Role role : loggedUser.getRoles()) {
                // Normalize role name to match security configuration (capitalize first letter)
                String roleName = role.getName();
                if (roleName != null && !roleName.isEmpty()) {
                    // Capitalize first letter, lowercase the rest to match "Admin", "Receptionist", "Trainer"
                    String normalizedRole = roleName.substring(0, 1).toUpperCase() + 
                                           (roleName.length() > 1 ? roleName.substring(1).toLowerCase() : "");
                    grantedAuthorities.add(new SimpleGrantedAuthority(normalizedRole));
                }
            }
        }
        
        // If no roles are assigned, log a warning but still allow login with no specific authorities
        if (grantedAuthorities.isEmpty()) {
            System.out.println("WARNING: User '" + username + "' has no roles assigned. They will not have access to any protected resources.");
        }

        // Return a Spring Security User object with username, hashed password, status,
        // and roles
        return new org.springframework.security.core.userdetails.User(
                loggedUser.getUsername(),
                loggedUser.getPassword(),
                true, // account enabled (we already checked status above)
                true, // account non-expired
                true, // credentials non-expired
                true, // account non-locked
                grantedAuthorities);
    }
}
