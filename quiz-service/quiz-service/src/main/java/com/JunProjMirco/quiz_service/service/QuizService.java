package com.JunProjMirco.quiz_service.service;

import com.JunProjMirco.quiz_service.dao.QuizDao;
import com.JunProjMirco.quiz_service.feign.QuizInterface;
import com.JunProjMirco.quiz_service.model.QuestionWrapper;
import com.JunProjMirco.quiz_service.model.Quiz;
import com.JunProjMirco.quiz_service.model.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class QuizService {

    @Autowired
    QuizInterface quizInterface;

    @Autowired
    QuizDao quizDao;

    public ResponseEntity<String> createQuiz(String categoryName, int numQuestions, String title) {

        List<Integer> questions = quizInterface.getQuestionsforQuiz(categoryName, numQuestions).getBody();

        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestionIds(questions);
        quizDao.save(quiz);

    //    List<Integer> questions =
        // call the generate url from question-service using RestTemplate  htpp://localhost:8080/question/generate
        return new ResponseEntity<>("Success", HttpStatus.CREATED);
    }

    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Integer id){
        Quiz quiz = quizDao.findById(id).get();
        List<Integer> questionIds = quiz.getQuestionIds();
        ResponseEntity<List<QuestionWrapper>> questions = quizInterface.getQuestionsfromId(questionIds);
        return questions;
    }


    public ResponseEntity<Integer> calculateResults(Integer id, List<Response> responses) {
        ResponseEntity<Integer> score = quizInterface.getScore(responses);
        return score;
    }
}
