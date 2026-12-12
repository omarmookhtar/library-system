# عمر — Team Leader / Backend

## دوري

 مسؤول عن **الأساس والربط**، يعني باقي الفريق بياخد منك الجاهز.

## ملفاتي (فولدرات)

- `eureka-server/`
- `api-gateway/`
- `user-service/`
- `docker-compose.yml` + `docker/init-db.sql`
- `docs/CONTRACT.md`
- `README.md`

## اللي لازم تتعلمه / تراجع عليه

- Spring Cloud Gateway: routes بـ `lb://`، global filter، تمرير الهيدرز
- Spring Security + BCrypt، توليد وفحص JWT (مكتبة jjwt)
- مصفوفة الصلاحيات في الـ Gateway (WebFlux Security: `authorizeExchange`)
- Eureka + Docker networking (أسماء الـ containers)

## الدوكيومنتس

- Architecture diagram (السيرفسز + Gateway + Eureka + DBs + Docker + البورتات)
- SRS: القسم 1 (Introduction) والقسم 2 (Users and roles) + تجميع الـ SRS النهائي
- الـ README والتقرير النهائي (تجمع أجزاء الفريق)
- OCL: 2 على User

## الخطة

1. **أسبوع 1:** Eureka + docker-compose + Gateway (route + JWT) + user-service (register/login) + تسليم القالب للفريق
2. **أسبوع 2:** مراجعة PRs يوميًا + Postman تجريبي للـ login
3. **أسبوع 3:** الربط + اختبار الـ flow كامل (login → استعارة → إرجاع → غرامة)
4. **أسبوع 4:** Docker نهائي + التقرير + بروفة المناقشة
