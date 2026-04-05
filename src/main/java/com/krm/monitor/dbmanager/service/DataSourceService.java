package com.krm.monitor.dbmanager.service;

import com.krm.monitor.dbmanager.model.DataSource;
import com.krm.monitor.dbmanager.repository.DataSourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DataSourceService {

    private static final Logger logger = LoggerFactory.getLogger(DataSourceService.class);

    @Autowired
    private DataSourceRepository dataSourceRepository;

    @Autowired
    private DynamicDbService dynamicDbService;

    public List<DataSource> getAllDataSources() {
        return dataSourceRepository.findAll();
    }

    public List<DataSource> getActiveDataSources() {
        return dataSourceRepository.findAllActive();
    }

    public Optional<DataSource> getDataSourceById(Long id) {
        return dataSourceRepository.findById(id);
    }

    public Optional<DataSource> getDataSourceByCode(String code) {
        return dataSourceRepository.findByDatasourceCode(code);
    }

    public DataSource saveDataSource(DataSource dataSource) {
        return dataSourceRepository.save(dataSource);
    }

    public boolean deleteDataSource(Long id) {
        if (dataSourceRepository.existsById(id)) {
            dataSourceRepository.deleteById(id);
            dynamicDbService.clearCachedDataSource(id);
            return true;
        }
        return false;
    }

    public boolean testDataSourceConnection(DataSource dataSource) {
        return dynamicDbService.testConnection(dataSource);
    }

    public List<String> getDatabases(Long datasourceId) {
        Optional<DataSource> optDs = dataSourceRepository.findById(datasourceId);
        if (optDs.isPresent()) {
            return dynamicDbService.getDatabases(optDs.get());
        }
        return null;
    }

    public List<String> getTables(Long datasourceId, String database) {
        Optional<DataSource> optDs = dataSourceRepository.findById(datasourceId);
        if (optDs.isPresent()) {
            return dynamicDbService.getTables(optDs.get(), database);
        }
        return null;
    }

    public List<DynamicDbService.ColumnInfo> getColumns(Long datasourceId, String database, String tableName) {
        Optional<DataSource> optDs = dataSourceRepository.findById(datasourceId);
        if (optDs.isPresent()) {
            return dynamicDbService.getColumns(optDs.get(), database, tableName);
        }
        return null;
    }

    public DynamicDbService.QueryResult executeQuery(Long datasourceId, String sql, int page, int pageSize) {
        Optional<DataSource> optDs = dataSourceRepository.findById(datasourceId);
        if (optDs.isPresent()) {
            return dynamicDbService.executeQuery(optDs.get(), sql, page, pageSize);
        }
        DynamicDbService.QueryResult result = new DynamicDbService.QueryResult();
        result.setSuccess(false);
        result.setErrorMessage("DataSource not found");
        return result;
    }

    public boolean existsByDatasourceCode(String datasourceCode) {
        return dataSourceRepository.existsByDatasourceCode(datasourceCode);
    }

    public List<DataSource> getDataSourcesByType(String dbType) {
        return dataSourceRepository.findByDbType(dbType);
    }
}