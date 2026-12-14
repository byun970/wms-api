package com.byun.wms.global.init;

import com.byun.wms.location.Location;
import com.byun.wms.location.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final LocationRepository locationRepository;

    private static final String ZONE = "A";
    private static final int AISLES = 4;   // 열 개수
    private static final int BAYS = 10;    // 열마다 칸 개수
    private static final int LEVELS = 3;   // 칸마다 단 개수

    @Override
    public void run(String... args) {
        if (locationRepository.count() > 0) {
            return; // 이미 데이터가 있으면 건너뜀
        }

        List<Location> locations = new ArrayList<>();
        for (int aisle = 1; aisle <= AISLES; aisle++) {
            for (int bay = 1; bay <= BAYS; bay++) {
                for (int level = 1; level <= LEVELS; level++) {
                    String code = String.format("%s-%02d-%02d-%d", ZONE, aisle, bay, level);
                    locations.add(Location.builder()
                            .code(code)
                            .zone(ZONE)
                            .aisle(aisle)
                            .bay(bay)
                            .shelfLevel(level)
                            .x(aisle * 2)
                            .y(bay)
                            .build());
                }
            }
        }
        locationRepository.saveAll(locations);
    }
}