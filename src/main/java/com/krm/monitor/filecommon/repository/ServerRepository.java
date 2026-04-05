package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.Server;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServerRepository extends JpaRepository<Server, Long> {
    
    List<Server> findByCategory(String category);
    
    List<Server> findByStatus(String status);
    
    List<Server> findByCategoryAndStatus(String category, String status);
    
    @Query("SELECT DISTINCT s.category FROM Server s ORDER BY s.category")
    List<String> findAllCategories();
    
    Server findByServerCode(String serverCode);
    
    Server findByIpAddress(String ipAddress);
    
    @Query("SELECT s FROM Server s WHERE s.category LIKE %:keyword% OR s.serverName LIKE %:keyword% OR s.ipAddress LIKE %:keyword% ORDER BY s.serverName")
    List<Server> searchServers(@Param("keyword") String keyword);
}