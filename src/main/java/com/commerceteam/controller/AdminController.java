package com.commerceteam.controller;

import com.commerceteam.dto.AdminGetResponse;
import com.commerceteam.dto.AdminUpdateRequest;
import com.commerceteam.dto.AdminUpdateResponse;
import com.commerceteam.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    // [관리자 상세 조회] : 특정 관리자의 상세 정보를 조회합니다.
    // `이름`, `이메일`, `전화번호`, `역할`, `상태`, `가입일`, `승인일`
    // ID 없을 경우 에러 반환
    @GetMapping("/admins/{adminId}")
    public ResponseEntity<AdminGetResponse> getOne(
            @PathVariable Long adminId
    ){
        return ResponseEntity.status(HttpStatus.OK).body(adminService.findOne(adminId));
    }

    // 관리자 정보 수정(이름, 이메일, 비밀번호)
    @PutMapping("/admins/{adminId}")
    public ResponseEntity<AdminUpdateResponse> update(
            @PathVariable Long adminId,
            @RequestBody AdminUpdateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(adminService.update(adminId, request));
    }
}
