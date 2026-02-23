package com.bridgeinstitute.controller;

import com.bridgeinstitute.dto.common.ApiResponse;
import com.bridgeinstitute.dto.course.*;
import com.bridgeinstitute.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    // Instructor/Admin - Course CRUD
    @PostMapping("/instructor/courses")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(@Valid @RequestBody CourseRequest request) {
        return ResponseEntity.ok(ApiResponse.success(courseService.createCourse(request)));
    }

    @PutMapping("/instructor/courses/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return ResponseEntity.ok(ApiResponse.success(courseService.updateCourse(id, request)));
    }

    @DeleteMapping("/instructor/courses/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok(ApiResponse.success("Course deleted", null));
    }

    @GetMapping("/instructor/courses/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseAdmin(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(courseService.getCourseById(id, true)));
    }

    // Modules
    @PostMapping("/instructor/courses/{courseId}/modules")
    public ResponseEntity<ApiResponse<ModuleResponse>> addModule(@PathVariable Long courseId, @Valid @RequestBody ModuleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(courseService.addModule(courseId, request)));
    }

    @PutMapping("/instructor/modules/{moduleId}")
    public ResponseEntity<ApiResponse<ModuleResponse>> updateModule(@PathVariable Long moduleId, @Valid @RequestBody ModuleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(courseService.updateModule(moduleId, request)));
    }

    @DeleteMapping("/instructor/modules/{moduleId}")
    public ResponseEntity<ApiResponse<Void>> deleteModule(@PathVariable Long moduleId) {
        courseService.deleteModule(moduleId);
        return ResponseEntity.ok(ApiResponse.success("Module deleted", null));
    }

    // Units
    @PostMapping("/instructor/modules/{moduleId}/units")
    public ResponseEntity<ApiResponse<UnitResponse>> addUnit(@PathVariable Long moduleId, @Valid @RequestBody UnitRequest request) {
        return ResponseEntity.ok(ApiResponse.success(courseService.addUnit(moduleId, request)));
    }

    @PutMapping("/instructor/units/{unitId}")
    public ResponseEntity<ApiResponse<UnitResponse>> updateUnit(@PathVariable Long unitId, @Valid @RequestBody UnitRequest request) {
        return ResponseEntity.ok(ApiResponse.success(courseService.updateUnit(unitId, request)));
    }

    @DeleteMapping("/instructor/units/{unitId}")
    public ResponseEntity<ApiResponse<Void>> deleteUnit(@PathVariable Long unitId) {
        courseService.deleteUnit(unitId);
        return ResponseEntity.ok(ApiResponse.success("Unit deleted", null));
    }

    // Content Resources
    @PostMapping("/instructor/units/{unitId}/content")
    public ResponseEntity<ApiResponse<ContentResourceResponse>> addContentResource(@PathVariable Long unitId, @Valid @RequestBody ContentResourceRequest request) {
        return ResponseEntity.ok(ApiResponse.success(courseService.addContentResource(unitId, request)));
    }
}
