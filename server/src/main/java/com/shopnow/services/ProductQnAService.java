package com.shopnow.service;

import com.shopnow.entity.ProductQnA;
import com.shopnow.entity.Product;
import com.shopnow.entity.User;
import com.shopnow.repository.ProductQnARepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductQnAService {
    private final ProductQnARepository qnaRepository;

    public ProductQnA askQuestion(Product product, User questioner, String question) {
        ProductQnA qna = new ProductQnA();
        qna.setProduct(product);
        qna.setQuestioner(questioner);
        qna.setQuestion(question);
        qna.setIsAnswered(false);
        qna.setHelpfulCount(0);
        qna.setUnhelpfulCount(0);
        return qnaRepository.save(qna);
    }

    public ProductQnA answerQuestion(Long qnaId, User responder, String answer) {
        ProductQnA qna = qnaRepository.findById(qnaId).orElseThrow(() -> new RuntimeException("Q&A not found"));
        qna.setResponder(responder);
        qna.setAnswer(answer);
        qna.setIsAnswered(true);
        qna.setAnsweredDate(LocalDateTime.now());
        return qnaRepository.save(qna);
    }

    public ProductQnA markAsHelpful(Long qnaId) {
        ProductQnA qna = qnaRepository.findById(qnaId).orElseThrow(() -> new RuntimeException("Q&A not found"));
        qna.setHelpfulCount(qna.getHelpfulCount() + 1);
        return qnaRepository.save(qna);
    }

    public ProductQnA markAsUnhelpful(Long qnaId) {
        ProductQnA qna = qnaRepository.findById(qnaId).orElseThrow(() -> new RuntimeException("Q&A not found"));
        qna.setUnhelpfulCount(qna.getUnhelpfulCount() + 1);
        return qnaRepository.save(qna);
    }

    public Page<ProductQnA> getProductQuestions(Long productId, Pageable pageable) {
        return qnaRepository.findByProductId(productId, pageable);
    }

    public Page<ProductQnA> getAnsweredQuestions(Long productId, Pageable pageable) {
        return qnaRepository.findByProductIdAndIsAnsweredTrue(productId, pageable);
    }

    public Page<ProductQnA> getUserQuestions(Long userId, Pageable pageable) {
        return qnaRepository.findByQuestionerId(userId, pageable);
    }

    public ProductQnA getQnAById(Long qnaId) {
        return qnaRepository.findById(qnaId).orElseThrow(() -> new RuntimeException("Q&A not found"));
    }
}
