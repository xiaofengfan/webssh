package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.DisposalStrategy;
import com.krm.monitor.filecommon.model.AppService;

import java.util.List;

public interface DisposalStrategyService {
    
    DisposalStrategy saveStrategy(DisposalStrategy strategy);
    
    DisposalStrategy getStrategyById(Long id);
    
    List<DisposalStrategy> getAllStrategies();
    
    List<DisposalStrategy> getStrategiesByService(AppService service);
    
    List<DisposalStrategy> getStrategiesByServiceId(Long serviceId);
    
    List<DisposalStrategy> getEnabledStrategies();
    
    List<DisposalStrategy> getEnabledStrategiesByServiceId(Long serviceId);
    
    List<DisposalStrategy> getAutoHandlingStrategies();
    
    boolean deleteStrategy(Long id);
    
    DisposalStrategy updateStrategyStatus(Long id, Boolean enabled);
    
    DisposalStrategy updateAutoHandling(Long id, Boolean autoHandling);
}