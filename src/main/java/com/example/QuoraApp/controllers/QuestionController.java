package com.example.QuoraApp.controllers;

import com.example.QuoraApp.dto.QuestionRequestDTO;
import com.example.QuoraApp.dto.QuestionResponseDTO;
import com.example.QuoraApp.models.QuestionElasticDocument;
import com.example.QuoraApp.services.IQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final IQuestionService questionService;

    @PostMapping()
    public Mono<QuestionResponseDTO> createQuestion(@RequestBody QuestionRequestDTO questionRequestDTO) {
        return questionService.createQuestion(questionRequestDTO)
                .doOnSuccess(response -> System.out.println("Question created successfully: " + response))
                .doOnError(error -> System.out.println("Error creating question: " + error));

    }

    @GetMapping("/{id}")
    public Mono<QuestionResponseDTO> getQuestionById(@PathVariable String id){

        return questionService.getQuestionById(id)
                .doOnSuccess(response -> System.out.println("Question found: " + response))
                .doOnError(error -> System.out.println("Error finding question: " + error));
    }

    @GetMapping()
    public Flux<QuestionResponseDTO> getAllQuestions(
            @RequestParam(required = false) String cursor,
            @RequestParam(required = true) int size
    ){
        return questionService.getAllQuestions(cursor, size);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> deleteQuestionById(@PathVariable String id){
        return questionService.deleteQuestionById(id)
                .doOnSuccess(response -> System.out.println("Question Deleted...: " + response))
                .doOnError(error -> System.out.println("Error finding question: " + error));
    }

    @GetMapping("/search")
    public Flux<QuestionResponseDTO> searchQQuestions(
            @RequestParam String query,
            @RequestParam(defaultValue = "0" ) int page,
            @RequestParam(defaultValue = "10") int size
    ){
        return questionService.searchQuestionsByOffset(query, page, size);
    }

    @GetMapping("/tag/{tag}")
    public Flux<QuestionResponseDTO> getQuestionsByTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        throw new UnsupportedOperationException("Not Implemented.");
    }

    @GetMapping("/elasticsearch")
    public List<QuestionElasticDocument> searchQuestionsByElasticSearch (@RequestParam String query) {
        return questionService.searchQuestionsByElasticSearch(query);
    }
}
