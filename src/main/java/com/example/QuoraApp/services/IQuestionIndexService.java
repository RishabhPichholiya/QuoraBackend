package com.example.QuoraApp.services;

import com.example.QuoraApp.models.Question;
import com.example.QuoraApp.models.QuestionElasticDocument;

public interface IQuestionIndexService {

    void createQuestionIndex(Question question);
}
