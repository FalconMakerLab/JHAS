package com.falcon.jhas.service.impl;

import com.falcon.jhas.domain.UnitOfMeasure;
import com.falcon.jhas.dto.UnitOfMeasureDTO;
import com.falcon.jhas.repository.UnitOfMeasureRepo;
import com.falcon.jhas.service.UnitOfMeasureService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class UnitOfMeasureServiceImpl implements UnitOfMeasureService {
    private final Logger log = LoggerFactory.getLogger(UnitOfMeasureServiceImpl.class);

    private final UnitOfMeasureRepo unitOfMeasureRepo;

    public UnitOfMeasureServiceImpl(UnitOfMeasureRepo unitOfMeasureRepo) {
        this.unitOfMeasureRepo = unitOfMeasureRepo;
    }

    @Override
    public Mono<UnitOfMeasureDTO> save(UnitOfMeasureDTO unitOfMeasure) {
        log.debug("Request for save unitOfMeasure: {}", unitOfMeasure);
        return unitOfMeasureRepo.save(UnitOfMeasure.from(unitOfMeasure)).map(savedUnit ->
                new UnitOfMeasureDTO(savedUnit.getName(), savedUnit.getShortcut(), savedUnit.getDescription())
        );
    }

    @Override
    public Mono<Void> delete(UnitOfMeasureDTO unitOfMeasureDTO) {
        log.debug("Request for delete unitOfMeasure: {}", unitOfMeasureDTO);
        return unitOfMeasureRepo.delete(UnitOfMeasure.from(unitOfMeasureDTO));
    }
}
