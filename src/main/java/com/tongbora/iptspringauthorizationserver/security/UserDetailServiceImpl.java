package com.tongbora.iptspringauthorizationserver.security;

import com.tongbora.iptspringauthorizationserver.domain.Role;
import com.tongbora.iptspringauthorizationserver.domain.User;
import com.tongbora.iptspringauthorizationserver.feature.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User loggedInUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String[] roles =   loggedInUser.getRoles().stream()
                .map(Role::getName)            // map Role -> String
                .toArray(String[]::new);


        List<GrantedAuthority> authorities = new ArrayList<>();
        loggedInUser.getRoles().forEach(role -> {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
            // add permission to authorities
            // security will check it in controller
            role.getPermissions().forEach(permission -> {
                authorities.add(new SimpleGrantedAuthority(permission.getName()));
            });
        });

        UserDetails userSecurity = org.springframework.security.core.userdetails.User.builder()
                .username(loggedInUser.getUsername())
                .password(loggedInUser.getPassword())
//                .roles(String.valueOf(loggedInUser.getRoles()))
//                .roles(roles)
                .authorities(authorities)
                .build();
        log.info("User Role: {}", roles);
        log.info("User Role From userSecurity: {}", userSecurity.getAuthorities());

        return userSecurity;
    }
}
