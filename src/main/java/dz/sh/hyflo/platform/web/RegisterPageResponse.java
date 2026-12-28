/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RegisterPageResponse
 * @CreatedOn   : 2026-12-28
 * @UpdatedOn   : 2026-12-28
 *
 * @Type        : Record
 * @Layer       : Platform / Web
 * @Package     : dz.sh.hyflo.platform.web
 *
 * @Description : Explicit REST representation of an authorized register page.
 */

package dz.sh.hyflo.platform.web;

import dz.sh.hyflo.kernel.pagination.RegisterPageResult;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/** Explicit REST representation of an authorized register page. */
public record RegisterPageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        long totalPages,
        boolean first,
        boolean last
) {
    public RegisterPageResponse {
        RegisterPageResult<T> result = new RegisterPageResult<>(
                content, page, size, totalElements);
        content = result.content();
        if (totalPages != result.totalPages()
                || first != result.first() || last != result.last()) {
            throw new IllegalArgumentException("Inconsistent page metadata.");
        }
    }

    /** Maps each application item to its explicit REST DTO. */
    public static <S, T> RegisterPageResponse<T> from(
            RegisterPageResult<S> result, Function<? super S, T> mapper) {
        Objects.requireNonNull(result, "result");
        Objects.requireNonNull(mapper, "mapper");
        return new RegisterPageResponse<>(
                result.content().stream().map(mapper).toList(),
                result.page(), result.size(), result.totalElements(),
                result.totalPages(), result.first(), result.last());
    }
}
