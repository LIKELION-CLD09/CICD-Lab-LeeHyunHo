package com.lionreserve.repository;

import com.lionreserve.entity.EquipmentDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipmentDetailRepository
        extends JpaRepository<EquipmentDetail, Long> {

    boolean existsByAssetNumber(String assetNumber);

    boolean existsByAssetNumberAndResourceIdNot(
            String assetNumber, Long resourceId);
}