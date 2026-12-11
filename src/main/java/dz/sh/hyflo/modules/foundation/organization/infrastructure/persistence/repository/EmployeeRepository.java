/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : EmployeeRepository
 * @CreatedOn   : 11-24-2026
 * @UpdatedOn   : 11-24-2026
 *
 * @Type        : Interface
 * @Layer       : Repository
 * @Module      : Modules / Foundation / Organization
 * @Package     : dz.sh.hyflo.modules.foundation.organization.infrastructure.persistence.repository
 *
 * @Description : Locks an employee while an assignment change is applied.
 *
 */

package dz.sh.hyflo.modules.foundation.organization.infrastructure.persistence.repository;

import java.util.Optional;

import dz.sh.hyflo.modules.foundation.organization.domain.model.Employee;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends Repository<Employee, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Employee e where e.id = :id")
    Optional<Employee> findByIdForUpdate(@Param("id") long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Employee e join fetch e.employeeStatus where e.id = :id")
    Optional<Employee> findForAssociation(@Param("id") long id);

    Employee save(Employee employee);

    String OWNED = """
        exists (select a.id from EmployeeAssignment a where a.employee.id = e.id)
        and not exists (select a.id from EmployeeAssignment a where a.employee.id = e.id
          and a.organizationUnit.id not in :units)
        """;

    @Query("select e from Employee e where e.id = :id and " + OWNED)
    Optional<Employee> findOwned(long id, Set<Long> units);

    @Query("select e from Employee e where e.id > :after and " + OWNED + """
        and (lower(e.employeeNumber) like :prefix escape '!' or lower(e.firstNameAr) like :prefix escape '!'
          or lower(e.lastNameAr) like :prefix escape '!' or lower(e.firstNameLt) like :prefix escape '!'
          or lower(e.lastNameLt) like :prefix escape '!')
        order by e.id
        """)
    List<Employee> managementPage(Set<Long> units, long after, String prefix, Pageable page);
}
