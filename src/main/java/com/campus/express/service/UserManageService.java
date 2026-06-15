package com.campus.express.service;

import com.campus.express.common.BusinessException;
import com.campus.express.dto.AdminStatsVO;
import com.campus.express.dto.UserProfileVO;
import com.campus.express.entity.User;
import com.campus.express.enums.UserIdentity;
import com.campus.express.repository.LoginRecordRepository;
import com.campus.express.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserManageService {

    private final UserRepository userRepository;
    private final LoginRecordRepository loginRecordRepository;
    private final AuthService authService;

    public List<UserProfileVO> listUsers() {
        return userRepository.findAll().stream()
                .map(u -> UserProfileVO.builder()
                        .id(u.getId())
                        .name(u.getName())
                        .phone(u.getPhone())
                        .studentEmployeeId(u.getStudentEmployeeId())
                        .identity(u.getIdentity())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public UserProfileVO updateUser(Long id, UserProfileVO vo) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (vo.getName() != null) {
            user.setName(vo.getName());
        }
        if (vo.getIdentity() != null) {
            user.setIdentity(vo.getIdentity());
        }
        userRepository.save(user);
        return authService.getProfile(id);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new BusinessException("用户不存在");
        }
        userRepository.deleteById(id);
    }

    public AdminStatsVO getStats() {
        long total = userRepository.count();
        long students = userRepository.countByIdentity(UserIdentity.STUDENT);
        long faculty = userRepository.countByIdentity(UserIdentity.FACULTY);
        double ratio = faculty == 0 ? students : (double) students / faculty;
        long todayLogins = loginRecordRepository.countByLoginDate(LocalDate.now());

        return AdminStatsVO.builder()
                .totalUsers(total)
                .studentCount(students)
                .facultyCount(faculty)
                .studentFacultyRatio(Math.round(ratio * 100.0) / 100.0)
                .todayLoginCount(todayLogins)
                .build();
    }
}
