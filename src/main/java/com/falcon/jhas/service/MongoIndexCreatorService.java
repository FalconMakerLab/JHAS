package com.falcon.jhas.service;

import reactor.core.publisher.Mono;

public interface MongoIndexCreatorService {
    Mono<Void> ensureIndexCreation();

}
