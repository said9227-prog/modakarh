package com.waraq.notes.data

object SampleData {
    private const val HOUR_MS = 3_600_000L
    private const val DAY_MS = 86_400_000L

    fun initialNotes(now: Long = System.currentTimeMillis()): List<Note> = listOf(
        Note(
            id = "note-1",
            title = "خطة إطلاق النسخة الأولى",
            content = "التركيز على سلاسة التجربة وسرعة الوصول للكتابة من اللحظة الأولى. كل تفصيلة بصرية يجب أن تخدم الوضوح وتمنح المستخدم شعوراً بالهدوء.",
            category = NoteCategory.WORK,
            tint = NoteTint.WARM_SAND,
            checklist = listOf(
                ChecklistItem(id = "c1", text = "مراجعة نظام الألوان الليلي والنهاري", isDone = true),
                ChecklistItem(id = "c2", text = "اختبار اتجاه النصوص العربية RTL", isDone = true),
                ChecklistItem(id = "c3", text = "ضبط سلاسة الانتقال بين البطاقات والمحرر", isDone = false),
                ChecklistItem(id = "c4", text = "تجهيز أيقونة التطبيق ولقطات المتجر", isDone = false)
            ),
            tags = listOf("تصميم", "منتج"),
            isPinned = true,
            updatedAtMillis = now - 25 * 60_000L
        ),
        Note(
            id = "note-2",
            title = "اقتباس اليوم",
            content = "«البساطة الحقيقية لا تعني غياب التفاصيل، بل إزالة كل ما لا يضيف قيمة حتى يبقى الجوهر واضحاً كالورقة البيضاء.»",
            category = NoteCategory.PERSONAL,
            tint = NoteTint.CLASSIC,
            tags = listOf("تأمل", "إلهام"),
            isPinned = true,
            updatedAtMillis = now - 2 * HOUR_MS
        ),
        Note(
            id = "note-3",
            title = "قائمة كتب للقراءة هذا الشهر",
            content = "كتب هادئة في التصميم والتفكير الإبداعي وإدارة الوقت بدون ضجيج.",
            category = NoteCategory.READING,
            tint = NoteTint.SOFT_SAGE,
            checklist = listOf(
                ChecklistItem(id = "r1", text = "فن التفكير الواضح — رولف دوبلي", isDone = true),
                ChecklistItem(id = "r2", text = "تصميم الأشياء اليومية — دون نورمان", isDone = false),
                ChecklistItem(id = "r3", text = "العمل العميق — كال نيوبورت", isDone = false)
            ),
            tags = listOf("قراءة", "تطوير"),
            updatedAtMillis = now - 5 * HOUR_MS
        ),
        Note(
            id = "note-4",
            title = "أفكار لمقال قادم",
            content = "كيف يؤثر الفراغ البصري على تركيز القارئ؟ مقارنة بين التطبيقات المزدحمة والمفكرات الهادئة ذات الهوامش المريحة.",
            category = NoteCategory.IDEAS,
            tint = NoteTint.MIST_BLUE,
            tags = listOf("كتابة", "تجربة_المستخدم"),
            updatedAtMillis = now - DAY_MS
        ),
        Note(
            id = "note-5",
            title = "مقاضي نهاية الأسبوع",
            content = "كل ما نحتاجه لتجديد المطبخ وإعداد قهوة صباحية رائعة.",
            category = NoteCategory.TASKS,
            tint = NoteTint.BLUSH_CLAY,
            checklist = listOf(
                ChecklistItem(id = "s1", text = "حبوب قهوة مختصة محمصة حديثاً", isDone = false),
                ChecklistItem(id = "s2", text = "شاي أخضر ونعناع طازج", isDone = true),
                ChecklistItem(id = "s3", text = "عسل سدر وتمر", isDone = false),
                ChecklistItem(id = "s4", text = "خبز أسمر وزيت زيتون", isDone = false)
            ),
            tags = listOf("منزل"),
            updatedAtMillis = now - 2 * DAY_MS
        ),
        Note(
            id = "note-6",
            title = "تأملات صباحية",
            content = "ابدأ يومك بعشرين دقيقة من الصمت والكتابة الحرة قبل فتح أي إشعار. الأفكار الأصفى تظهر دائماً في الساعات الأولى.",
            category = NoteCategory.PERSONAL,
            tint = NoteTint.OLIVE_MIST,
            tags = listOf("عادات", "صباح"),
            updatedAtMillis = now - 3 * DAY_MS
        ),
        Note(
            id = "note-7",
            title = "ملخص اجتماع الفريق",
            content = "اتفقنا على اعتماد بنية MVVM مع Jetpack Compose وRoom، وتقسيم الشاشات إلى مكونات صغيرة قابلة لإعادة الاستخدام.",
            category = NoteCategory.WORK,
            tint = NoteTint.CLASSIC,
            tags = listOf("اجتماع", "كوتلين"),
            isArchived = true,
            updatedAtMillis = now - 6 * DAY_MS
        )
    )
}
