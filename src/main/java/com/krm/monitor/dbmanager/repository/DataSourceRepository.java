package com.krm.monitor.dbmanager.repository;

import com.krm.monitor.dbmanager.model.DataSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DataSourceRepository extends JpaRepository<DataSource, Long> {

    Optional<DataSource> findByDatasourceCode(String datasourceCode);

    List<DataSource> findByStatus(String status);

    List<DataSource> findByDbType(String dbType);

    @Query("SELECT d FROM DataSource d WHERE d.status = 'active' ORDER BY d.datasourceName")
    List<DataSource> findAllActive();

    boolean existsByDatasourceCode(String datasourceCode);
}