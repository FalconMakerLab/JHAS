package com.falcon.jhas.web.util;

import com.falcon.jhas.service.exception.PaginationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.reactive.function.server.ServerRequest;

import java.util.Optional;

public final class PaginationUtil {

    public static final String PAGE_PARAM = "page";
    public static final String PAGE_SIZE_PARAM = "size";

    public static Pageable getPage(ServerRequest serverRequest) {
        Optional<String> optPage = serverRequest.queryParam(PAGE_PARAM);
        Optional<String> optSize = serverRequest.queryParam(PAGE_SIZE_PARAM);
        if (optPage.isEmpty() || optSize.isEmpty()) {
            throw new PaginationException("Page or size param not provided.");
        }
        return PageRequest.of(Integer.parseInt(optPage.get()), Integer.parseInt(optSize.get()));
    }
}
