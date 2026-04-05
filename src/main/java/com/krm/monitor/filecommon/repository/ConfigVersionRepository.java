package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.ConfigVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ConfigVersionRepository extends JpaRepository<ConfigVersion, Long> {
    
    List<ConfigVersion> findByConfigIdAndConfigTypeOrderByOperationTimeDesc(Long configId, String configType);
    
    List<ConfigVersion> findByConfigTypeOrderByOperationTimeDesc(String configType);
    
    List<ConfigVersion> findByOperatorOrderByOperationTimeDesc(String operator);
    
    @Query("SELECT cv FROM ConfigVersion cv WHERE cv.operationTime BETWEEN :startTime AND :endTime ORDER BY cv.operationTime DESC")
    List<ConfigVersion> findByTimeRange(@Param("startTime") Date startTime, @Param("endTime") Date endTime);
    
    ConfigVersion findFirstByConfigIdAndConfigTypeOrderByOperationTimeDesc(Long configId, String configType);
    
    @Query("SELECT DISTINCT cv.configVersion FROM ConfigVersion cv WHERE cv.configId = :configId AND cv.configType = :configType ORDER BY cv.operationTime DESC")
    List<String> findVersionsByConfigId(@Param("configId") Long configId, @Param("configType") String configType);
    
    ConfigVersion findByConfigIdAndConfigTypeAndConfigVersion(Long configId, String configType, String configVersion);
    
    void deleteByOperationTimeBefore(Date beforeTime);
}