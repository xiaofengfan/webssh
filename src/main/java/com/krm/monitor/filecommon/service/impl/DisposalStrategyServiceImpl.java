package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.DisposalStrategy;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.repository.DisposalStrategyRepository;
import com.krm.monitor.filecommon.service.DisposalStrategyService;
import com.krm.monitor.filecommon.service.ConfigVersionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class DisposalStrategyServiceImpl implements DisposalStrategyService {
    
    private static final Logger logger = LoggerFactory.getLogger(DisposalStrategyServiceImpl.class);
    
    @Autowired
    private DisposalStrategyRepository disposalStrategyRepository;
    
    @Autowired
    private ConfigVersionService configVersionService;
    
    @Override
    @Transactional
    public DisposalStrategy saveStrategy(DisposalStrategy strategy) {
        boolean isNew = strategy.getId() == null;
        String changeType = isNew ? "create" : "update";
        String changeDescription = isNew ? "创建处置策略" : "更新处置策略";
        
        if (isNew) {
            strategy.setCreatedAt(new Date());
        }
        strategy.setUpdatedAt(new Date());
        logger.info("Saving disposal strategy: {}", strategy.getName());
        
        DisposalStrategy saved = disposalStrategyRepository.save(strategy);
        
        configVersionService.recordChange(saved.getId(), "disposal_strategy", changeType, 
                changeDescription + ": " + saved.getName(), "system", saved);
        
        return saved;
    }
    
    @Override
    public DisposalStrategy getStrategyById(Long id) {
        return disposalStrategyRepository.findById(id).orElse(null);
    }
    
    @Override
    public List<DisposalStrategy> getAllStrategies() {
        return disposalStrategyRepository.findAll();
    }
    
    @Override
    public List<DisposalStrategy> getStrategiesByService(AppService service) {
        return disposalStrategyRepository.findByService(service);
    }
    
    @Override
    public List<DisposalStrategy> getStrategiesByServiceId(Long serviceId) {
        return disposalStrategyRepository.findByServiceId(serviceId);
    }
    
    @Override
    public List<DisposalStrategy> getEnabledStrategies() {
        return disposalStrategyRepository.findByEnabled(true);
    }
    
    @Override
    public List<DisposalStrategy> getEnabledStrategiesByServiceId(Long serviceId) {
        return disposalStrategyRepository.findByServiceIdAndEnabled(serviceId, true);
    }
    
    @Override
    public List<DisposalStrategy> getAutoHandlingStrategies() {
        return disposalStrategyRepository.findByAutoHandling(true);
    }
    
    @Override
    @Transactional
    public boolean deleteStrategy(Long id) {
        if (disposalStrategyRepository.existsById(id)) {
            disposalStrategyRepository.deleteById(id);
            logger.info("Deleted disposal strategy with id: {}", id);
            return true;
        }
        return false;
    }
    
    @Override
    @Transactional
    public DisposalStrategy updateStrategyStatus(Long id, Boolean enabled) {
        DisposalStrategy strategy = getStrategyById(id);
        if (strategy != null) {
            strategy.setEnabled(enabled);
            strategy.setUpdatedAt(new Date());
            return disposalStrategyRepository.save(strategy);
        }
        return null;
    }
    
    @Override
    @Transactional
    public DisposalStrategy updateAutoHandling(Long id, Boolean autoHandling) {
        DisposalStrategy strategy = getStrategyById(id);
        if (strategy != null) {
            strategy.setAutoHandling(autoHandling);
            strategy.setUpdatedAt(new Date());
            return disposalStrategyRepository.save(strategy);
        }
        return null;
    }
}