import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CourseCard { slug:string; name:string; icon:string; category:string; level:string; desc:string; hours:number; instructor:string; topics:string[]; rating:number; lessons:number; questions:number; students:number; }
export interface Lesson { position:number; title:string; body:string; code:string; }
export interface Question { position:number; prompt:string; options:string[]; }
export interface CourseDetails extends Omit<CourseCard,'lessons'|'questions'|'students'> { lessons:Lesson[]; questions:Question[]; }
export interface AttemptResult { id:string; score:number; total:number; attemptedAt:string; }
export interface ReferenceCard { slug:string; title:string; section:string; summary:string; courseSlug:string; language:string; languageName:string; position:number; }
export interface ReferenceArticle extends ReferenceCard { syntax:string; example:string; }
export interface PracticeChallenge { slug:string; title:string; instructions:string; starterCode:string; hint:string; difficulty:string; courseSlug:string; language:string; languageName:string; position:number; }
export interface ChatTurn { role:'user'|'assistant'; content:string; }
export interface ChatResponse { conversationId:string; answer:string; sources:{title:string;course:string;path:string}[]; }

@Injectable({providedIn:'root'})
export class AcademyApi {
  private http=inject(HttpClient);
  courses():Observable<CourseCard[]>{return this.http.get<CourseCard[]>('/api/courses');}
  course(slug:string):Observable<CourseDetails>{return this.http.get<CourseDetails>(`/api/courses/${encodeURIComponent(slug)}`);}
  enroll(data:{name:string;email:string;courseSlug:string}):Observable<unknown>{return this.http.post('/api/enrollments',data);}
  attempt(data:{email:string;courseSlug:string;answers:number[]}):Observable<AttemptResult>{return this.http.post<AttemptResult>('/api/attempts',data);}
  references(language?:string):Observable<ReferenceCard[]>{let params=new HttpParams();if(language)params=params.set('language',language);return this.http.get<ReferenceCard[]>('/api/reference',{params});}
  reference(slug:string):Observable<ReferenceArticle>{return this.http.get<ReferenceArticle>(`/api/reference/${encodeURIComponent(slug)}`);}
  practices(courseSlug?:string):Observable<PracticeChallenge[]>{let params=new HttpParams();if(courseSlug)params=params.set('courseSlug',courseSlug);return this.http.get<PracticeChallenge[]>('/api/practice',{params});}
  chat(message:string,conversationId?:string):Observable<ChatResponse>{return this.http.post<ChatResponse>('/api/chat',{message,conversationId});}
  chatHistory(conversationId:string):Observable<ChatTurn[]>{return this.http.get<ChatTurn[]>(`/api/chat/${encodeURIComponent(conversationId)}`);}
}
