package com.example.backend.region.domain;

import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.RegionExceptionCode;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegionRepository extends JpaRepository<Region, Long> {

    default Region getByRegionId(Long regionId) {
        return findByRegionId(regionId).orElseThrow(
                () -> new GlobalException(RegionExceptionCode.REGION_NOT_FOUND));
    }

    Optional<Region> findByRegionId(Long regionId);

    List<Region> findAllByOrderByOrderNumberAsc();
}
