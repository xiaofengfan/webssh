package com.krm.monitor.dbmanager.repository;

import com.krm.monitor.dbmanager.model.QueryHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QueryHistoryRepository extends JpaRepository<QueryHistory, Long> {

    Page<QueryHistory> findByDatasourceIdOrderByExecuteTimeDesc(Long datasourceId, Pageable pageable);

    List<QueryHistory> findTop10ByDatasourceIdOrderByExecuteTimeDesc(Long datasourceId);

    Page<QueryHistory> findAllByOrderByExecuteTimeDesc(Pageable pageable);
}