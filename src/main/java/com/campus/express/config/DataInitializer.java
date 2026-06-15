package com.campus.express.config;

import com.campus.express.entity.CourierCompany;
import com.campus.express.entity.User;
import com.campus.express.enums.UserIdentity;
import com.campus.express.repository.CourierCompanyRepository;
import com.campus.express.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CourierCompanyRepository courierCompanyRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            saveUser("系统管理员", "13800000000", "ADMIN001", UserIdentity.ADMIN, "admin123");
            saveUser("张三", "13800000001", "2021001001", UserIdentity.STUDENT, "123456");
            saveUser("李老师", "13800000002", "T2020001", UserIdentity.FACULTY, "123456");
        }

        if (courierCompanyRepository.count() == 0) {
            saveCourier("顺丰速运", new BigDecimal("12.00"), new BigDecimal("2.50"), 30.0);
            saveCourier("京东快递", new BigDecimal("10.00"), new BigDecimal("2.00"), 25.0);
            saveCourier("中通快递", new BigDecimal("8.00"), new BigDecimal("1.50"), 20.0);
            saveCourier("圆通速递", new BigDecimal("8.00"), new BigDecimal("1.50"), 20.0);
            saveCourier("韵达快递", new BigDecimal("7.00"), new BigDecimal("1.20"), 20.0);
        }
    }

    private void saveUser(String name, String phone, String sid, UserIdentity identity, String pwd) {
        User user = new User();
        user.setName(name);
        user.setPhone(phone);
        user.setStudentEmployeeId(sid);
        user.setIdentity(identity);
        user.setPassword(passwordEncoder.encode(pwd));
        userRepository.save(user);
    }

    private void saveCourier(String name, BigDecimal base, BigDecimal weightRate, double maxWeight) {
        CourierCompany c = new CourierCompany();
        c.setName(name);
        c.setBaseRate(base);
        c.setWeightRate(weightRate);
        c.setMaxWeight(maxWeight);
        courierCompanyRepository.save(c);
    }
}
