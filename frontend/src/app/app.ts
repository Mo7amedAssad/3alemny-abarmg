import { ChangeDetectorRef, Component, OnDestroy, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { filter, Subscription, timeout } from 'rxjs';
import { AcademyApi, ChatTurn, CourseCard, CourseDetails, PracticeChallenge, ReferenceArticle, ReferenceCard } from './academy-api';

@Component({
  selector:'app-root', standalone:true, imports:[CommonModule,FormsModule,RouterLink,RouterLinkActive,RouterOutlet],
  templateUrl:'./app.html', styleUrl:'./app.scss'
})
export class App implements OnInit,OnDestroy {
  private api=inject(AcademyApi); private router=inject(Router); private cdr=inject(ChangeDetectorRef); private sanitizer=inject(DomSanitizer); private subscription?:Subscription;
  view:'home'|'catalog'|'course'|'exam'|'exam-list'|'reference'|'article'|'practice'='home'; courses:CourseCard[]=[]; course?:CourseDetails;
  loading=false; dbMessage=''; pageError=''; query=''; category='الكل'; lessonIndex=0;
  references:ReferenceCard[]=[]; article?:ReferenceArticle; referenceQuery=''; referenceLanguage='الكل'; challenges:PracticeChallenge[]=[]; selectedChallenge?:PracticeChallenge; editorCode=''; previewDocument:SafeHtml=this.sanitizer.bypassSecurityTrustHtml('');
  learnerName=''; learnerEmail=''; enrollmentMessage=''; enrolled=false;
  answers:number[]=[]; examResult?:{score:number;total:number}; saveMessage=''; submitting=false;
  chatOpen=false; chatBusy=false; chatQuestion=''; chatTurns:ChatTurn[]=[]; chatSources:{title:string;course:string;path:string}[]=[]; chatConversationId='';
  readonly stats=[{value:'18',label:'مسار تعليمي'},{value:'176',label:'صفحة مرجعية'},{value:'84',label:'تدريب عملي'},{value:'110',label:'سؤال تدريبي'}];
  readonly features=[{icon:'📚',title:'مسارات واضحة',text:'ابدأ من الأساسيات واتدرج خطوة بخطوة إلى بناء مشروعاتك.'},{icon:'⌨️',title:'تعلم بالتطبيق',text:'أمثلة كود وتدريبات عملية تساعدك تثبت كل فكرة.'},{icon:'📈',title:'تابع مستواك',text:'اختبر نفسك واحفظ نتائجك لتعرف تقدمك في كل مسار.'}];
  ngOnInit(){this.loadCatalog();this.subscription=this.router.events.pipe(filter((event):event is NavigationEnd=>event instanceof NavigationEnd)).subscribe(()=>this.routeView());this.routeView();}
  ngOnDestroy(){this.subscription?.unsubscribe();}
  get categories(){return ['الكل',...new Set(this.courses.map(c=>c.category))];}
  get filteredCourses(){return this.courses.filter(c=>(this.category==='الكل'||c.category===this.category)&&`${c.name} ${c.desc} ${c.category}`.toLowerCase().includes(this.query.toLowerCase()));}
  get lesson(){return this.course?.lessons[this.lessonIndex]??this.course?.lessons[0];}
  get allAnswered(){return this.course?.questions.every((_,i)=>Number.isInteger(this.answers[i]))??false;}
  get isEnrolled(){return this.enrolled||Boolean(this.course&&localStorage.getItem(`enrolled:${this.course.slug}`));}
  get filteredReferences(){return this.references.filter(a=>(this.referenceLanguage==='الكل'||a.courseSlug===this.referenceLanguage)&&`${a.title} ${a.summary} ${a.languageName}`.toLowerCase().includes(this.referenceQuery.toLowerCase()));}
  private loadCatalog(){this.api.courses().pipe(timeout({first:12000})).subscribe({next:data=>{this.courses=data;this.dbMessage='';this.cdr.markForCheck();},error:()=>{this.dbMessage='تعذر تحميل المسارات. تأكد من اتصال PostgreSQL وخادم Spring Boot.';this.cdr.markForCheck();}});}
  private routeView(){
    const parts=this.router.url.split('?')[0].split('/').filter(Boolean);
    this.course=undefined;this.article=undefined;this.enrolled=false;this.pageError='';this.enrollmentMessage='';this.saveMessage='';this.examResult=undefined;this.answers=[];this.lessonIndex=0;
    if(parts.length===0){this.view='home';return;}
    if(parts[0]==='courses'&&parts.length===1){this.view='catalog';this.loadCatalog();return;}
    if(parts[0]==='exams'&&parts.length===1){this.view='exam-list';this.loadCatalog();return;}
    if(parts[0]==='reference'&&parts.length===1){this.view='reference';this.loadReferences();return;}
    if(parts[0]==='reference'&&parts[1]){this.view='article';this.loadArticle(parts[1]);return;}
    if(parts[0]==='practice'&&parts.length===1){this.view='practice';this.loadPractice();return;}
    if((parts[0]==='courses'||parts[0]==='exams')&&parts[1]){this.view=parts[0]==='exams'?'exam':'course';this.loadCourse(parts[1]);return;}
    this.view='home';
  }
  private loadCourse(slug:string){this.loading=true;this.pageError='';this.api.course(slug).pipe(timeout({first:12000})).subscribe({next:value=>{this.course=value;this.loading=false;this.enrolled=Boolean(localStorage.getItem(`enrolled:${value.slug}`));this.dbMessage='';this.cdr.markForCheck();},error:()=>{this.loading=false;this.course=undefined;this.pageError='الخادم لم يستجب أو المسار غير متاح. تأكد من تشغيل Spring Boot واتصال قاعدة البيانات، ثم أعد المحاولة.';this.cdr.markForCheck();}});}
  retryCourse(){if(this.course?.slug){this.loadCourse(this.course.slug);return;}const slug=this.router.url.split('?')[0].split('/').filter(Boolean)[1];if(slug)this.loadCourse(slug);}
  private loadReferences(){this.loading=true;this.api.references().pipe(timeout({first:12000})).subscribe({next:rows=>{this.references=rows;this.loading=false;this.pageError='';this.cdr.markForCheck();},error:()=>{this.loading=false;this.pageError='تعذر تحميل المكتبة. أعد تشغيل Spring Boot بعد تحديثه.';this.cdr.markForCheck();}});}
  private loadArticle(slug:string){this.loading=true;this.api.reference(slug).pipe(timeout({first:12000})).subscribe({next:value=>{this.article=value;this.loading=false;this.pageError='';this.cdr.markForCheck();},error:()=>{this.article=undefined;this.loading=false;this.pageError='صفحة المرجع غير متاحة. حدّث قاعدة البيانات ثم أعد المحاولة.';this.cdr.markForCheck();}});}
  loadArticleFromRoute(){const slug=this.router.url.split('?')[0].split('/').filter(Boolean)[1];if(slug)this.loadArticle(slug);}
  private loadPractice(){this.loading=true;this.api.practices().pipe(timeout({first:12000})).subscribe({next:rows=>{this.challenges=rows;this.selectedChallenge=rows[0];this.editorCode=rows[0]?.starterCode??'';this.loading=false;this.pageError='';if(rows.length)this.runCode();this.cdr.markForCheck();},error:()=>{this.loading=false;this.pageError='تمت إضافة التدريبات في تحديث قاعدة البيانات. أعد تشغيل Spring Boot لتحميلها.';this.cdr.markForCheck();}});}
  reloadPractice(){this.loadPractice();}
  selectChallenge(slug:string){this.selectedChallenge=this.challenges.find(c=>c.slug===slug);this.editorCode=this.selectedChallenge?.starterCode??'';this.runCode();}
  runCode(){const language=this.selectedChallenge?.courseSlug??'';let content='';if(['html','css','javascript'].includes(language)){const escaped=this.editorCode.replace(/<\/script/gi,'<\\/script');const code=language==='html'?escaped:language==='css'?`<style>${escaped}</style>`:`<pre id="console" style="white-space:pre-wrap;color:#d9e2f2"></pre><script>console.log=(...v)=>document.getElementById('console').textContent+=v.join(' ')+'\\n';try{${escaped}}catch(e){document.getElementById('console').textContent=e.message}</script>`;content=`<!doctype html><html><head><meta charset="utf-8"><meta http-equiv="Content-Security-Policy" content="default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data:;"></head><body>${code}</body></html>`;}else{content=`<!doctype html><html><body style="font:16px system-ui;background:#0d121f;color:#e5e7eb;padding:24px"><h3>المثال جاهز للتعديل</h3><p>المعاينة المباشرة تعمل حاليًا مع HTML وCSS وJavaScript. استخدم المثال هنا كمرجع عملي لـ ${this.selectedChallenge?.languageName??'هذه اللغة'}.</p><pre dir="ltr" style="white-space:pre-wrap;background:#161e2d;padding:16px;border-radius:8px">${this.escapeHtml(this.editorCode)}</pre></body></html>`;}this.previewDocument=this.sanitizer.bypassSecurityTrustHtml(content);}
  private escapeHtml(value:string){return value.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;').replace(/'/g,'&#39;');}
  askQuick(message:string){this.chatQuestion=message;this.sendChat();}
  sendChat(){const message=this.chatQuestion.trim();if(!message||this.chatBusy)return;this.chatSources=[];this.chatTurns=[...this.chatTurns,{role:'user',content:message}];this.chatQuestion='';this.chatBusy=true;this.cdr.markForCheck();this.api.chat(message,this.chatConversationId||undefined).subscribe({next:reply=>{this.chatConversationId=reply.conversationId;localStorage.setItem('alemni-chat-id',reply.conversationId);this.chatTurns=[...this.chatTurns,{role:'assistant',content:reply.answer}];this.chatSources=reply.sources;this.chatBusy=false;this.cdr.markForCheck();},error:()=>{this.chatTurns=[...this.chatTurns,{role:'assistant',content:'مش قادر أوصل للمساعد دلوقتي. تأكد إن Spring Boot اتعمله إعادة تشغيل بعد التحديث.'}];this.chatBusy=false;this.cdr.markForCheck();}});}
  openChat(){this.chatOpen=!this.chatOpen;if(this.chatOpen&&!this.chatConversationId){this.chatConversationId=localStorage.getItem('alemni-chat-id')??'';if(this.chatConversationId)this.api.chatHistory(this.chatConversationId).subscribe({next:rows=>{this.chatTurns=rows;this.cdr.markForCheck();}});}}
  enroll(){if(!this.course)return;this.enrollmentMessage='';this.api.enroll({name:this.learnerName,email:this.learnerEmail,courseSlug:this.course.slug}).subscribe({next:()=>{this.enrolled=true;localStorage.setItem('learnerEmail',this.learnerEmail);localStorage.setItem(`enrolled:${this.course!.slug}`,'true');this.enrollmentMessage='تم تسجيلك في المسار! ابدأ أول درس دلوقتي 🎉';this.loadCatalog();this.cdr.markForCheck();},error:error=>{this.enrollmentMessage=this.errorText(error);this.cdr.markForCheck();}});}
  startExam(slug:string){this.router.navigate(['/exams',slug]);}
  submitExam(){if(!this.course||this.answers.length!==this.course.questions.length||this.answers.some(a=>a===undefined))return;const email=localStorage.getItem('learnerEmail')||'';if(!email){this.saveMessage='سجّل في المسار أولًا عشان تقدر تحفظ نتيجتك.';return;}this.submitting=true;this.api.attempt({email,courseSlug:this.course.slug,answers:this.answers}).subscribe({next:result=>{this.examResult=result;this.saveMessage=`اتحفظت نتيجتك في حسابك: ${result.score} من ${result.total} ✅`;this.submitting=false;this.cdr.markForCheck();},error:error=>{this.saveMessage=this.errorText(error);this.submitting=false;this.cdr.markForCheck();}});}
  resetExam(){this.answers=[];this.examResult=undefined;this.saveMessage='';}
  private errorText(error:unknown){return error instanceof HttpErrorResponse?(error.error?.message||error.error?.detail||error.error?.error||'حصل خطأ، جرّب تاني.'): 'حصل خطأ، جرّب تاني.';}
}
