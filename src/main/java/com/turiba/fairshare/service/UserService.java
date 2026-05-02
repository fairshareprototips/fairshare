package com.turiba.fairshare.service;

import com.turiba.fairshare.entity.AppUser;
import com.turiba.fairshare.repo.UserRepo;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserService implements UserDetailsService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUser register(String email, String displayName, String rawPassword) {
        if (userRepo.findByEmail(email).isPresent())
            throw new IllegalArgumentException("Email already registered.");
        AppUser u = new AppUser();
        u.setEmail(email);
        u.setDisplayName(displayName);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        return userRepo.save(u);
    }

    public AppUser byEmail(String email) {
        return userRepo.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException(email));
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser u = byEmail(email);
        return new User(u.getEmail(), u.getPasswordHash(), Collections.emptyList());
    }
}
