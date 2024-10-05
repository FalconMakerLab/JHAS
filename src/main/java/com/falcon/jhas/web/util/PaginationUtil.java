package com.falcon.jhas.web.util;

import com.falcon.jhas.service.exception.PaginationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.server.ServerRequest;

import java.util.Optional;

public final class PaginationUtil {

    public static final String PAGE_PARAM = "page";
    public static final String PAGE_SIZE_PARAM = "size";

    public static final String TOTAL_SIZE_HEADER = "X-Total-Size";

    public static final String PAGE_COUNT_HEADER = "X-Page-Count";

    public static final String PAGE_NUMBER_HEADER = "X-Page-Number";

    public static Pageable getPage(ServerRequest serverRequest) {
        Optional<String> optPage = serverRequest.queryParam(PAGE_PARAM);
        Optional<String> optSize = serverRequest.queryParam(PAGE_SIZE_PARAM);
        if (optPage.isEmpty() || optSize.isEmpty()) {
            throw new PaginationException("Page or size param not provided.");
        }
        return PageRequest.of(Integer.parseInt(optPage.get()), Integer.parseInt(optSize.get()));
    }

    public static <T> HttpHeaders createPaginationHeaders(Page<T> page) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(TOTAL_SIZE_HEADER, String.valueOf(page.getTotalElements()));
        headers.add(PAGE_COUNT_HEADER, String.valueOf(page.getTotalPages()));
        headers.add(PAGE_NUMBER_HEADER, String.valueOf(page.getNumber()));
//        headers.add("Content-Type", "application/json");
        return headers;
    }
}
