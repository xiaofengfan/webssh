package com.krm.monitor.dbmanager.service;

import com.krm.monitor.dbmanager.model.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.*;

@Service
public class DynamicDbService {

    private static final Logger logger = LoggerFactory.getLogger(DynamicDbService.class);

    private static final Map<String, String> DRIVER_CLASS_MAP = new HashMap<>();
    private static final Map<String, String> JDBC_URL_TEMPLATE_MAP = new HashMap<>();

    static {
        DRIVER_CLASS_MAP.put("mysql", "com.mysql.cj.jdbc.Driver");
        DRIVER_CLASS_MAP.put("gbase8a", "com.esen.jdbc.GBaseDriver");
        DRIVER_CLASS_MAP.put("argodb", "com.winplatform.argodb.jdbc.ArgoDriver");
        DRIVER_CLASS_MAP.put("dm", "dm.jdbc.driver.DmDriver");
        DRIVER_CLASS_MAP.put("oceanbase", "com.oceanbase.jdbc.Driver");
        DRIVER_CLASS_MAP.put("h2", "org.h2.Driver");
        DRIVER_CLASS_MAP.put("postgresql", "org.postgresql.Driver");
        DRIVER_CLASS_MAP.put("oracle", "oracle.jdbc.OracleDriver");

        JDBC_URL_TEMPLATE_MAP.put("mysql", "jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true");
        JDBC_URL_TEMPLATE_MAP.put("gbase8a", "jdbc:gbase://%s:%d/%s");
        JDBC_URL_TEMPLATE_MAP.put("argodb", "jdbc:argodb://%s:%d/%s");
        JDBC_URL_TEMPLATE_MAP.put("dm", "jdbc:dm://%s:%d/%s");
        JDBC_URL_TEMPLATE_MAP.put("oceanbase", "jdbc:oceanbase://%s:%d/%s");
        JDBC_URL_TEMPLATE_MAP.put("h2", "jdbc:h2:tcp://%s:%d/%s");
        JDBC_URL_TEMPLATE_MAP.put("postgresql", "jdbc:postgresql://%s:%d/%s");
        JDBC_URL_TEMPLATE_MAP.put("oracle", "jdbc:oracle:thin:@%s:%d:%s");
    }

    private final Map<Long, javax.sql.DataSource> cachedDataSources = new HashMap<>();

    public String getJdbcUrl(DataSource ds) {
        if (ds.getJdbcUrl() != null && !ds.getJdbcUrl().isEmpty()) {
            return ds.getJdbcUrl();
        }
        String template = JDBC_URL_TEMPLATE_MAP.get(ds.getDbType());
        if (template == null) {
            return null;
        }
        return String.format(template, ds.getHost(), ds.getPort(), ds.getDatabaseName());
    }

    public String getDriverClass(DataSource ds) {
        if (ds.getJdbcDriverClass() != null && !ds.getJdbcDriverClass().isEmpty()) {
            return ds.getJdbcDriverClass();
        }
        return DRIVER_CLASS_MAP.get(ds.getDbType());
    }

    public Connection getConnection(DataSource ds) throws SQLException {
        String jdbcUrl = getJdbcUrl(ds);
        String driverClass = getDriverClass(ds);

        if (jdbcUrl == null || driverClass == null) {
            throw new SQLException("Unsupported database type: " + ds.getDbType());
        }

        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver class not found: " + driverClass, e);
        }

        Properties props = new Properties();
        props.setProperty("user", ds.getUsername());
        props.setProperty("password", ds.getPassword());

        return DriverManager.getConnection(jdbcUrl, props);
    }

    public boolean testConnection(DataSource ds) {
        Connection conn = null;
        try {
            conn = getConnection(ds);
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            logger.error("Connection test failed for datasource: {}", ds.getDatasourceName(), e);
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public List<String> getDatabases(DataSource ds) {
        List<String> databases = new ArrayList<>();
        Connection conn = null;
        try {
            conn = getConnection(ds);
            DatabaseMetaData metaData = conn.getMetaData();
            try (ResultSet rs = metaData.getCatalogs()) {
                while (rs.next()) {
                    databases.add(rs.getString("TABLE_CAT"));
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to get databases", e);
        } finally {
            closeConnection(conn);
        }
        return databases;
    }

    public List<String> getTables(DataSource ds, String database) {
        List<String> tables = new ArrayList<>();
        Connection conn = null;
        try {
            conn = getConnection(ds);
            DatabaseMetaData metaData = conn.getMetaData();
            String schema = null;
            if (!"mysql".equals(ds.getDbType()) && !"h2".equals(ds.getDbType())) {
                schema = ds.getUsername().toUpperCase();
            }
            try (ResultSet rs = metaData.getTables(database, schema, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME"));
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to get tables", e);
        } finally {
            closeConnection(conn);
        }
        return tables;
    }

    public List<ColumnInfo> getColumns(DataSource ds, String database, String tableName) {
        List<ColumnInfo> columns = new ArrayList<>();
        Connection conn = null;
        try {
            conn = getConnection(ds);
            DatabaseMetaData metaData = conn.getMetaData();
            String schema = null;
            if (!"mysql".equals(ds.getDbType()) && !"h2".equals(ds.getDbType())) {
                schema = ds.getUsername().toUpperCase();
            }
            try (ResultSet rs = metaData.getColumns(database, schema, tableName, "%")) {
                while (rs.next()) {
                    ColumnInfo info = new ColumnInfo();
                    info.setName(rs.getString("COLUMN_NAME"));
                    info.setType(rs.getInt("DATA_TYPE"));
                    info.setTypeName(rs.getString("TYPE_NAME"));
                    info.setColumnSize(rs.getInt("COLUMN_SIZE"));
                    info.setNullable(rs.getInt("NULLABLE") == DatabaseMetaData.columnNullable);
                    info.setRemarks(rs.getString("REMARKS"));
                    try (ResultSet pkRs = metaData.getPrimaryKeys(database, schema, tableName)) {
                        while (pkRs.next()) {
                            if (info.getName().equals(pkRs.getString("COLUMN_NAME"))) {
                                info.setPrimaryKey(true);
                                break;
                            }
                        }
                    }
                    columns.add(info);
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to get columns for table: {}", tableName, e);
        } finally {
            closeConnection(conn);
        }
        return columns;
    }

    public QueryResult executeQuery(DataSource ds, String sql, int page, int pageSize) {
        QueryResult result = new QueryResult();
        long startTime = System.currentTimeMillis();
        Connection conn = null;

        try {
            conn = getConnection(ds);
            conn.setAutoCommit(false);

            String trimmedSql = sql.trim();
            boolean isSelect = trimmedSql.toLowerCase().startsWith("select")
                    || trimmedSql.toLowerCase().startsWith("show")
                    || trimmedSql.toLowerCase().startsWith("describe");

            if (isSelect) {
                if (page > 0 && pageSize > 0) {
                    String countSql = buildCountSql(trimmedSql);
                    long total = getCount(conn, countSql);
                    result.setTotal(total);

                    String pagedSql = buildPagedSql(trimmedSql, ds.getDbType(), page, pageSize);
                    try (PreparedStatement ps = conn.prepareStatement(pagedSql)) {
                        try (ResultSet rs = ps.executeQuery()) {
                            result = extractResultSet(rs, result);
                        }
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(trimmedSql)) {
                        ps.setMaxRows(1000);
                        try (ResultSet rs = ps.executeQuery()) {
                            result = extractResultSet(rs, result);
                            result.setTotal(result.getRows().size());
                        }
                    }
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(trimmedSql)) {
                    int affectedRows = ps.executeUpdate();
                    result.setAffectedRows(affectedRows);
                }
            }

            conn.commit();
            result.setSuccess(true);
        } catch (SQLException e) {
            logger.error("Query execution failed", e);
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
        } finally {
            closeConnection(conn);
        }

        result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        return result;
    }

    private QueryResult extractResultSet(ResultSet rs, QueryResult result) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        List<String> columnNames = new ArrayList<>();
        for (int i = 1; i <= columnCount; i++) {
            columnNames.add(metaData.getColumnLabel(i));
        }
        result.setColumnNames(columnNames);

        List<List<Object>> rows = new ArrayList<>();
        while (rs.next()) {
            List<Object> row = new ArrayList<>();
            for (int i = 1; i <= columnCount; i++) {
                Object value = rs.getObject(i);
                if (value != null && value instanceof java.sql.Timestamp) {
                    value = value.toString();
                } else if (value != null && value instanceof java.sql.Date) {
                    value = value.toString();
                }
                row.add(value);
            }
            rows.add(row);
        }
        result.setRows(rows);
        return result;
    }

    private String buildCountSql(String sql) {
        String lowerSql = sql.toLowerCase();
        if (lowerSql.contains(" join ")) {
            return "SELECT COUNT(*) FROM (" + sql + ") AS count_table";
        }
        if (lowerSql.contains(" order by ")) {
            int orderIndex = lowerSql.lastIndexOf(" order by ");
            return "SELECT COUNT(*) " + sql.substring(sql.indexOf(" FROM "), orderIndex);
        }
        if (lowerSql.contains(" group by ")) {
            return "SELECT COUNT(*) FROM (" + sql + ") AS count_table";
        }
        if (lowerSql.contains(" limit ")) {
            return "SELECT COUNT(*) " + sql.substring(sql.indexOf(" FROM "), lowerSql.indexOf(" limit "));
        }
        return "SELECT COUNT(*) " + sql.substring(sql.indexOf(" FROM "));
    }

    private String buildPagedSql(String sql, String dbType, int page, int pageSize) {
        int start = (page - 1) * pageSize;
        String trimmedSql = sql.trim();
        if (trimmedSql.endsWith(";")) {
            trimmedSql = trimmedSql.substring(0, trimmedSql.length() - 1);
        }
        switch (dbType) {
            case "mysql":
            case "h2":
            case "oceanbase":
                return trimmedSql + " LIMIT " + start + ", " + pageSize;
            case "postgresql":
                return trimmedSql + " LIMIT " + pageSize + " OFFSET " + start;
            case "oracle":
                int endRow = page * pageSize;
                return "SELECT * FROM (SELECT t.*, ROWNUM rn FROM (" + trimmedSql + ") t WHERE ROWNUM <= " + endRow + ") WHERE rn > " + start;
            case "dm":
                int dmEnd = page * pageSize;
                return "SELECT * FROM (SELECT t.*, ROWNUM rn FROM (" + trimmedSql + ") t WHERE ROWNUM <= " + dmEnd + ") WHERE rn > " + start;
            case "gbase8a":
            case "argodb":
                return trimmedSql + " LIMIT " + start + "," + pageSize;
            default:
                return trimmedSql + " LIMIT " + start + ", " + pageSize;
        }
    }

    private long getCount(Connection conn, String countSql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        return 0;
    }

    private void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public void clearCachedDataSource(Long datasourceId) {
        cachedDataSources.remove(datasourceId);
    }

    public static class ColumnInfo {
        private String name;
        private int type;
        private String typeName;
        private int columnSize;
        private boolean nullable;
        private String remarks;
        private boolean primaryKey;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getTypeName() {
            return typeName;
        }

        public void setTypeName(String typeName) {
            this.typeName = typeName;
        }

        public int getColumnSize() {
            return columnSize;
        }

        public void setColumnSize(int columnSize) {
            this.columnSize = columnSize;
        }

        public boolean isNullable() {
            return nullable;
        }

        public void setNullable(boolean nullable) {
            this.nullable = nullable;
        }

        public String getRemarks() {
            return remarks;
        }

        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }

        public boolean isPrimaryKey() {
            return primaryKey;
        }

        public void setPrimaryKey(boolean primaryKey) {
            this.primaryKey = primaryKey;
        }
    }

    public static class QueryResult {
        private boolean success;
        private List<String> columnNames;
        private List<List<Object>> rows;
        private long total;
        private int affectedRows;
        private long executionTimeMs;
        private String errorMessage;

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public List<String> getColumnNames() {
            return columnNames;
        }

        public void setColumnNames(List<String> columnNames) {
            this.columnNames = columnNames;
        }

        public List<List<Object>> getRows() {
            return rows;
        }

        public void setRows(List<List<Object>> rows) {
            this.rows = rows;
        }

        public long getTotal() {
            return total;
        }

        public void setTotal(long total) {
            this.total = total;
        }

        public int getAffectedRows() {
            return affectedRows;
        }

        public void setAffectedRows(int affectedRows) {
            this.affectedRows = affectedRows;
        }

        public long getExecutionTimeMs() {
            return executionTimeMs;
        }

        public void setExecutionTimeMs(long executionTimeMs) {
            this.executionTimeMs = executionTimeMs;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}