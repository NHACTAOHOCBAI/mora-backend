package com.mora.backend.service.impl;

import com.mora.backend.model.dto.request.CreateAccountRequest;
import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.dto.request.AdminUserUpdateRequest;
import com.mora.backend.model.dto.request.LoginRequest;
import com.mora.backend.model.dto.request.RegisterRequest;
import com.mora.backend.model.dto.request.UpdateProfileRequest;
import com.mora.backend.model.dto.request.ChangePasswordRequest;
import com.mora.backend.model.dto.request.LegalAcceptanceRequest;
import com.mora.backend.model.dto.response.AuthResponse;
import com.mora.backend.model.dto.response.UserResponse;
import com.mora.backend.model.dto.response.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.User;
import com.mora.backend.core.LegalPolicy;
import com.mora.backend.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import com.mora.backend.security.AccountSessions;
import com.mora.backend.security.AccountPrincipal;
import com.mora.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final com.mora.backend.repository.PasswordResetTokenRepository passwordResetTokens;
    private final PasswordEncoder passwordEncoder;
    private final AccountSessions sessions;
    private final com.mora.backend.service.AvatarService avatars;
    private final AuthenticationManager authenticationManager;
    private final JdbcTemplate jdbc;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        return createAccount(request, true);
    }

    @Override
    @Transactional
    public UserResponse createMember(CreateAccountRequest request) {
        return createAccount(request, false);
    }

    private UserResponse createAccount(CreateAccountRequest request, boolean acceptedLegalDocuments) {

        String email = request.getEmail().toLowerCase(java.util.Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCaseAndGoogleSubjectIsNotNull(email)) {
            throw new AppException(ErrorCode.GOOGLE_ACCOUNT_REQUIRED);
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        if (request.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new AppException(ErrorCode.RESET_PASSWORD_INVALID);
        User user = User.builder()
                .password(passwordEncoder.encode(request.getPassword()))
                .email(email)
                .fullName(request.getFullName().trim())
                .role(Role.ROLE_USER)
                .active(true)
                .build();

        if (acceptedLegalDocuments) applyCurrentLegalAcceptance(user);

        try {
            user = userRepository.save(user);
        } catch (org.springframework.dao.DataIntegrityViolationException conflict) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        if (userRepository.existsByEmailIgnoreCaseAndGoogleSubjectIsNotNull(request.getEmail())) {
            throw new AppException(ErrorCode.GOOGLE_ACCOUNT_REQUIRED);
        }
        log.info("Logging in user: {}", request.getEmail());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user = userRepository.findById(Long.valueOf(userDetails.getUsername()))
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

            if (!user.isActive()) {
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }

            String token = sessions.issue(userDetails, false);

            return AuthResponse.builder()
                    .token(token)
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .role(user.getRole())
                    .build();
        } catch (Exception e) {
            log.warn("Login failed for user: {}. Reason: {}", request.getEmail(), e.getMessage());
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }

    @Override
    @Transactional
    public AuthResponse impersonateUser(Long id) {
        log.info("Admin impersonating user ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (!user.isActive()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        AccountSessions.requireOwner();
        String token = sessions.issue(new AccountPrincipal(user), true);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        String accountId;
        if (authentication.getPrincipal() instanceof UserDetails) {
            accountId = ((UserDetails) authentication.getPrincipal()).getUsername();
        } else {
            accountId = authentication.getName();
        }

        return userRepository.findById(Long.valueOf(accountId))
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUserResponse() {
        return mapToUserResponse(getCurrentUser());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(int page, int limit, String search, String sortBy, String sortOrder, Role role, Boolean active) {
        log.info("Fetching paginated users by admin, page={}, limit={}, search={}", page, limit, search);
        Sort sort = Sort.by(Sort.Direction.fromString(sortOrder.toUpperCase()), sortBy);
        if (!"id".equals(sortBy)) sort = sort.and(Sort.by("id"));
        Pageable pageable = PageRequest.of(page - 1, limit, sort);

        Page<User> userPage = userRepository.searchUsers(search, role, active, pageable);

        List<UserResponse> data = userPage.getContent().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());

        PageResponse.Pagination pagination = new PageResponse.Pagination(
                userPage.getTotalElements(),
                page,
                limit
        );
        PageResponse.Meta meta = new PageResponse.Meta(pagination);

        return new PageResponse<>(data, meta);
    }

    @Override
    @Transactional
    public UserResponse updateUserByAdmin(Long id, AdminUserUpdateRequest request) {
        log.info("Admin updating user ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (!request.getActive()) sessions.revokeAll(id);
        user.setActive(request.getActive());
        user.setRole(request.getRole());

        user = userRepository.save(user);

        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(UpdateProfileRequest request) {
        log.info("Updating profile for current user");
        User user = getCurrentUser();
        AccountSessions.requireOwner();
        user.setFullName(request.getFullName().strip());
        user = userRepository.save(user);
        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateAvatar(MultipartFile file) {
        AccountSessions.requireOwner();
        var user = userRepository.findForPasswordReset(getCurrentUser().getId()).orElseThrow();
        avatars.replace(user, file);
        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse acceptLegalDocuments(LegalAcceptanceRequest request) {
        User user = getCurrentUser();
        applyCurrentLegalAcceptance(user);
        return mapToUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        AccountSessions.requireOwner();
        User user = userRepository.findForPasswordReset(getCurrentUser().getId()).orElseThrow();

        if (user.getGoogleSubject() != null) {
            throw new AppException(ErrorCode.GOOGLE_ACCOUNT_REQUIRED);
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.OLD_PASSWORD_INCORRECT);
        }

        if (request.getNewPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw new AppException(ErrorCode.RESET_PASSWORD_INVALID);
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword()))
            throw new AppException(ErrorCode.PASSWORD_REUSED);
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setCredentialVersion(user.getCredentialVersion() + 1);
        sessions.revokeAll(user.getId());
        passwordResetTokens.deleteByUserId(user.getId());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        log.info("Deleting user ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        // Include trashed rows hidden by Hibernate's SQLRestriction.
        List<Long> owned = jdbc.queryForList(
                "select id from spaces where user_id = ? order by id for update", Long.class, id);
        // Older installations retain these foreign keys outside the current JPA model.
        if (!owned.isEmpty() && hasLegacyTable("document_section")) {
            jdbc.update("""
                    delete from document_section where document_id in (
                        select d.id from documents d join spaces s on s.id = d.space_id where s.user_id = ?
                    )
                    """, id);
        }
        if (hasLegacyTable("user_ai_settings")) {
            jdbc.update("delete from user_ai_settings where user_id = ?", id);
        }
        for (Long spaceId : owned) {
            deleteOwnedSpace(spaceId);
        }

        // Preserve contributions in spaces belonging to other users.
        jdbc.update("update chat_messages set user_id = null where user_id = ?", id);
        jdbc.update("update documents set uploaded_by_id = null where uploaded_by_id = ?", id);
        jdbc.update("update study_sets set created_by_id = null where created_by_id = ?", id);
        jdbc.update("delete from space_member_invitations where inviter_id = ? or invitee_id = ?", id, id);
        jdbc.update("delete from space_invitations where inviter_id = ?", id);
        jdbc.update("delete from space_members where user_id = ?", id);

        // Delete the user itself
        sessions.revokeAll(id);
        userRepository.delete(user);
    }

    private boolean hasLegacyTable(String name) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                select exists (select 1 from information_schema.tables
                    where table_schema = current_schema and lower(table_name) = ?)
                """, Boolean.class, name));
    }

    private void deleteOwnedSpace(Long spaceId) {
        String documents = "select id from documents where space_id = ?";
        String sets = "select id from study_sets where space_id = ?";
        jdbc.update("delete from chat_messages where space_id = ? or document_id in (" + documents + ")", spaceId, spaceId);
        jdbc.update("delete from study_set_documents where study_set_id in (" + sets + ") or document_id in (" + documents + ")", spaceId, spaceId);
        jdbc.update("delete from flashcards where study_set_id in (" + sets + ")", spaceId);
        jdbc.update("delete from quiz_questions where study_set_id in (" + sets + ")", spaceId);
        jdbc.update("delete from study_sets where space_id = ?", spaceId);
        jdbc.update("delete from document_pages where document_id in (" + documents + ")", spaceId);
        jdbc.update("delete from documents where space_id = ?", spaceId);
        jdbc.update("delete from space_member_invitations where space_id = ?", spaceId);
        jdbc.update("delete from space_invitations where space_id = ?", spaceId);
        jdbc.update("delete from space_members where space_id = ?", spaceId);
        jdbc.update("delete from spaces where id = ?", spaceId);
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .emailVerifiedAt(user.getEmailVerifiedAt())
                .authProvider(user.getAuthProvider())
                .avatarUrl(user.getAvatarUrl())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .termsAcceptedVersion(user.getTermsAcceptedVersion())
                .termsAcceptedAt(user.getTermsAcceptedAt())
                .privacyAcceptedVersion(user.getPrivacyAcceptedVersion())
                .privacyAcceptedAt(user.getPrivacyAcceptedAt())
                .legalAcceptanceRequired(requiresLegalAcceptance(user))
                .planTier(user.getPlanTier())
                .build();
    }

    private void applyCurrentLegalAcceptance(User user) {
        LocalDateTime acceptedAt = LocalDateTime.now();
        user.setTermsAcceptedVersion(LegalPolicy.TERMS_VERSION);
        user.setTermsAcceptedAt(acceptedAt);
        user.setPrivacyAcceptedVersion(LegalPolicy.PRIVACY_VERSION);
        user.setPrivacyAcceptedAt(acceptedAt);
    }

    private boolean requiresLegalAcceptance(User user) {
        return !LegalPolicy.TERMS_VERSION.equals(user.getTermsAcceptedVersion())
                || !LegalPolicy.PRIVACY_VERSION.equals(user.getPrivacyAcceptedVersion())
                || user.getTermsAcceptedAt() == null
                || user.getPrivacyAcceptedAt() == null;
    }
}
