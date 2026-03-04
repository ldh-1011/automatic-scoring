package udpm.hn.server.core.manage.regrading.model.reponse;

public interface RegradingFeedbackReponse {
     String getId();

     String getStudentCode();

     String getStudentName();

     String getExamCode();

     Double getScore();
     String getFeedbackType();
     String getFeedbackStatus();
     String getReason();
     Integer getStatus();
     String getFeedbackId();
     Double getNewScore();
}
