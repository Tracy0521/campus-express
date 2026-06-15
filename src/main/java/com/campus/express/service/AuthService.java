package com.campus.express.service;

import com.campus.express.common.BusinessException;
import com.campus.express.dto.*;
import com.campus.express.entity.LoginRecord;
import com.campus.express.entity.User;
import com.campus.express.enums.UserIdentity;
import com.campus.express.repository.LoginRecordRepository;
import com.campus.express.repository.UserRepository;
import com.campus.express.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final LoginRecordRepository loginRecordRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Value("${app.sms.mock-code}")
    private String mockSmsCode;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new BusinessException("该手机号已注册，请直接登录");
        }
        if (userRepository.existsByStudentEmployeeId(request.getStudentEmployeeId())) {
            throw new BusinessException("该学号/工号已被使用");
        }
        if (request.getIdentity() == null) {
            request.setIdentity(UserIdentity.STUDENT);
        }

        User user = new User();
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setStudentEmployeeId(request.getStudentEmployeeId());
        user.setIdentity(request.getIdentity());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByPhone(request.getAccount())
                .or(() -> userRepository.findByStudentEmployeeId(request.getAccount()))
                .orElseThrow(() -> new BusinessException("手机号或密码错误"));

        if ("sms".equalsIgnoreCase(request.getLoginType())) {
            if (!mockSmsCode.equals(request.getSmsCode())) {
                throw new BusinessException("验证码错误");
            }
        } else {
            if (request.getPassword() == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BusinessException("手机号或密码错误");
            }
        }

        LoginRecord record = new LoginRecord();
        record.setUserId(user.getId());
        loginRecordRepository.save(record);

        boolean remember = Boolean.TRUE.equals(request.getRememberMe());
        String token = jwtUtil.generateToken(user.getId(), user.getPhone(),
                user.getIdentity().name(), remember);

        return buildLoginResponse(user, token);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!mockSmsCode.equals(request.getSmsCode())) {
            throw new BusinessException("验证码错误");
        }
        User user = userRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> new BusinessException("该手机号未注册"));
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    public UserProfileVO getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return toProfile(user);
    }

    @Transactional
    public UserProfileVO updateProfile(Long userId, UserProfileVO vo) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (vo.getName() != null && !vo.getName().isBlank()) {
            user.setName(vo.getName());
        }
        userRepository.save(user);
        return toProfile(user);
    }

    public UserProfileVO searchByPhone(String phone) {
        return userRepository.findByPhone(phone)
                .map(this::toProfile)
                .orElse(null);
    }

    private UserProfileVO toProfile(User user) {
        return UserProfileVO.builder()
                .id(user.getId())
                .name(user.getName())
                .phone(user.getPhone())
                .studentEmployeeId(user.getStudentEmployeeId())
                .identity(user.getIdentity())
                .build();
    }

    private LoginResponse buildLoginResponse(User user, String token) {
        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .phone(user.getPhone())
                .studentEmployeeId(user.getStudentEmployeeId())
                .identity(user.getIdentity())
                .identityLabel(getIdentityLabel(user.getIdentity()))
                .menus(getMenus(user.getIdentity()))
                .build();
    }

    private String getIdentityLabel(UserIdentity identity) {
        return switch (identity) {
            case STUDENT -> "学生";
            case FACULTY -> "教职工";
            case ADMIN -> "管理员";
        };
    }

    private List<String> getMenus(UserIdentity identity) {
        List<String> menus = new ArrayList<>();
        if (identity == UserIdentity.ADMIN) {
            menus.add("快递取件核验");
            menus.add("快递入库登记");
            menus.add("用户管理");
        }
        menus.add("在线寄件");
        menus.add("物流信息查询");
        if (identity != UserIdentity.ADMIN) {
            menus.add("我的快递");
        }
        return menus;
    }
}
