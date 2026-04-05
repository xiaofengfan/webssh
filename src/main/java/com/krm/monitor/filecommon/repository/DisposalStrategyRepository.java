package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.DisposalStrategy;
import com.krm.monitor.filecommon.model.AppService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisposalStrategyRepository extends JpaRepository<DisposalStrategy, Long> {
    
    List<DisposalStrategy> findByService(AppService service);
    
    List<DisposalStrategy> findByServiceId(Long serviceId);
    
    List<DisposalStrategy> findByEnabled(Boolean enabled);
    
    List<DisposalStrategy> findByServiceIdAndEnabled(Long serviceId, Boolean enabled);
    
    List<DisposalStrategy> findByAutoHandling(Boolean autoHandling);
}