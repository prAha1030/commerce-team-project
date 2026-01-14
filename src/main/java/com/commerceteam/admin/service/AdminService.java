package com.commerceteam.admin.service;

import com.commerceteam.admin.dto.*;
import com.commerceteam.admin.entity.Admin;
import com.commerceteam.admin.exception.*;
import com.commerceteam.admin.repository.AdminRepository;
import com.commerceteam.config.PasswordEncoder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public SaveAdminResponse save(SaveAdminRequest request) {
        boolean existence = adminRepository.existsByEmail(request.getEmail());
        if (existence) {
            throw new DuplicateEmailException("중복된 이메일이 존재합니다.");
        } else if (request.getAdminRole() == null) {
            throw new AdminRoleIsNullException("관리자 역할을 선택해주세요.");
        }
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        Admin admin = new Admin(
                request.getName(),
                request.getEmail(),
                encodedPassword,
                request.getPhoneNumber(),
                request.getAdminRole()
        );
        Admin savedAdmin = adminRepository.save(admin);
        return new SaveAdminResponse(
                savedAdmin.getName(),
                savedAdmin.getEmail(),
                savedAdmin.getPhoneNumber(),
                savedAdmin.getAdminRole(),
                savedAdmin.getAdminStatus(),
                savedAdmin.getCreatedAt()
        );
    }

    @Transactional
    public SessionAdmin login(@Valid LoginRequest request) {
        Admin admin = adminRepository.findByEmail(request.getEmail()).orElseThrow(
                () -> new EmailNotFoundException("등록되지 않은 이메일입니다.")
        );
        boolean isPasswordMatch = passwordEncoder.matches(request.getPassword(), admin.getPassword());
        if (!isPasswordMatch) {
            throw new PasswordNotMatchException("비밀번호가 일치하지 않습니다.");
        }
        switch (admin.getAdminStatus()) {
            case INACTIVATION -> throw new AdminStatusNotActivateException("비활성화된 계정입니다.");
            case SUSPENSION -> throw new AdminStatusNotActivateException("정지된 계정입니다.");
            case PENDING -> throw new AdminStatusNotActivateException("승인대기 상태입니다. 슈퍼관리자의 승인이 필요합니다.");
            case REJECTION -> throw new AdminStatusNotActivateException("승인거부된 계정입니다.");
        }
        return new SessionAdmin(
                admin.getId(),
                admin.getEmail(),
                admin.getAdminRole()
        );
    }

    // 관리자 상세 조회
    // `이름`, `이메일`, `전화번호`, `역할`, `상태`, `가입일`, `승인일`
    @Transactional(readOnly = true)
    public AdminGetResponse findOne(Long userId) {
        Admin admin = adminRepository.findById(userId).orElseThrow(
                () -> new IllegalStateException("해당하는 관리자의 ID가 없음")
        );
        return new AdminGetResponse(
                admin.getId(),
                admin.getName(),
                admin.getEmail(),
                admin.getPhoneNumber(),
                admin.getAdminRole(),
                admin.getAdminStatus(),
                admin.getCreatedAt(),
                admin.getApprovedAt()
        );
    }

    // 관리자 정보 수정(이름, 이메일, 비밀번호)
    @Transactional
    public AdminUpdateResponse update(Long adminId, AdminUpdateRequest request) {
        Admin admin = adminRepository.findById(adminId).orElseThrow(
                () -> new IllegalStateException("수정할 관리자가 없음")
        );
        admin.update(request.getName(), request.getEmail(), request.getPassword());
        return new AdminUpdateResponse(
                admin.getId(),
                admin.getName(),
                admin.getEmail(),
                admin.getPassword()
        );
    }

    // 관리자 역할 변경
    @Transactional
    public AdminRoleUpdateResponse changeRole(Long adminId, AdminRoleUpdateRequest request) {
        Admin admin = adminRepository.findById(adminId).orElseThrow(
                () -> new IllegalStateException("역할을 변경할 관리자가 없습니다.")
        );
        admin.changeRole(request.getAdminRole());
        return new AdminRoleUpdateResponse(
                admin.getId(),
                admin.getAdminRole()
        );
    }

    // 관리자 상태 변경
    @Transactional
    public AdminStatusUpdateResponse changeStatus(Long adminId, AdminStatusUpdateRequest request) {
        Admin admin = adminRepository.findById(adminId).orElseThrow(
                () -> new IllegalStateException("상태를 변경할 관리자가 없습니다.")
        );
        admin.changeStatus(request.getAdminStatus());
        return new AdminStatusUpdateResponse(
                admin.getId(),
                admin.getAdminStatus()
        );
    }



    // 관리자 비밀번호 수정(이름, 이메일, 비밀번호)
    @Transactional
    public AdminPasswordUpdateResponse pwUpdate(Long adminId, AdminPasswordUpdateRequest request) {
        Admin admin = adminRepository.findById(adminId).orElseThrow(
                () -> new IllegalStateException("비밀번호 수정할 관리자가 없음?(이런 경우가 나올 수 있나)")
        );
        admin.pwUpdate(request.getPassword());
        return new AdminPasswordUpdateResponse(
                admin.getPassword()
        );
    }

    // 관리자 삭제 : 특정 관리자를 탈퇴(삭제)시킵니다.
    public void delete(Long adminId, AdminDeleteRequest request) {
        Admin schedule = adminRepository.findById(adminId).orElseThrow(
                () -> new IllegalStateException("해당 관리자 ID가 없음")
        );
        // 비밀번호 검증
        if (!schedule.getPassword().equals(request.getPassword())) {
            throw new IllegalStateException("비밀번호 불일치");
        }
        adminRepository.deleteById(adminId);
    }
}
