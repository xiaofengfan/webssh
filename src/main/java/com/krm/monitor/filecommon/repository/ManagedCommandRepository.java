package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.ManagedCommand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ManagedCommandRepository extends JpaRepository<ManagedCommand, Long> {

    List<ManagedCommand> findByStatus(ManagedCommand.CommandStatus status);

    List<ManagedCommand> findByCategory(String category);

    Optional<ManagedCommand> findByCommandCode(String commandCode);

    @Query("SELECT DISTINCT m.category FROM ManagedCommand m WHERE m.category IS NOT NULL ORDER BY m.category")
    List<String> findAllCategories();

    @Query("SELECT m FROM ManagedCommand m WHERE m.commandName LIKE %:keyword% OR m.commandCode LIKE %:keyword% OR m.description LIKE %:keyword% ORDER BY m.commandName")
    List<ManagedCommand> searchCommands(@Param("keyword") String keyword);

    @Query("SELECT m FROM ManagedCommand m ORDER BY CASE m.status WHEN 'NEW' THEN 1 WHEN 'TESTING' THEN 2 WHEN 'PUBLISHED' THEN 3 END, m.updatedTime DESC")
    List<ManagedCommand> findAllOrderByStatus();
}