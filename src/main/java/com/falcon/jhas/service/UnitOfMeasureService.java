package com.falcon.jhas.service;

import com.falcon.jhas.dto.UnitOfMeasureDTO;
import reactor.core.publisher.Mono;

public interface UnitOfMeasureService {

    Mono<UnitOfMeasureDTO> save(UnitOfMeasureDTO unitOfMeasure);

    Mono<Void> delete(UnitOfMeasureDTO unitOfMeasureDTO);
}
