import com.meranoli.beta.QuestionnaireAnswers;
import java.util.HashSet;
import java.util.Set;
public class QuestionnaireAnswersTest {
  static void check(boolean b){if(!b)throw new AssertionError();}
  public static void main(String[] args){
    Set<String> a=new HashSet<>();
    QuestionnaireAnswers.update(0,a,"Instagram",true); check(a.size()==1&&a.contains("Instagram"));
    QuestionnaireAnswers.update(0,a,"Reddit",true); check(a.size()==1&&a.contains("Reddit"));
    a.clear(); QuestionnaireAnswers.update(1,a,"Technology",true);QuestionnaireAnswers.update(1,a,"AI",true);check(a.size()==2);
    QuestionnaireAnswers.update(1,a,"Technology",false);check(a.size()==1&&a.contains("AI"));
    a.clear();QuestionnaireAnswers.update(3,a,"Creators",true);QuestionnaireAnswers.update(3,a,"Communities",true);check(a.size()==2);
    QuestionnaireAnswers.update(3,a,"I’m open to everyone",true);check(a.size()==1&&a.contains("I’m open to everyone"));
    QuestionnaireAnswers.update(3,a,"Creators",true);check(a.size()==1&&a.contains("Creators"));
    a.clear();check(a.isEmpty());System.out.println("8 questionnaire selection checks passed.");
  }
}
