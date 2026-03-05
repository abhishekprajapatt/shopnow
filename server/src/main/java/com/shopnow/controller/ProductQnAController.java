package com.shopnow.controller;

import com.shopnow.dto.response.ApiResponse;
import com.shopnow.entity.ProductQnA;
import com.shopnow.service.ProductQnAService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProductQnAController {
    private final ProductQnAService qnaService;

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<Page<ProductQnA>>> getProductQuestions(@PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProductQnA> questions = qnaService.getProductQuestions(productId, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(questions, "Product questions fetched", true));
    }

    @GetMapping("/product/{productId}/answered")
    public ResponseEntity<ApiResponse<Page<ProductQnA>>> getAnsweredQuestions(@PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProductQnA> questions = qnaService.getAnsweredQuestions(productId, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(questions, "Answered questions fetched", true));
    }

    @PostMapping("/{qnaId}/mark-helpful")
    public ResponseEntity<ApiResponse<ProductQnA>> markHelpful(@PathVariable Long qnaId) {
        ProductQnA qna = qnaService.markAsHelpful(qnaId);
        return ResponseEntity.ok(new ApiResponse<>(qna, "Marked as helpful", true));
    }

    @PostMapping("/{qnaId}/mark-unhelpful")
    public ResponseEntity<ApiResponse<ProductQnA>> markUnhelpful(@PathVariable Long qnaId) {
        ProductQnA qna = qnaService.markAsUnhelpful(qnaId);
        return ResponseEntity.ok(new ApiResponse<>(qna, "Marked as unhelpful", true));
    }

    @GetMapping("/my-questions")
    public ResponseEntity<ApiResponse<Page<ProductQnA>>> getUserQuestions(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProductQnA> questions = qnaService.getUserQuestions(1L, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse<>(questions, "User questions fetched", true));
    }

    @GetMapping("/{qnaId}")
    public ResponseEntity<ApiResponse<ProductQnA>> getQuestion(@PathVariable Long qnaId) {
        ProductQnA qna = qnaService.getQnAById(qnaId);
        return ResponseEntity.ok(new ApiResponse<>(qna, "Question fetched successfully", true));
    }
}
