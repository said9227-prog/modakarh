# وَرَق (Waraq Notes) — تطبيق مذكرة بلغة Kotlin و Jetpack Compose

تطبيق مذكرة عربي أنيق وسلس مبني بالكامل بلغة **Kotlin** وواجهة **Jetpack Compose (Material 3)** وفق بنية **MVVM** مع دعم كامل لاتجاه **RTL** وحفظ محلي باستخدام **Room Database**.

## أبرز المميزات
- **هوية بصرية دافئة وراقية**: وضعان متكاملان — *وضع الورق الدافئ (Light)* و*وضع الحبر الليلي (Dark)* مع 6 ألوان ورقية ناعمة لكل مذكرة تتكيف تلقائياً مع الوضعين.
- **تخطيط متجاوب وسلس**: التبديل الفوري بين عرض **الشبكة المتدرجة (Masonry Staggered Grid)** وعرض **القائمة المريحة**.
- **قوائم مهام تفاعلية**: إمكانية تحديد المهام وإنجازها مباشرة من بطاقة المذكرة مع شريط تقدم مرئي.
- **تنظيم ذكي**: أقسام *المذكرات*، *المثبتة*، *المهام*، *الأرشيف* داخل شريط تنقل عائم أنيق، مع تصفية بالتصنيفات ووسوم `#tags`.
- **بحث لحظي سريع**: يبحث في العناوين، المحتوى، المهام، والوسوم.
- **محرر خالٍ من التشتيت**: عداد كلمات لحظي، ألوان أوراق متحركة، قوائم مهام مدمجة، حفظ تلقائي عند الرجوع، و**تراجع (Undo)** بعد الحذف.

## هيكل المشروع
```text
WaraqNotes/app/src/main/java/com/waraq/notes/
├── MainActivity.kt
├── data/
│   ├── NoteModel.kt         # نماذج النطاق (Note, ChecklistItem, NoteTint, ...)
│   ├── NoteEntity.kt        # كيان Room ومحولات الأنواع
│   ├── NoteDao.kt           # استعلامات Room التفاعلية (Flow)
│   ├── WaraqDatabase.kt     # قاعدة بيانات Room
│   ├── NoteRepository.kt    # طبقة المستودع
│   └── SampleData.kt        # بيانات عربية ابتدائية للتجربة
└── ui/
    ├── theme/               # Color.kt, Type.kt, Shape.kt, Theme.kt
    ├── state/               # NotesViewModel.kt
    ├── navigation/          # WaraqNavGraph.kt
    ├── components/          # NoteCard, TopSearchHeader, CategoryFilterBar, FloatingNavBar, NoteOptionsSheet, EmptyStateView
    └── screens/             # NotesHomeScreen.kt, NoteEditorScreen.kt
```

## التشغيل
1. افتح المجلد `WaraqNotes` في **Android Studio** (الإصدار Koala أو أحدث).
2. انتظر مزامنة Gradle (AGP `8.5.2` · Kotlin `1.9.24` · Compose BOM `2024.09.00`).
3. شغّل التطبيق على محاكي أو هاتف Android (يدعم `minSdk 26` حتى `targetSdk 35`).

> **نصيحة للخطوط**: يمكنك إضافة خط `Cairo` أو `IBM Plex Sans Arabic` في مجلد `app/src/main/res/font/` وتحديث `WaraqFontFamily` في `ui/theme/Type.kt` لتجربة طباعة عربية فائقة الجمال.
