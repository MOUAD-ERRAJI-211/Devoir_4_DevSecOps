package ma.inpt.registry.service;

import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.model.Ids;
import ma.inpt.registry.query.OffsetPageRequest;
import ma.inpt.registry.query.PageParams;
import ma.inpt.registry.query.SortSpec;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.function.Function;

/**
 * Pagination commune : 5 <= limit <= 50 (20 par defaut).
 * Devoir 3 : deux modes, par page (?page=) ou par decalage (?offset=), et tri multi-criteres (?sort=).
 */
public final class Paging {

    public static final int DEFAULT_LIMIT = 20;
    public static final int MIN_LIMIT = 5;
    public static final int MAX_LIMIT = 50;

    private Paging() {
    }

    public static Pageable of(PageParams p, SortSpec spec) {
        PageParams params = p == null ? new PageParams(null, null, null, null) : p;
        int limit = params.limit() == null ? DEFAULT_LIMIT : params.limit();
        if (limit < MIN_LIMIT || limit > MAX_LIMIT) {
            throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.paging", MIN_LIMIT, MAX_LIMIT);
        }
        if (params.page() != null && params.offset() != null) {
            throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.paging.both");
        }
        var sort = spec.parse(params.sort());
        if (params.offset() != null) {
            if (params.offset() < 0) {
                throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.paging", MIN_LIMIT, MAX_LIMIT);
            }
            return new OffsetPageRequest(params.offset(), limit, sort);
        }
        int page = params.page() == null ? 0 : params.page();
        if (page < 0) {
            throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.paging", MIN_LIMIT, MAX_LIMIT);
        }
        return PageRequest.of(page, limit, sort);
    }

    /** Pagination sans tri (tags : l'ordre est fixe par la requete). */
    public static Pageable unsorted(PageParams p) {
        PageParams params = p == null ? new PageParams(null, null, null, null) : p;
        Pageable checked = of(new PageParams(params.page(), params.offset(), params.limit(), null), SortSpec.MODELS);
        return params.offset() != null
                ? new OffsetPageRequest(checked.getOffset(), checked.getPageSize(), org.springframework.data.domain.Sort.unsorted())
                : PageRequest.of(checked.getPageNumber(), checked.getPageSize());
    }

    public static <E, V> PageResponse<V> toResponse(Page<E> page, Function<E, V> mapper) {
        return new PageResponse<>(page.getContent().stream().map(mapper).toList(),
                page.getTotalElements(), page.getNumber(), page.getSize(), page.getPageable().getOffset());
    }

    /** Un id de l'URL doit faire 24 caracteres hexadecimaux, sinon PARAMS_NOT_VALID. */
    public static void checkId(String id) {
        if (!Ids.isValid(id)) {
            throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.id.invalid", id);
        }
    }
}
