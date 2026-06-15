package com.campus.express.task;

import com.campus.express.service.PickupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PackageTimeoutTask {

    private final PickupService pickupService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void processTimeout() {
        int count = pickupService.processTimeoutPackages();
        if (count > 0) {
            log.info("超时未取件包裹处理完成，共 {} 件", count);
        }
    }
}
