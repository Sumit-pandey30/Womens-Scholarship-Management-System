package com.wscholars.scholarship.config;

import com.wscholars.scholarship.entity.User;
import com.wscholars.scholarship.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Loads users by Email or User Code (e.g., STU1001, ADM101) for Spring Security authentication.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        if (identifier == null || identifier.trim().isEmpty()) {
            throw new UsernameNotFoundException("Login identifier cannot be empty.");
        }
        User user = userRepository.findByEmailOrUserCode(identifier.trim())
                .orElseThrow(() -> new UsernameNotFoundException("No user found with Email or ID: " + identifier));
        return new CustomUserDetails(user);
    }
}
