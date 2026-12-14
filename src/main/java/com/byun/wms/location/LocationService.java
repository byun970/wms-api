package com.byun.wms.location;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)

public class LocationService {
  
  private final LocationRepository locationRepository;

  public List<LocationResponse> findAll() {
    return locationRepository.findAll().stream()
            .map(LocationResponse::from)
            .toList();
  }

  public LocationResponse findByCode(String code) {
    Location location = locationRepository.findByCode(code)
              .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "로케이션을 찾을 수 없습니다: " + code
              ));
    return LocationResponse.from(location);
  }
}
