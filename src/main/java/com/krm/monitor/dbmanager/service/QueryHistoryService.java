package com.krm.monitor.dbmanager.service;

import com.krm.monitor.dbmanager.model.QueryHistory;
import com.krm.monitor.dbmanager.repository.QueryHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QueryHistoryService {

    private static final Logger logger = LoggerFactory.getLogger(QueryHistoryService.class);

    @Autowired
    private QueryHistoryRepository queryHistoryRepository;

    public QueryHistory saveQueryHistory(QueryHistory history) {
        return queryHistoryRepository.save(history);
    }

    public Page<QueryHistory> getHistoryByDatasource(Long datasourceId, int page, int size) {
        return queryHistoryRepository.findByDatasourceIdOrderByExecuteTimeDesc(
                datasourceId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "executeTime")));
    }

    public Page<QueryHistory> getAllHistory(int page, int size) {
        return queryHistoryRepository.findAllByOrderByExecuteTimeDesc(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "executeTime")));
    }

    public List<QueryHistory> getRecentHistory(Long datasourceId, int limit) {
        return queryHistoryRepository.findTop10ByDatasourceIdOrderByExecuteTimeDesc(datasourceId);
    }

    public void deleteHistory(Long id) {
        queryHistoryRepository.deleteById(id);
    }
}