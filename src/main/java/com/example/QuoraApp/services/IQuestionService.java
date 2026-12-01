package com.example.QuoraApp.services;

import com.example.QuoraApp.dto.QuestionRequestDTO;
import com.example.QuoraApp.dto.QuestionResponseDTO;
import com.example.QuoraApp.models.Question;
import com.example.QuoraApp.models.QuestionElasticDocument;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IQuestionService {

    public Mono<QuestionResponseDTO> createQuestion(QuestionRequestDTO questionRequestDTO);

    public Mono<QuestionResponseDTO> getQuestionById(String id);

    public Mono<Void> deleteQuestionById(String id);

    public Flux<QuestionResponseDTO> getAllQuestions(String cursor, int size);

    public Flux<QuestionResponseDTO> searchQuestionsByOffset(String searchTerm, int offset, int page);

    public List<QuestionElasticDocument> searchQuestionsByElasticSearch(String query);

}
