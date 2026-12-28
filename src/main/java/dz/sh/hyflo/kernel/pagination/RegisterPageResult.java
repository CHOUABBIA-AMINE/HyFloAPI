/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RegisterPageResult
 * @CreatedOn   : 2026-12-28
 * @UpdatedOn   : 2026-12-28
 *
 * @Type        : Record
 * @Layer       : Kernel
 * @Package     : dz.sh.hyflo.kernel.pagination
 *
 * @Description : Immutable authorized register page result.
 */

package dz.sh.hyflo.kernel.pagination;

import java.util.List;
import java.util.Objects;

/** Immutable result of an authorized, database-paginated register query. */
public record RegisterPageResult<T>(
        List<T> content,
        int page,
        int size,
        long totalElements
) {
    public RegisterPageResult {
        content = List.copyOf(Objects.requireNonNull(content, "content"));
        if (page < 0) {
            throw new IllegalArgumentException("Page index must be nonnegative.");
        }
        if (size < RegisterPageQuery.MIN_SIZE || size > RegisterPageQuery.MAX_SIZE) {
            throw new IllegalArgumentException("Invalid page size.");
        }
        if (totalElements < 0) {
            throw new IllegalArgumentException("Total elements must be nonnegative.");
        }
        long offset = (long) page * size;
        long expected = Math.min(size, Math.max(0L, totalElements - offset));
        if (content.size() != expected) {
            throw new IllegalArgumentException("Content and total elements are inconsistent.");
        }
    }

    public long totalPages() {
        return totalElements / size + (totalElements % size == 0 ? 0 : 1);
    }

    public boolean first() {
        return page == 0;
    }

    public boolean last() {
        return (long) page + 1 >= totalPages();
    }
}
