package com.campus.express.security;

import com.campus.express.entity.User;
import com.campus.express.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = userRepository.findByPhone(username)
                .or(() -> userRepository.findByStudentEmployeeId(username))
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));
        return new LoginUser(user);
    }
}
