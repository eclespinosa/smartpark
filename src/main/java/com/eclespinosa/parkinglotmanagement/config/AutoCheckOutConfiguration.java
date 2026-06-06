package com.eclespinosa.parkinglotmanagement.config;

import com.eclespinosa.parkinglotmanagement.entity.ParkingLog;
import com.eclespinosa.parkinglotmanagement.repository.ParkingLogRepository;
import com.eclespinosa.parkinglotmanagement.service.ParkingLotService;
import lombok.extern.slf4j.Slf4j;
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

    public AutoCheckOutConfiguration(ParkingLogRepository logRepository,
                                     ParkingLotService parkingLotService) {
        this.logRepository = logRepository;
        this.parkingLotService = parkingLotService;
    }

    @Scheduled(fixedRateString = "${scheduler.auto-checkout.fixed-rate:60000}")
    public void autoCheckout() {
        Instant cutoff = Instant.now().minus(15, ChronoUnit.MINUTES);
        List<ParkingLog> expiredLogs = logRepository
                .findByCheckOutTimeIsNullAndCheckInTimeBefore(cutoff);

        if (expiredLogs.isEmpty()) return;

        log.info("Auto checkout triggered for {} vehicles(s)", expiredLogs.size());

        expiredLogs.forEach(log ->
                parkingLotService.autoCheckOut(
                        log.getParkingLot(),
                        log.getVehicle()
                )
        );
    }
}
