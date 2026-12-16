package com.alemni.api.service;

import com.alemni.api.dto.ApiDtos.*;
import com.alemni.api.model.AssistantMessage;
import com.alemni.api.model.PracticeChallenge;
import com.alemni.api.model.ReferenceArticle;
import com.alemni.api.repository.AssistantMessageRepository;
import com.alemni.api.repository.PracticeChallengeRepository;
import com.alemni.api.repository.ReferenceArticleRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly=true)
public class LearningService {
 private static final Set<String> STOP_WORDS=Set.of("من","في","عن","على","الى","إلى","ما","هو","هي","كيف","ايه","اي","شرح","اشرح","لي","مع","ده","دي","هذا","هذه","the","what","how","is","are","a","an","to","for","of","in","on","and","explain","please");
 private final ReferenceArticleRepository articles;
 private final PracticeChallengeRepository practices;
 private final AssistantMessageRepository messages;
 public LearningService(ReferenceArticleRepository articles,PracticeChallengeRepository practices,AssistantMessageRepository messages){this.articles=articles;this.practices=practices;this.messages=messages;}

 public List<ReferenceCard> references(String language,String query){
  String needle=query==null?"":normalize(query);
  return articles.findAll(Sort.by("course.name","position")).stream()
   .filter(a->language==null||language.isBlank()||a.getCourse().getSlug().equalsIgnoreCase(language))
   .filter(a->needle.isBlank()||normalize(a.getTitle()+" "+a.getSection()+" "+a.getSummary()+" "+a.getCourse().getName()).contains(needle))
   .map(this::card).toList();
 }
 public ReferenceView reference(String slug){
  ReferenceArticle a=articles.findBySlug(slug).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"صفحة المرجع غير موجودة"));
  return view(a);
 }
 public List<PracticeView> practices(String courseSlug){
  List<PracticeChallenge> rows=courseSlug==null||courseSlug.isBlank()?practices.findAll(Sort.by("course.name","position")):practices.findByCourseSlugOrderByPosition(courseSlug);
  return rows.stream().map(p->new PracticeView(p.getSlug(),p.getTitle(),p.getInstructions(),p.getStarterCode(),p.getHint(),p.getDifficulty(),p.getCourse().getSlug(),p.getCourse().getName(),p.getCourse().getIcon(),p.getPosition())).toList();
 }
 @Transactional
 public ChatResponse ask(ChatRequest request){
  String question=request.message().trim();UUID conversation=request.conversationId()==null?UUID.randomUUID():request.conversationId();
  List<String> tokens=tokenize(question);
  List<ReferenceArticle> ranked=articles.findAll().stream().map(a->Map.entry(a,score(a,tokens))).filter(e->e.getValue()>0).sorted(Map.Entry.<ReferenceArticle,Double>comparingByValue().reversed()).limit(3).map(Map.Entry::getKey).toList();
  String answer;
  if(ranked.isEmpty()){
   answer="أنا بوت علّمني أبرمج، وبجاوب من مكتبة الدروس والمرجع الموجودة في المنصة. اكتب اسم لغة أو مفهوم بشكل أوضح، مثل: «شرح Flexbox» أو «ما الفرق بين let و const؟»";
  }else{
   ReferenceArticle best=ranked.getFirst();
   answer=best.getCourse().getName()+" — "+best.getTitle()+"\n\n"+best.getSummary();
   if(best.getExample()!=null&&!best.getExample().isBlank())answer+="\n\nمثال عملي:\n```\n"+best.getExample()+"\n```";
   if(ranked.size()>1)answer+="\n\nتقدر كمان تراجع: "+ranked.get(1).getTitle()+".";
  }
  saveMessage(conversation,"user",question);saveMessage(conversation,"assistant",answer);
  List<ChatSource> sources=ranked.stream().map(a->new ChatSource(a.getTitle(),a.getCourse().getName(),"/reference/"+a.getSlug())).toList();
  return new ChatResponse(conversation,answer,sources);
 }
 public List<ChatTurn> history(UUID conversationId){
  return messages.findTop20ByConversationIdOrderByCreatedAtDesc(conversationId).stream().sorted(Comparator.comparing(AssistantMessage::getCreatedAt)).map(m->new ChatTurn(m.getRole(),m.getContent())).toList();
 }
 private void saveMessage(UUID conversation,String role,String content){AssistantMessage message=new AssistantMessage();message.setConversationId(conversation);message.setRole(role);message.setContent(content);messages.save(message);}
 private ReferenceCard card(ReferenceArticle a){return new ReferenceCard(a.getSlug(),a.getTitle(),a.getSection(),a.getSummary(),a.getCourse().getSlug(),a.getCourse().getIcon(),a.getCourse().getName(),a.getPosition());}
 private ReferenceView view(ReferenceArticle a){return new ReferenceView(a.getSlug(),a.getTitle(),a.getSection(),a.getSummary(),a.getSyntax(),a.getExample(),a.getCourse().getSlug(),a.getCourse().getIcon(),a.getCourse().getName(),a.getPosition());}
 private double score(ReferenceArticle article,List<String> tokens){
  String title=normalize(article.getTitle()),section=normalize(article.getSection()),summary=normalize(article.getSummary()),course=normalize(article.getCourse().getName());
  double result=0;for(String token:tokens){if(title.contains(token))result+=5;if(section.contains(token))result+=2;if(course.contains(token))result+=4;if(summary.contains(token))result+=1.5;}
  return result;
 }
 private List<String> tokenize(String text){
  String value=normalize(text).replace("جافاسكريبت","javascript").replace("جافا","java").replace("بايثون","python").replace("سي شارب","csharp").replace("سي بلس بلس","cpp").replace("سي اس اس","css").replace("اتش تي ام ال","html");
  return Arrays.stream(value.split("[^\\p{L}\\p{N}+#./]+" )).filter(t->t.length()>1&&!STOP_WORDS.contains(t)).distinct().toList();
 }
 private String normalize(String value){return Pattern.compile("[\\u064B-\\u065F\\u0670]").matcher(value==null?"":value.toLowerCase(Locale.ROOT)).replaceAll("").replace('أ','ا').replace('إ','ا').replace('آ','ا').replace('ى','ي').replace('ة','ه');}
}
