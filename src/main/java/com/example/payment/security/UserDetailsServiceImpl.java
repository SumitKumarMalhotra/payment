package com.example.payment.security;

// Import our User entity class
import com.example.payment.model.User;

// Import repository used to fetch users from database
import com.example.payment.repository.UserRepository;

// Represents a user's role/authority
import org.springframework.security.core.authority.SimpleGrantedAuthority;

// Spring Security's UserDetails object
import org.springframework.security.core.userdetails.UserDetails;

// Interface that Spring Security uses to load users
import org.springframework.security.core.userdetails.UserDetailsService;

// Exception thrown when user is not found
import org.springframework.security.core.userdetails.UsernameNotFoundException;

// Marks this class as a Spring Bean
import org.springframework.stereotype.Service;

import java.util.List;

// Spring will create an object of this class automatically
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    // Repository used to communicate with database
    private final UserRepository userRepository;

    // Constructor Injection
    // Spring automatically passes UserRepository object here
    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Spring Security automatically calls this method
    // whenever it needs user information
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // Search database using username
        // Spring Data JPA automatically generates SQL:
        // SELECT * FROM users WHERE username = ?
        User user = userRepository.findByUsername(username);

        // If no user found, throw exception
        if (user == null) {
            throw new UsernameNotFoundException(
                    "User not found: " + username);
        }

        // Convert our User Entity into Spring Security UserDetails
        return new org.springframework.security.core.userdetails.User(

                // Username stored in database
                user.getUsername(),

                // Encrypted password stored in database
                user.getPassword(),

                // User roles/permissions
                List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                )
        );
    }
}
