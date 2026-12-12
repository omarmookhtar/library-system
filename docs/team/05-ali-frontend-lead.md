# علي — Frontend Lead

## دورك

أنت قائد الفرونت (يحيى وسيف معاك). أنت اللي بتعمل **الأساس** اللي الاتنين بيبنوا عليه، وصفحات الاستعارة.

## التقنية المقترحة

React + Vite + React Router + Axios (لو عايز حاجة تانية اتفق مع عمر، المهم تكلم الـ Gateway بس).

## البيئة

- كل الطلبات على `http://localhost:8085` (الـ Gateway) **بس**
- حط الـ base URL في `.env`: `VITE_API_URL=http://localhost:8085`

## اللي هتكتبه (الأساس)

1. مشروع Vite + هيكل فولدرات: `api/`, `pages/`, `components/`, `context/`
2. `api/axios.js`: instance + interceptor بيحط `Authorization: Bearer <token>` + يعامل 401 (يرجّع للّوجين) و403
3. `AuthContext`: login/logout، تخزين التوكن والـ role
4. `ProtectedRoute` (حسب الـ role)، Layout + Navbar بتتغير حسب الـ role
5. صفحات Login و Register
6. صفحات Borrowing: "استعاراتي" (Member)، "تسجيل استعارة/إرجاع" (Librarian)

## لازم تتعلمه

- React Router (nested + protected routes)
- Axios interceptors، Context API
- التعامل مع JWT (decode للـ role بس، مش للأمان)
- عرض أخطاء الـ validation اللي راجعة من الباك (`errors` map)
