/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : RegisterPageQuery
 * @CreatedOn   : 2026-12-28
 * @UpdatedOn   : 2026-12-28
 *
 * @Type        : Record
 * @Layer       : Kernel
 * @Package     : dz.sh.hyflo.kernel.pagination
 *
 * @Description : Immutable framework-independent register page query.
 */

package dz.sh.hyflo.kernel.pagination;

import java.util.Objects;

/**
 * Immutable, framework-independent pagination request.
 * Resource-specific sorting fields must be validated by the owning application service.
 *
 * @param page zero-based page index
 * @param size requested number of records
 * @param search optional normalized search expression
 * @param sortField requested sorting field
 * @param sortDirection requested sorting direction
 */
public record RegisterPageQuery(
        int page,
        int size,
        String search,
        String sortField,
        SortDirection sortDirection
) {
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 25;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 100;
    public static final String DEFAULT_SORT_FIELD = "code";

    public RegisterPageQuery {
        if (page < 0) {
            throw new IllegalArgumentException("Page index must be nonnegative.");
        }
        if (size < MIN_SIZE || size > MAX_SIZE) {
            throw new IllegalArgumentException(
                    "Page size must be between " + MIN_SIZE + " and " + MAX_SIZE + "."
            );
        }
        search = normalize(search);
        sortField = Objects.requireNonNull(normalize(sortField), "Sort field is required.");
        sortDirection = Objects.requireNonNull(sortDirection, "Sort direction is required.");
    }

    public static RegisterPageQuery defaults() {
        return new RegisterPageQuery(
                DEFAULT_PAGE, DEFAULT_SIZE, null, DEFAULT_SORT_FIELD, SortDirection.ASC
        );
    }

    public long offset() {
        return (long) page * size;
    }

    public boolean hasSearch() {
        return search != null;
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.strip();
        return normalized.isEmpty() ? null : normalized;
    }

    public enum SortDirection {
        ASC,
        DESC
    }
}
