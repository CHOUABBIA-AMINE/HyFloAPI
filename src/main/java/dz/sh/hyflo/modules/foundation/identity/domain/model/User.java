/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : Abir MEDJERAB
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : User
 * @CreatedOn   : 06-26-2025
 * @UpdatedOn   : 11-26-2026
 *
 * @Type        : Class
 * @Layer       : Model
 * @Module      : Modules / Foundation / Identity
 * @Package     : dz.sh.hyflo.modules.foundation.identity.domain.model
 *
 * @Description : Represents a HyFlo account and its lifecycle.
 *
 */

package dz.sh.hyflo.modules.foundation.identity.domain.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "T_10_01_08", uniqueConstraints = {
    @UniqueConstraint(name = "T_10_01_08_UK_01", columnNames = {"F_06", "F_01"}),
    @UniqueConstraint(name = "T_10_01_08_UK_02", columnNames = {"F_02"}),
    @UniqueConstraint(name = "T_10_01_08_UK_03", columnNames = {"F_03"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    private static final Pattern USERNAME_FORMAT = Pattern.compile("[a-zA-Z0-9._-]{3,20}");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "F_00")
    private Long id;

    @NotBlank
    @Column(name = "F_01", length = 20, nullable = false)
    private String username;

    @NotBlank
    @Email
    @Size(max = 100)
    @Column(name = "F_02", length = 100, nullable = false)
    private String email;

    @Column(name = "F_03")
    private Long employeeId;

    @Column(name = "F_04")
    private Long profilePictureFileId;

    @NotNull
    @Positive
    @Column(name = "F_05", nullable = false, updatable = false)
    private Long owningOrganizationUnitId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_06", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_10_01_08_FK_01"))
    private IdentityProvider identityProvider;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_07", referencedColumnName = "F_00", nullable = false, foreignKey = @ForeignKey(name = "T_10_01_08_FK_02"))
    private UserStatus userStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "F_08", referencedColumnName = "F_00", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "T_10_01_08_FK_03"))
    private UserType userType;

    @Version
    @Column(name = "A_01", nullable = false)
    private Long version;

    public User(IdentityProvider identityProvider, String username, String email, Long employeeId, long owningOrganizationUnitId, UserStatus pendingStatus, UserType userType) {
        this.identityProvider = Objects.requireNonNull(identityProvider, "Identity provider is required");
        this.username = normalizeUsername(username);
        this.email = Objects.requireNonNull(email, "Email is required");
        if (owningOrganizationUnitId <= 0) {
            throw new IllegalArgumentException("Owning company must be positive");
        }
        this.owningOrganizationUnitId = owningOrganizationUnitId;
        this.userStatus = requireStatus(pendingStatus, UserStatus.PENDING_CODE);
        this.userType = Objects.requireNonNull(userType, "User type is required");
        if (employeeId != null) linkEmployee(employeeId);
    }

    public void linkEmployee(long employeeId) {
        if (employeeId <= 0 || !userType.hasCode(UserType.HUMAN_CODE)) {
            throw new IllegalArgumentException("Invalid employee association");
        }
        if (this.employeeId != null || userStatus.hasCode(UserStatus.DISABLED_CODE)) {
            throw new IllegalStateException("Employee association rejected");
        }
        this.employeeId = employeeId;
    }

    public void unlinkEmployee() {
        if (!userType.hasCode(UserType.HUMAN_CODE) || employeeId == null) {
            throw new IllegalStateException("Employee association rejected");
        }
        employeeId = null;
    }

    public static boolean validContactEmail(String email) {
        return email != null && !email.isBlank() && email.length() <= 100
                && !"hyflo-bootstrap@hyflo.invalid".equalsIgnoreCase(email)
                && email.codePoints().noneMatch(c -> Character.isWhitespace(c) || Character.isSpaceChar(c)
                        || Character.isISOControl(c))
                && email.matches("[^@]+@[^@]+");
    }

    public void changeEmail(String email) {
        if (!validContactEmail(email)) throw new IllegalArgumentException("Invalid contact email");
        if (!userType.hasCode(UserType.HUMAN_CODE) || !userStatus.hasCode(UserStatus.ACTIVE_CODE)
                || "hyflo-bootstrap".equals(username) || !identityProvider.isEnabled()
                || !IdentityProvider.LOCAL_CODE.equals(identityProvider.getCode())) {
            throw new IllegalStateException("Contact email change rejected");
        }
        this.email = email;
    }

    public void changeProfilePicture(Long fileId) {
        if (fileId != null && fileId <= 0) {
            throw new IllegalArgumentException("Profile picture file ID must be positive");
        }
        profilePictureFileId = fileId;
    }

    public static String normalizeUsername(String username) {
        String candidate = Objects.requireNonNull(username, "Username is required").strip();
        if (!USERNAME_FORMAT.matcher(candidate).matches()) {
            throw new IllegalArgumentException("Username must contain 3 to 20 letters, digits, dots, hyphens, or underscores");
        }
        return candidate.toLowerCase(Locale.ROOT);
    }

    public void activate(LocalCredential credential, UserStatus activeStatus) {
        if (!userStatus.hasCode(UserStatus.PENDING_CODE) && !userStatus.hasCode(UserStatus.SUSPENDED_CODE)) {
            throw new IllegalStateException("Only pending or suspended accounts can be activated");
        }
        if (!identityProvider.isEnabled()) {
            throw new IllegalStateException("The identity provider is disabled");
        }
        if (credential == null || !credential.belongsTo(this)) {
            throw new IllegalArgumentException("An account credential is required for activation");
        }
        userStatus = requireStatus(activeStatus, UserStatus.ACTIVE_CODE);
    }

    public void suspend(UserStatus suspendedStatus) {
        if (!userStatus.hasCode(UserStatus.ACTIVE_CODE)) {
            throw new IllegalStateException("Only active accounts can be suspended");
        }
        userStatus = requireStatus(suspendedStatus, UserStatus.SUSPENDED_CODE);
    }

    public void disable(UserStatus disabledStatus) {
        if (userStatus.hasCode(UserStatus.DISABLED_CODE)) {
            throw new IllegalStateException("Account is already disabled");
        }
        userStatus = requireStatus(disabledStatus, UserStatus.DISABLED_CODE);
    }

    private static UserStatus requireStatus(UserStatus candidate, String requiredCode) {
        if (candidate == null || !candidate.hasCode(requiredCode)) {
            throw new IllegalArgumentException("The required account status is " + requiredCode);
        }
        return candidate;
    }

    public long getOwningOrganizationUnitId() {
        return owningOrganizationUnitId;
    }
}
