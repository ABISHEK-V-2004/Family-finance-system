package com.familyfinance.family.controller;

import com.familyfinance.common.exception.ResourceNotFoundException;
import com.familyfinance.common.response.ApiResponse;
import com.familyfinance.family.dto.FamilyMemberRequest;
import com.familyfinance.family.entity.FamilyMember;
import com.familyfinance.family.repository.FamilyMemberRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/family/members")
@RequiredArgsConstructor
@Tag(name = "Family Service", description = "🔒 Family member management APIs - requires Bearer JWT")
public class FamilyMemberController {

    private final FamilyMemberRepository repository;

    @GetMapping
    @Operation(summary = "List all family members")
    public ResponseEntity<ApiResponse<List<FamilyMember>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(repository.findAll()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a family member by id")
    public ResponseEntity<ApiResponse<FamilyMember>> getById(@PathVariable Long id) {
        FamilyMember member = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Family member not found: " + id));
        return ResponseEntity.ok(ApiResponse.success(member));
    }

    @PostMapping
    @Operation(summary = "Add a new family member")
    public ResponseEntity<ApiResponse<FamilyMember>> create(@Valid @RequestBody FamilyMemberRequest request,
                                                              @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        FamilyMember member = FamilyMember.builder()
                .fullName(request.getFullName())
                .relationship(request.getRelationship())
                .age(request.getAge())
                .familyId(request.getFamilyId())
                .createdByUserId(userId)
                .build();
        member = repository.save(member);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Family member added", member, HttpStatus.CREATED.value()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a family member")
    public ResponseEntity<ApiResponse<FamilyMember>> update(@PathVariable Long id,
                                                              @Valid @RequestBody FamilyMemberRequest request) {
        FamilyMember member = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Family member not found: " + id));
        member.setFullName(request.getFullName());
        member.setRelationship(request.getRelationship());
        member.setAge(request.getAge());
        member.setFamilyId(request.getFamilyId());
        member = repository.save(member);
        return ResponseEntity.ok(ApiResponse.success("Family member updated", member));
    }
}
