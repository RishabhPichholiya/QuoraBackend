package com.example.QuoraApp.services;

import com.example.QuoraApp.adapter.QuestionAdapter;
import com.example.QuoraApp.dto.QuestionRequestDTO;
import com.example.QuoraApp.dto.QuestionResponseDTO;
import com.example.QuoraApp.events.ViewCountEvent;
import com.example.QuoraApp.models.Question;
import com.example.QuoraApp.models.QuestionElasticDocument;
import com.example.QuoraApp.producers.KafkaEventProducer;
import com.example.QuoraApp.repositories.QuestionDocumentRepository;
import com.example.QuoraApp.repositories.QuestionRepository;
import com.example.QuoraApp.utils.CursorUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService implements IQuestionService {

    private final QuestionRepository questionRepository;

    private final KafkaEventProducer kafkaEventProducer;

    private final QuestionIndexService questionIndexService;

    private final QuestionDocumentRepository questionDocumentRepository;

    // CREATE QUESTION
    @Override
    public Mono<QuestionResponseDTO> createQuestion(QuestionRequestDTO questionRequestDTO) {

        Question question =Question.builder()
                .title(questionRequestDTO.getTitle())
                .content(questionRequestDTO.getContent())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return questionRepository.save(question)
                .map(savedQuestion -> {
                    questionIndexService.createQuestionIndex(savedQuestion); //dumping the question to elastic search
                    return QuestionAdapter.toQuestionResponseDTO(savedQuestion);
                })
                .doOnSuccess(response -> System.out.println("Question created successfully: " + response))
                .doOnError(error -> System.out.println("Error creating question: "+ error));

    }

    // DELETE QUESTION BY ID
    @Override
    public Mono<Void> deleteQuestionById(String id) {

        return questionRepository.deleteById(id);

    }

    // FETCHING QUESTIONS USING CURSOR
    @Override
    public Flux<QuestionResponseDTO> getAllQuestions(String cursor, int size) {
        Pageable pageable =PageRequest.of(0, size);

        if(!CursorUtils.isValidCursor(cursor)){
            return questionRepository.findTop10ByOrderByCreatedAtAsc()
                    .take(size)
                    .map(QuestionAdapter::toQuestionResponseDTO)
                    .doOnError(error -> System.out.println("Error while fetching the questions: "))
                    .doOnComplete(() -> System.out.println("Questions fetched successfully..."));
        }
        else{
             LocalDateTime cursorTimeStamp = CursorUtils.parseCursor(cursor);
             return questionRepository.findByCreatedAtGreaterThanOrderByCreatedAtAsc(cursorTimeStamp, pageable)
                     .map(QuestionAdapter::toQuestionResponseDTO)
                     .doOnError(error -> System.out.println("Error while fetching question..."))
                     .doOnComplete(() -> System.out.println("Questions fetched successfully..."));
        }

    }

    // SEARCHING QUESTIONS USING OFFSET
    @Override
    public Flux<QuestionResponseDTO> searchQuestionsByOffset(String searchTerm, int offset, int page) {
        return questionRepository.findByTitleOrContentContainingIgnoreCase(searchTerm, PageRequest.of(offset, page))
                .map(QuestionAdapter::toQuestionResponseDTO)
                .doOnError(error -> System.out.println("Error searching questions: "+ error))
                .doOnComplete(() -> System.out.println("Questions searched successfully: " ));
    }

    @Override
    public List<QuestionElasticDocument> searchQuestionsByElasticSearch(String query) {
        return questionDocumentRepository.findByTitleContainingOrContentContaining(query,query);
    }


    // GET QUESTION BY ID
    @Override
    public Mono<QuestionResponseDTO> getQuestionById(String id) {

        return questionRepository.findById(id)
                .map(QuestionAdapter::toQuestionResponseDTO)
                .doOnError(error -> System.out.println("Error fetching question" + error))
                .doOnSuccess(response -> {
                    System.out.println("Question Found successfully: " + response);
                    ViewCountEvent viewCountEvent = new ViewCountEvent(id, "question", LocalDateTime.now());
                    kafkaEventProducer.publishViewCountEvent(viewCountEvent);
                        }
                )
                ;

    }

}
