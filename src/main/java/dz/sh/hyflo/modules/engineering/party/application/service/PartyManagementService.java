/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PartyManagementService
 * @CreatedOn   : 12-12-2026
 * @UpdatedOn   : 12-12-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Party
 * @Package     : dz.sh.hyflo.modules.engineering.party.application.service
 *
 * @Description : Coordinates authorized Party changes, role history and read projections.
 */

package dz.sh.hyflo.modules.engineering.party.application.service;

import dz.sh.hyflo.modules.coordination.audit.application.service.PartyManagementAuditService;
import dz.sh.hyflo.modules.coordination.audit.application.service.PartyManagementAuditService.Change;
import dz.sh.hyflo.modules.engineering.party.domain.model.*;
import dz.sh.hyflo.modules.engineering.party.infrastructure.persistence.repository.*;
import dz.sh.hyflo.modules.foundation.identity.application.service.PartyManagementAuthorizationService;
import dz.sh.hyflo.modules.foundation.identity.application.service.SessionAuthenticationService.CurrentIdentity;
import dz.sh.hyflo.modules.foundation.reference.application.service.PartyGeographyService;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.function.ToLongFunction;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class PartyManagementService {
    private static final PageRequest WINDOW = PageRequest.of(0, 101);
    private final PartyManagementAuthorizationService access;
    private final PartyManagementAuditService audit;
    private final PartyGeographyService geography;
    private final PartyRepository parties;
    private final PartyAddressRepository addresses;
    private final PartyContactPointRepository contacts;
    private final PartyRoleAssignmentRepository assignments;
    private final PartyTypeRepository types;
    private final PartyStatusRepository statuses;
    private final PartyRoleRepository roles;

    public record Page<T>(List<T> items, Long nextAfterId) {}

    public record PartyRecordView(
            long id,
            String code,
            String legalName,
            String tradeName,
            String shortName,
            String registrationNumber,
            String taxIdentifier,
            Long countryId,
            long partyTypeId,
            String partyTypeCode,
            String partyTypeLabel,
            long partyStatusId,
            String partyStatusCode,
            String partyStatusLabel) {}

    public record AddressRecordView(
            long id,
            long partyId,
            String address,
            String postalCode,
            boolean primaryAddress,
            Long countryId,
            Long localityId) {}

    public record ContactRecordView(
            long id,
            long partyId,
            String contactTypeCode,
            String value,
            boolean primaryContact) {}

    public record RoleAssignmentRecordView(
            long id,
            long partyId,
            long partyRoleId,
            String partyRoleCode,
            String partyRoleLabel,
            LocalDate validFrom,
            LocalDate validTo) {}

    public record LookupEntryView(
            long id,
            String code,
            String label,
            boolean active,
            Long countryId) {}

    public record Profile(
            String legalName,
            String tradeName,
            String shortName,
            String registrationNumber,
            String taxIdentifier,
            Long countryId,
            long partyTypeId) {}

    public record Address(
            String address,
            String postalCode,
            boolean primaryAddress,
            Long countryId,
            Long localityId) {}

    public record Contact(
            String contactTypeCode,
            String value,
            boolean primaryContact) {}
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<PartyRecordView> parties(CurrentIdentity user, long after, String search, Locale locale) {
        access.read(user);
        String value = search == null ? "" : search.strip().toLowerCase(Locale.ROOT);
        if (value.length() > 120) throw new IllegalArgumentException();
        String prefix = value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        return page(parties.search(cursor(after), prefix, WINDOW).stream().map(p -> view(p, locale)).toList(),
                PartyRecordView::id);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PartyRecordView party(CurrentIdentity user, long id, Locale locale) {
        return view(read(user, id), locale);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<AddressRecordView> addresses(CurrentIdentity user, long id, long after) {
        read(user, id);
        return page(addresses.findByPartyIdAndIdGreaterThanOrderById(id, cursor(after), WINDOW).stream()
                .map(PartyManagementService::view).toList(), AddressRecordView::id);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<ContactRecordView> contacts(CurrentIdentity user, long id, long after) {
        read(user, id);
        return page(contacts.findByPartyIdAndIdGreaterThanOrderById(id, cursor(after), WINDOW).stream()
                .map(PartyManagementService::view).toList(), ContactRecordView::id);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<RoleAssignmentRecordView> assignments(CurrentIdentity user, long id, long after, Locale locale) {
        read(user, id);
        return page(assignments.findByPartyIdAndIdGreaterThanOrderById(id, cursor(after), WINDOW).stream()
                .map(a -> view(a, locale)).toList(), RoleAssignmentRecordView::id);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<LookupEntryView> lookups(CurrentIdentity user, String catalog, long after, Long countryId, Locale locale) {
        access.read(user);
        cursor(after);
        if (countryId != null && !"localities".equals(catalog)) throw new IllegalArgumentException();
        List<LookupEntryView> entries = switch (catalog) {
            case "party-types" -> types.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(r -> new LookupEntryView(r.getId(), r.getCode(),
                            label(r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn(), locale), true, null)).toList();
            case "party-statuses" -> statuses.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(r -> new LookupEntryView(r.getId(), r.getCode(),
                            label(r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn(), locale), true, null)).toList();
            case "party-roles" -> roles.findByActiveTrueAndIdGreaterThanOrderById(after, WINDOW).stream()
                    .map(r -> new LookupEntryView(r.getId(), r.getCode(),
                            label(r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn(), locale), true, null)).toList();
            case "countries", "localities" -> ("countries".equals(catalog)
                    ? geography.countries(after) : geography.localities(after, countryId)).stream()
                    .map(c -> new LookupEntryView(c.id(), c.code(), label(c.code(), c.ar(), c.fr(), c.en(), locale),
                            true, c.countryId())).toList();
            default -> throw new IllegalArgumentException();
        };
        return page(entries, LookupEntryView::id);
    }

    public PartyRecordView create(CurrentIdentity user, String code, Profile p, long statusId, String reason, Locale locale) {
        access.write(user);
        var type = type(p.partyTypeId());
        var status = status(statusId);
        geography.validate(p.countryId(), null);
        access.write(user);
        var row = parties.save(new Party(code, p.legalName(), p.tradeName(), p.shortName(), p.registrationNumber(),
                p.taxIdentifier(), p.countryId(), type, status));
        var changes = profileChanges(null, p);
        changes.add(Change.value("code", null, row.getCode()));
        changes.add(Change.value("partyStatusId", null, statusId));
        record(user, "party.create", "Party", row.getId(), reason, changes);
        return view(row, locale);
    }

    public PartyRecordView amend(CurrentIdentity user, long id, Profile p, String reason, Locale locale) {
        var row = lock(user, id);
        var type = row.getPartyType().getId() == p.partyTypeId() ? row.getPartyType() : type(p.partyTypeId());
        if (!Objects.equals(row.getCountryId(), p.countryId())) geography.validate(p.countryId(), null);
        var changes = profileChanges(row, p);
        access.write(user);
        row.amend(p.legalName(), p.tradeName(), p.shortName(), p.registrationNumber(), p.taxIdentifier(), p.countryId(), type);
        record(user, "party.amend", "Party", id, reason, changes);
        return view(row, locale);
    }

    public PartyRecordView status(CurrentIdentity user, long id, long statusId, String reason, Locale locale) {
        var row = lock(user, id);
        long old = row.getPartyStatus().getId();
        if (old == statusId) throw new IllegalStateException();
        var next = status(statusId);
        access.write(user);
        row.changeStatus(next);
        record(user, "party.status", "Party", id, reason, List.of(Change.value("partyStatusId", old, statusId)));
        return view(row, locale);
    }

    public AddressRecordView createAddress(CurrentIdentity user, long id, Address a, String reason) {
        var party = lock(user, id);
        geography.validate(a.countryId(), a.localityId());
        access.write(user);
        var row = addresses.save(new PartyAddress(a.address(), a.postalCode(), a.primaryAddress(), a.countryId(), a.localityId(), party));
        record(user, "party-address.create", "PartyAddress", row.getId(), reason, addressChanges(id, null, a));
        return view(row);
    }

    public AddressRecordView amendAddress(CurrentIdentity user, long id, long addressId, Address a, String reason) {
        lock(user, id);
        var row = addresses.findByPartyIdAndId(id, positive(addressId)).orElseThrow(PartyManagementService::denied);
        if (!Objects.equals(row.getCountryId(), a.countryId()) || !Objects.equals(row.getLocalityId(), a.localityId()))
            geography.validate(a.countryId(), a.localityId());
        var changes = addressChanges(id, row, a);
        access.write(user);
        row.amend(a.address(), a.postalCode(), a.primaryAddress(), a.countryId(), a.localityId());
        record(user, "party-address.amend", "PartyAddress", addressId, reason, changes);
        return view(row);
    }

    public ContactRecordView createContact(CurrentIdentity user, long id, Contact c, String reason) {
        var party = lock(user, id);
        var row = checkedContact(party, null, c);
        access.write(user);
        contacts.save(row);
        record(user, "party-contact.create", "PartyContactPoint", row.getId(), reason,
                List.of(parent(id), Change.privateField("value"), Change.value("contactTypeCode", null, row.getContactTypeCode()),
                        Change.value("primaryContact", null, row.isPrimaryContact())));
        return view(row);
    }

    public ContactRecordView amendContact(CurrentIdentity user, long id, long contactId, Contact c, String reason) {
        var party = lock(user, id);
        var row = contacts.findByPartyIdAndId(id, positive(contactId)).orElseThrow(PartyManagementService::denied);
        var changes = new ArrayList<Change>();
        changes.add(parent(id));
        masked(changes, "value", row.getValue(), c.value());
        var candidate = checkedContact(party, contactId, c);
        String old = row.getContactTypeCode();
        changes.add(Change.value("primaryContact", row.isPrimaryContact(), c.primaryContact()));
        access.write(user);
        row.amend(candidate.getContactTypeCode(), candidate.getValue(), candidate.isPrimaryContact());
        changes.add(Change.value("contactTypeCode", old, row.getContactTypeCode()));
        record(user, "party-contact.amend", "PartyContactPoint", contactId, reason, changes);
        return view(row);
    }

    private PartyContactPoint checkedContact(Party party, Long currentId, Contact c) {
        // Check the normalized key under the parent lock before a duplicate-key error could log the value.
        var candidate = new PartyContactPoint(c.contactTypeCode(), c.value(), c.primaryContact(), party);
        if (contacts.findByPartyIdAndContactTypeCodeAndValue(party.getId(), candidate.getContactTypeCode(), candidate.getValue())
                .filter(existing -> !existing.getId().equals(currentId)).isPresent()) throw new IllegalStateException();
        return candidate;
    }

    public RoleAssignmentRecordView assign(CurrentIdentity user, long id, long roleId, LocalDate start, LocalDate end,
            String reason, Locale locale) {
        var party = lock(user, id);
        type(party.getPartyType().getId());
        status(party.getPartyStatus().getId());
        var role = roles.lockForParty(positive(roleId)).filter(PartyRole::isActive).orElseThrow(IllegalStateException::new);
        if (start.isBefore(LocalDate.now(ZoneOffset.UTC)) || (end != null && !end.isAfter(start))
                || !assignments.overlapping(id, roleId, start, end, PageRequest.of(0, 1)).isEmpty())
            throw new IllegalStateException();
        access.write(user);
        var row = assignments.save(new PartyRoleAssignment(start, end, party, role));
        record(user, "party-role.assign", "PartyRoleAssignment", row.getId(), reason, List.of(parent(id),
                Change.value("partyRoleId", null, roleId), Change.value("validFrom", null, start),
                Change.value("validTo", null, end)));
        return view(row, locale);
    }

    public RoleAssignmentRecordView end(CurrentIdentity user, long id, long assignmentId, LocalDate end,
            String reason, Locale locale) {
        lock(user, id);
        var row = assignments.findByPartyIdAndId(id, positive(assignmentId)).orElseThrow(PartyManagementService::denied);
        var old = row.getValidTo();
        access.write(user);
        row.endOn(end, LocalDate.now(ZoneOffset.UTC));
        record(user, "party-role.end", "PartyRoleAssignment", assignmentId, reason, List.of(parent(id),
                Change.value("partyRoleId", row.getPartyRole().getId(), row.getPartyRole().getId()),
                Change.value("validTo", old, end)));
        return view(row, locale);
    }

    private Party read(CurrentIdentity user, long id) {
        access.read(user);
        return parties.findById(positive(id)).orElseThrow(PartyManagementService::denied);
    }

    private Party lock(CurrentIdentity user, long id) {
        access.write(user);
        var party = parties.lockForParty(positive(id)).orElseThrow(PartyManagementService::denied);
        access.write(user);
        return party;
    }

    private PartyType type(long id) {
        return types.lockForParty(positive(id)).filter(PartyType::isActive).orElseThrow(IllegalStateException::new);
    }

    private PartyStatus status(long id) {
        return statuses.lockForParty(positive(id)).filter(PartyStatus::isActive).orElseThrow(IllegalStateException::new);
    }

    private void record(CurrentIdentity user, String action, String target, long id, String reason, List<Change> changes) {
        var actor = access.write(user);
        audit.management(action, target, id, actor.id(), actor.name(), reason, UUID.randomUUID().toString(), changes);
    }

    private static Change parent(long id) {
        return Change.value("partyId", null, id);
    }

    private static List<Change> profileChanges(Party old, Profile p) {
        var fields = new ArrayList<Change>();
        fields.add(Change.value("partyTypeId", old == null ? null : old.getPartyType().getId(), p.partyTypeId()));
        fields.add(Change.value("countryId", old == null ? null : old.getCountryId(), p.countryId()));
        masked(fields, "legalName", old == null ? null : old.getLegalName(), p.legalName());
        masked(fields, "tradeName", old == null ? null : old.getTradeName(), p.tradeName());
        masked(fields, "shortName", old == null ? null : old.getShortName(), p.shortName());
        masked(fields, "registrationNumber", old == null ? null : old.getRegistrationNumber(), p.registrationNumber());
        masked(fields, "taxIdentifier", old == null ? null : old.getTaxIdentifier(), p.taxIdentifier());
        return fields;
    }

    private static List<Change> addressChanges(long id, PartyAddress old, Address a) {
        var fields = new ArrayList<Change>();
        fields.add(parent(id));
        fields.add(Change.value("primaryAddress", old == null ? null : old.isPrimaryAddress(), a.primaryAddress()));
        fields.add(Change.value("countryId", old == null ? null : old.getCountryId(), a.countryId()));
        fields.add(Change.value("localityId", old == null ? null : old.getLocalityId(), a.localityId()));
        masked(fields, "address", old == null ? null : old.getAddress(), a.address());
        masked(fields, "postalCode", old == null ? null : old.getPostalCode(), a.postalCode());
        return fields;
    }

    private static void masked(List<Change> fields, String field, String before, String after) {
        if (!Objects.equals(before, after)) fields.add(Change.privateField(field));
    }

    private static PartyRecordView view(Party p, Locale locale) {
        var t = p.getPartyType();
        var s = p.getPartyStatus();
        return new PartyRecordView(p.getId(), p.getCode(), p.getLegalName(), p.getTradeName(), p.getShortName(),
                p.getRegistrationNumber(), p.getTaxIdentifier(), p.getCountryId(), t.getId(), t.getCode(),
                label(t.getCode(), t.getNameAr(), t.getNameFr(), t.getNameEn(), locale), s.getId(), s.getCode(),
                label(s.getCode(), s.getNameAr(), s.getNameFr(), s.getNameEn(), locale));
    }

    private static AddressRecordView view(PartyAddress a) {
        return new AddressRecordView(a.getId(), a.getParty().getId(), a.getAddress(), a.getPostalCode(),
                a.isPrimaryAddress(), a.getCountryId(), a.getLocalityId());
    }

    private static ContactRecordView view(PartyContactPoint c) {
        return new ContactRecordView(c.getId(), c.getParty().getId(), c.getContactTypeCode(), c.getValue(), c.isPrimaryContact());
    }

    private static RoleAssignmentRecordView view(PartyRoleAssignment a, Locale locale) {
        var r = a.getPartyRole();
        return new RoleAssignmentRecordView(a.getId(), a.getParty().getId(), r.getId(), r.getCode(),
                label(r.getCode(), r.getNameAr(), r.getNameFr(), r.getNameEn(), locale), a.getValidFrom(), a.getValidTo());
    }

    private static String label(String code, String ar, String fr, String en, Locale locale) {
        String selected = switch (locale.getLanguage()) {
            case "ar" -> ar;
            case "fr" -> fr;
            default -> en;
        };
        for (String value : new String[]{selected, en, fr, ar})
            if (value != null && !value.isBlank()) return value;
        return code;
    }

    private static <T> Page<T> page(List<T> rows, ToLongFunction<T> id) {
        if (rows.size() <= 100) return new Page<>(rows, null);
        return new Page<>(rows.subList(0, 100), id.applyAsLong(rows.get(99)));
    }

    private static long cursor(long id) {
        if (id < 0) throw new IllegalArgumentException();
        return id;
    }

    private static long positive(long id) {
        if (id <= 0) throw new IllegalArgumentException();
        return id;
    }

    private static AccessDeniedException denied() {
        return new AccessDeniedException("Access denied");
    }
}
