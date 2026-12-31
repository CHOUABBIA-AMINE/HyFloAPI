/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TopologyProductRegisterQuery
 * @CreatedOn   : 12-31-2026
 * @UpdatedOn   : 12-31-2026
 *
 * @Type        : Class
 * @Layer       : Repository
 * @Module      : Modules / Engineering / Topology
 * @Package     : dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository
 *
 * @Description : Executes global product-code sorting against the existing authorized register predicates.
 */

package dz.sh.hyflo.modules.engineering.topology.infrastructure.persistence.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;
import java.util.function.Function;

import dz.sh.hyflo.modules.engineering.topology.domain.model.Pipeline;
import dz.sh.hyflo.modules.engineering.topology.domain.model.PipelineSystem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class TopologyProductRegisterQuery {
    private final EntityManager persistence;

    public TopologyProductRegisterQuery(EntityManager persistence) {
        this.persistence = persistence;
    }

    public Page<PipelineSystem> systems(Set<Long> owners, Long ownerId, Long productId,
            Long systemTypeId, Long statusId, String pattern, Pageable page, boolean descending,
            Function<Set<Long>, Map<Long, String>> resolve) {
        var params = parameters(owners, ownerId, productId, statusId, pattern);
        params.put("systemTypeId", systemTypeId);
        return sorted(PipelineSystem.class, PipelineSystemRepository.REGISTER_PREDICATES,
                "x.productId", params, page, descending, resolve);
    }

    public Page<Pipeline> pipelines(Set<Long> owners, Long systemId, Long ownerId, Long productId,
            Long pipelineTypeId, Long statusId, String pattern, Pageable page, boolean descending,
            Function<Set<Long>, Map<Long, String>> resolve) {
        var params = parameters(owners, ownerId, productId, statusId, pattern);
        params.put("systemId", systemId);
        params.put("pipelineTypeId", pipelineTypeId);
        return sorted(Pipeline.class, PipelineRepository.REGISTER_PREDICATES,
                "s.productId", params, page, descending, resolve);
    }

    private static Map<String, Object> parameters(Set<Long> owners, Long ownerId, Long productId,
            Long statusId, String pattern) {
        if (owners.isEmpty()) throw new IllegalArgumentException("Empty admitted owner scope");
        var params = new HashMap<String, Object>();
        params.put("owners", owners);
        params.put("ownerId", ownerId);
        params.put("productId", productId);
        params.put("statusId", statusId);
        params.put("pattern", pattern);
        return params;
    }

    // Query only grouped admitted IDs, resolve their recorded codes through the application callback,
    // and sort the complete filtered register in SQL before applying the requested page.
    private <T> Page<T> sorted(Class<T> model, String predicates, String productPath,
            Map<String, Object> params, Pageable page, boolean descending,
            Function<Set<Long>, Map<Long, String>> resolve) {
        var ids = bind(persistence.createQuery("select distinct " + productPath + " " + predicates,
                Long.class), params).getResultList();
        var requested = new HashSet<>(ids);
        requested.remove(null);
        var byId = resolve.apply(requested);
        var codes = new ArrayList<>(byId.entrySet());
        var order = Map.Entry.<Long, String>comparingByValue();
        if (descending) order = order.reversed();
        codes.sort(order.thenComparingLong(Map.Entry::getKey));

        var count = bind(persistence.createQuery("select count(x.id) " + predicates, Long.class), params)
                .getSingleResult();
        if (page.getOffset() >= count) return new PageImpl<>(List.of(), page, count);

        var ranking = new StringBuilder();
        var rankParams = new HashMap<String, Object>();
        if (!codes.isEmpty()) {
            ranking.append("case");
            for (int i = 0; i < codes.size(); i++) {
                String parameter = "rankProduct" + i;
                ranking.append(" when ").append(productPath).append(" = :").append(parameter)
                        .append(" then ").append(i);
                rankParams.put(parameter, codes.get(i).getKey());
            }
            // Unassigned and missing catalog references always follow recorded codes.
            ranking.append(" else ").append(codes.size()).append(" end asc, ");
        }
        var rows = bind(persistence.createQuery("select x " + predicates + " order by "
                + ranking + "x.id asc", model), params);
        bind(rows, rankParams);
        var graph = persistence.createEntityGraph(model);
        if (model.equals(PipelineSystem.class)) graph.addAttributeNodes("pipelineSystemType", "operationalStatus");
        else graph.addAttributeNodes("pipelineSystem", "pipelineType", "operationalStatus");
        rows.setHint("jakarta.persistence.fetchgraph", graph);
        rows.setFirstResult(Math.toIntExact(page.getOffset()));
        rows.setMaxResults(page.getPageSize());
        return new PageImpl<>(rows.getResultList(), page, count);
    }

    private static <T> TypedQuery<T> bind(TypedQuery<T> query, Map<String, Object> params) {
        params.forEach(query::setParameter);
        return query;
    }
}
