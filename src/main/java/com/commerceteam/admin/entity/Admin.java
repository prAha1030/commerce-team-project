package com.commerceteam.admin.entity;

import com.commerceteam.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "admins")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Admin extends BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // `이름`, `이메일`, '전화번호', `전화번호`, `역할`, `상태`, '승인일'
    // `가입일(createdAt)` << BaseEntit
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)
    private String phoneNumber;
    private AdminRole adminRole;
    private AdminStatus adminStatus;
    private LocalDateTime approvedAt; // 승인일


    public Admin(String name, String email, String password, String phoneNumber,
                 AdminRole adminrole) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.adminRole = adminrole;
        this.adminStatus = AdminStatus.ACTIVATION;
    }

    // 수정 : 이름, 이메일, 비밀번호
    public void update(String name, String email, String password){
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // 관리자 역할 변경
    public void changeRole(AdminRole adminRole) {
        this.adminRole = adminRole;
    }

    // 관리자 상태 변경
    public void changeStatus(AdminStatus adminStatus) {
        this.adminStatus = adminStatus;
    }

    // 비밀번호 수정
    public void pwUpdate(String password){
        this.password = password;
    }
}
