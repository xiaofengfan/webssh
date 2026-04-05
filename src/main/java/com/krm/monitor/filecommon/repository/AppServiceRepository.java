package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.AppService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppServiceRepository extends JpaRepository<AppService, Long> {
    
    List<AppService> findByServerId(Long serverId);
    
    List<AppService> findByServerIdAndStatus(Long serverId, String status);
    
    List<AppService> findByCategory(String category);
    
    List<AppService> findByStatus(String status);
    
    List<AppService> findByServerIdAndCategory(Long serverId, String category);
    
    @Query("SELECT DISTINCT a.category FROM AppService a ORDER BY a.category")
    List<String> findAllCategories();
    
    AppService findByServiceCode(String serviceCode);
    
    List<AppService> findByAutoRestartTrue();
    
    List<AppService> findByEnableAlertTrue();
    
    @Query("SELECT a FROM AppService a WHERE a.category LIKE %:keyword% OR a.serviceName LIKE %:keyword% OR a.serviceCode LIKE %:keyword% ORDER BY a.sortOrder, a.serviceName")
    List<AppService> searchServices(@Param("keyword") String keyword);
}