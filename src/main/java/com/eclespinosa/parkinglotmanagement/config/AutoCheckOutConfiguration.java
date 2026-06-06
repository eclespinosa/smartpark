package com.eclespinosa.parkinglotmanagement.config;

import com.eclespinosa.parkinglotmanagement.entity.ParkingLog;
import com.eclespinosa.parkinglotmanagement.repository.ParkingLogRepository;
import com.eclespinosa.parkinglotmanagement.service.ParkingLotService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@Slf4j
public class AutoCheckOutConfiguration {
    private final ParkingLogRepository logRepository;
    private final ParkingLotService parkingLotService;
    private final Integer maxParkingTime;

    public AutoCheckOutConfiguration(ParkingLogRepository logRepository,
                                     ParkingLotService parkingLotService,
                                     @Value("${app.parking.max-time}") Integer maxParkingTime) {
        this.logRepository = logRepository;
        this.parkingLotService = parkingLotService;
        this.maxParkingTime = maxParkingTime;
    }

    @Scheduled(fixedRateString = "${app.scheduler.auto-checkout.time}")
    public void autoCheckout() {
        log.debug("Auto checkout started, now: {}", Instant.now());
        Instant cutoff = Instant.now().minus(maxParkingTime, ChronoUnit.SECONDS);
        List<ParkingLog> expiredLogs = logRepository
                .findByCheckOutTimeIsNullAndCheckInTimeBefore(cutoff);

        if (expiredLogs.isEmpty()) return;

        log.info("Auto checkout triggered for {} vehicles(s)", expiredLogs.size());
        expiredLogs.forEach(parkingLotService::autoCheckOut);
    }
}
