package com.example.QuoraApp.consumer;

import com.example.QuoraApp.config.KafkaConfig;
import com.example.QuoraApp.events.ViewCountEvent;
import com.example.QuoraApp.repositories.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import static com.example.QuoraApp.config.KafkaConfig.TOPIC_NAME;


@Component
@RequiredArgsConstructor
public class kafkaEventConsumer {

    private final QuestionRepository questionRepository;

    @KafkaListener(
            topics = TOPIC_NAME,
            groupId = "view-count-consumer",
    containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleViewCountEvent(ViewCountEvent viewCountEvent){
        questionRepository.findById(viewCountEvent.getTargetId())
                .flatMap(question -> {
                    System.out.println("Incrementing View Count for Question: "+ question.getId());
                    Integer views = question.getViews();
                    question.setViews(views ==null ? 0: views+1);
                    return questionRepository.save(question);
                })
                .subscribe(updatedQuestion -> {
                    System.out.println("View Count increased for the question: " + updatedQuestion.getId());
                }, error -> {
                    System.out.println("Error incrementing view count for the question: " + error.getMessage());
                });

    }
}
