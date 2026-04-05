package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.SystemResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

/**
 * 系统资源历史数据仓库
 */
public interface SystemResourceRepository extends JpaRepository<SystemResource, Long> {

    /**
     * 获取指定时间范围内的系统资源历史数据
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 系统资源历史数据列表
     */
    List<SystemResource> findByTimestampBetween(Date startTime, Date endTime);

    /**
     * 获取最近N分钟的系统资源历史数据
     * @param minutes 分钟数
     * @return 系统资源历史数据列表
     */
    @Query("SELECT s FROM SystemResource s WHERE s.timestamp >= :startTime ORDER BY s.timestamp ASC")
    List<SystemResource> findLastMinutes(@Param("startTime") Date startTime);

    /**
     * 删除指定时间之前的系统资源历史数据
     * @param beforeTime 时间点
     */
    void deleteByTimestampBefore(Date beforeTime);

    /**
     * 获取指定时间范围内的平均CPU使用率
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 平均CPU使用率
     */
    @Query("SELECT AVG(s.cpuUsage) FROM SystemResource s WHERE s.timestamp BETWEEN :startTime AND :endTime")
    Double findAverageCpuUsage(@Param("startTime") Date startTime, @Param("endTime") Date endTime);

    /**
     * 获取指定时间范围内的平均内存使用率
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 平均内存使用率
     */
    @Query("SELECT AVG(s.memoryUsage) FROM SystemResource s WHERE s.timestamp BETWEEN :startTime AND :endTime")
    Double findAverageMemoryUsage(@Param("startTime") Date startTime, @Param("endTime") Date endTime);

    /**
     * 获取指定时间范围内的平均磁盘使用率
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 平均磁盘使用率
     */
    @Query("SELECT AVG(s.diskUsage) FROM SystemResource s WHERE s.timestamp BETWEEN :startTime AND :endTime")
    Double findAverageDiskUsage(@Param("startTime") Date startTime, @Param("endTime") Date endTime);

    /**
     * 获取指定时间范围内的最高CPU使用率
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 最高CPU使用率
     */
    @Query("SELECT MAX(s.cpuUsage) FROM SystemResource s WHERE s.timestamp BETWEEN :startTime AND :endTime")
    Double findMaxCpuUsage(@Param("startTime") Date startTime, @Param("endTime") Date endTime);

    /**
     * 获取指定时间范围内的最低CPU使用率
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 最低CPU使用率
     */
    @Query("SELECT MIN(s.cpuUsage) FROM SystemResource s WHERE s.timestamp BETWEEN :startTime AND :endTime")
    Double findMinCpuUsage(@Param("startTime") Date startTime, @Param("endTime") Date endTime);
}