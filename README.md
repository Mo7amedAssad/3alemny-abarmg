# علّمني أبرمج

منصة تعليم برمجة بالعربي بواجهة Angular وخادم Spring Boot وقاعدة PostgreSQL. تشمل 18 مسارًا، و84 درسًا، و110 أسئلة، ومرجعًا يتوسع تلقائيًا من الدروس والموضوعات (أكثر من 170 صفحة)، و84 تدريبًا عمليًا، وبوت محادثة تعليميًا يبحث في محتوى المنصة ويحفظ المحادثات.

## الأدوات المطلوبة

- Node.js 24.0+ وnpm
- Java 25
- Docker Desktop مع Docker Compose، أو PostgreSQL مثبت محليًا

## تشغيل المشروع على Windows PowerShell

من مجلد المشروع:

```powershell
Copy-Item .env.example .env
docker compose up -d postgres
```

إذا كان PostgreSQL مثبتًا لديك وتريد استخدامه بدل Docker، أنشئ قاعدة `alemni` ومستخدمًا يملكها من pgAdmin، أو حدّث `DATABASE_URL` و`DATABASE_USERNAME` و`DATABASE_PASSWORD` في `.env` لتطابق إعداداتك الحالية.

شغّل خادم Spring Boot في نافذة طرفية. يقرأ السكربت الإعدادات من `.env`:

```powershell
.\run-backend.ps1
```

وشغّل Angular في نافذة طرفية ثانية:

```powershell
cd frontend
npm install
npm start
```

افتح http://localhost:4200. Angular يمرر `/api` إلى Spring Boot على المنفذ 8080. تُنشأ الجداول تلقائيًا، وتُحمّل بيانات الكورسات والمرجع والتدريبات أول مرة يبدأ فيها التطبيق. يتطلب ظهور التحديثات إعادة تشغيل خادم Spring Boot.

## بناء نسخة الإنتاج

```powershell
cd frontend
npm run build
```

```powershell
cd backend
.\mvnw.cmd -DskipTests package
```

## API

- `GET /api/health` — فحص الخدمة واتصال قاعدة البيانات.
- `GET /api/courses` — قائمة المسارات والإحصاءات.
- `GET /api/courses/{slug}` — تفاصيل مسار ودروسه وأسئلته دون الإجابات الصحيحة.
- `POST /api/enrollments` — تسجيل `{ "name", "email", "courseSlug" }`.
- `POST /api/attempts` — تقييم وحفظ `{ "email", "courseSlug", "answers": [0,1] }` على الخادم.
- `GET /api/learners/{email}` — المسارات المسجل بها الطالب وسجل نتائجه.
- `GET /api/reference?language=&q=` — البحث في صفحات المرجع.
- `GET /api/reference/{slug}` — تفاصيل صفحة مرجع.
- `GET /api/practice?courseSlug=` — تدريبات عملية مع محرر معاينة داخل المتصفح.
- `POST /api/chat` — سؤال للبوت؛ يحفظ السؤال والإجابة ويعيد روابط الصفحات ذات الصلة.
- `GET /api/chat/{conversationId}` — استعادة آخر رسائل محادثة.

المخطط يستخدم JPA وعلاقات ومفاتيح خارجية في PostgreSQL. بيانات المنهج موجودة في `backend/src/main/resources/catalog.json`، ويُنشئ التطبيق صفحات المرجع والتدريب منها عند بدء الخادم. البوت يعتمد على محتوى قاعدة البيانات المحلية ولا يحتاج مفتاح خدمة خارجية.

## إعدادات البيئة

يقرأ Spring Boot إعدادات `DATABASE_URL` و`DATABASE_USERNAME` و`DATABASE_PASSWORD` و`PORT` و`CORS_ALLOWED_ORIGIN`. القيم الحالية مخصصة للتشغيل المحلي؛ عدّلها قبل أي نشر على خادم عام.
