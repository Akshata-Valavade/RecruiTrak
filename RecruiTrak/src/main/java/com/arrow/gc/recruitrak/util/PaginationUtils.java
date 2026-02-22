
package com.arrow.gc.recruitrak.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class PaginationUtils {

    private PaginationUtils() {
        // Private constructor to prevent instantiation

    }

    public static Pageable createPageable(int pageSize, int pageNumber, String sortField) {
        if (pageNumber == 0 && pageSize == 0) {
            pageSize = Integer.MAX_VALUE;
        } else {
            pageNumber = pageNumber > 0 ? pageNumber - 1 : 0;
        }
        return PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, sortField));
    }
}
