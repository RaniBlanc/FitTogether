# FitTogether – גרסת אלפא (אבן דרך 3)

אפליקציית Android (Java) למציאת שותפים לאימון, עם Firebase Authentication ו-Cloud Firestore.
פרויקט גמר 5 יח״ל. מגיש: רני בלנק.

## מה עובד בגרסה זו

- הרשמה, התחברות, איפוס סיסמה והתנתקות (Firebase Authentication).
- מסך פתיחה שמנתב משתמש מחובר לאשף הכושר או למסך הראשי.
- אשף פרופיל כושר: רמה 1–5, ענפי ספורט, רדיוס חיפוש ושעות מועדפות, נשמר באוסף `users`.
- מסך ראשי עם BottomNavigationView וארבעה Fragments: בית, אימונים, התקדמות, פרופיל.
- פיד אימונים ב-RecyclerView שנקרא בזמן אמת מ-Firestore (בית: לפי מועד. אימונים: לפי ציון התאמה).
- עריכת פרטים אישיים.
- שמירת מדד משקל באוסף `progressLogs`.
- כפתור "הוסף אירועי דוגמה" כשאין אירועים (עד שיתווסף מסך יצירת אירוע).

## מגבלות ידועות (מתוכנן לגרסאות הבטא)

- בטא 1: מסך הוספת מדד מלא, גרפים (MPAndroidChart), זיהוי שיא אישי, יצירת אירוע, פרטי אירוע והצטרפות.
- בטא 2: מפות ו-GPS, geohash, טרנזקציית הצטרפות, ניהול אירוע, גיימיפיקציה במסכים, לוח מובילים ותזכורות.
- תמונת פרופיל עדיין לא נתמכת.
- המרחק לאירוע מחושב כרגע מנקודה קבועה בתל אביב, עד שיתווסף GPS.

## הרצה

1. לשכפל את המאגר ולפתוח את התיקייה ב-Android Studio.
2. ב-[Firebase Console](https://console.firebase.google.com) ליצור פרויקט ולהוסיף אפליקציית Android עם שם החבילה `com.fittogether`.
3. להוריד את `google-services.json` ולהעתיק אותו לתיקיית `app/` (הקובץ לא עולה ל-Git).
4. ב-Authentication להפעיל את שיטת ההתחברות Email/Password.
5. ליצור מסד Cloud Firestore, להדביק בלשונית Rules את התוכן של `firestore.rules` וללחוץ Publish.
6. לבצע Sync Project with Gradle Files ולהריץ (API 26 ומעלה).

בלי `google-services.json` הפרויקט אמור להיבנות, והאפליקציה מציגה הודעה שצריך לחבר את Firebase.

## תרחיש בדיקה ראשי

1. הרשמת מתאמן חדש.
2. מילוי אשף הכושר ולחיצה על "סיום והמשך".
3. במסך הבית: אם אין אירועים, לחיצה על "הוסף אירועי דוגמה".
4. האירועים נמשכים מהענן ומוצגים בפיד.

## מבנה הקוד (`app/src/main/java/com/fittogether`)

| חבילה | תוכן |
|---|---|
| `model` | `User`, `WorkoutEvent`, `ProgressLog`, `Attendance`, `Badge`, `SportType` |
| `logic` | `AuthManager`, `FirestoreManager`, `LocalPrefs`, `DistanceCalculator`, `EventComparator`, `MatchingEngine`, `GamificationManager` |
| `ui` | מסכים לפי נושא, `adapters`, ו-`common` (קוד משותף) |

בדיקות יחידה לאלגוריתמים נמצאות ב-`app/src/test` (להרצה: לחיצה ימנית על התיקייה ו-Run Tests).

## שימוש בכלי AI

קבצי ה-Java בפרויקט, כולל הבדיקות, נכתבו בסיוע כלי AI (Claude), ומסומנים בהערה בראש כל קובץ.
גם קבצי המסכים, המשאבים, ההגדרות וה-README הוכנו בסיועו.
