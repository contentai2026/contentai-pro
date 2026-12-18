package com.example.data.repository

import com.example.model.AiGenerationRequest
import com.example.model.AiGenerationResult
import com.example.model.AppLanguage
import com.example.model.ContentType
import com.example.model.PlatformTarget
import kotlinx.coroutines.delay

/**
 * Placeholder implementation used while Firebase AI Logic is not enabled.
 * Returns clearly labeled sample responses so the full workflow (editing, saving,
 * scheduling, credit deduction, history logging) can be exercised honestly.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false

    override suspend fun generate(request: AiGenerationRequest): Result<AiGenerationResult> {
        val trimmedTopic = request.topic.trim()
        if (request.type != ContentType.IMAGE_ANALYSIS && trimmedTopic.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    if (request.language == AppLanguage.FA) "موضوع یا متن ورودی خالی است."
                    else "Topic or input text cannot be empty."
                )
            )
        }
        if (request.type == ContentType.IMAGE_ANALYSIS && request.imageUri.isNullOrBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    if (request.language == AppLanguage.FA) "ابتدا یک تصویر انتخاب کنید."
                    else "Please pick an image first."
                )
            )
        }

        // Short realistic transition for loading state feedback
        delay(550L)

        val isFa = request.language == AppLanguage.FA
        val platformName = when (request.platform) {
            PlatformTarget.INSTAGRAM -> if (isFa) "اینستاگرام" else "Instagram"
            PlatformTarget.TIKTOK -> if (isFa) "تیک‌تاک" else "TikTok"
            PlatformTarget.BOTH -> if (isFa) "اینستاگرام و تیک‌تاک" else "Instagram & TikTok"
        }
        val topicLabel = trimmedTopic.ifBlank {
            if (isFa) "تصویر انتخاب‌شده" else "Selected image"
        }

        val (title, body, disclaimer) = if (isFa) {
            buildPersianSample(request, topicLabel, platformName)
        } else {
            buildEnglishSample(request, topicLabel, platformName)
        }

        val headerTag = if (isFa) {
            "[پاسخ نمونه محلی — برای تولید واقعی توسط Gemini، Firebase را فعال کنید]\n\n"
        } else {
            "[LOCAL SAMPLE RESPONSE — Enable Firebase to connect live Gemini AI]\n\n"
        }

        val fullBody = headerTag + body
        val estTokens = (fullBody.length / 4).coerceAtLeast(60)

        return Result.success(
            AiGenerationResult(
                title = title,
                body = fullBody,
                isPlaceholder = true,
                estimatedTokens = estTokens,
                creditCost = request.type.creditCost,
                disclaimer = disclaimer,
            )
        )
    }

    private fun buildPersianSample(
        request: AiGenerationRequest,
        topic: String,
        platform: String,
    ): Triple<String, String, String> {
        val tone = request.tone.ifBlank { "صمیمی" }
        val mode = request.subOption.ifBlank { "پیش‌فرض" }
        val noGuarantee = "توجه: هیچ ایده یا هشتگی نتیجه وایرال شدن را تضمین نمی‌کند."

        return when (request.type) {
            ContentType.IDEAS -> Triple(
                "ایده محتوا ($mode): $topic",
                buildString {
                    appendLine("پلتفرم: $platform | سبک: $mode | لحن: $tone")
                    appendLine()
                    appendLine("۱. «۳ اشتباه رایج درباره $topic که خیلی‌ها متوجه‌اش نیستند»")
                    appendLine("   فرمت: ریلز / ویدیوی کوتاه با متن روی تصویر و جمع‌بندی سریع.")
                    appendLine("۲. پشت‌صحنه واقعی و داستان شکل‌گیری $topic")
                    appendLine("   فرمت: استوری‌محور و صمیمی برای ایجاد اعتماد مخاطب.")
                    appendLine("۳. مقایسه قبل و بعد / راهنمای انتخاب هوشمندانه در $topic")
                    appendLine("   فرمت: کاروسل ۵ اسلایدی یا ویدیوی مقایسه‌ای.")
                    appendLine("۴. پاسخ به پرتکرارترین سوال مشتریان درباره $topic")
                    appendLine("   فرمت: دعوت مخاطب به کامنت گذاشتن برای بخش بعدی.")
                },
                noGuarantee
            )

            ContentType.SCRIPT -> {
                val dur = if (request.durationSeconds.isNotBlank()) "${request.durationSeconds} ثانیه" else mode
                Triple(
                    "سناریو ($dur): $topic",
                    buildString {
                        appendLine("مدت هدف: $dur | پلتفرم: $platform | لحن: $tone")
                        appendLine()
                        appendLine("• قلاب شروع (۳ ثانیه اول):")
                        appendLine("  «اگه هنوز درباره $topic این روش قدیمی رو امتحان می‌کنی، این ویدیو دقیقاً برای توئه!»")
                        appendLine()
                        appendLine("• متن اصلی:")
                        appendLine("  نکته اول: مسئله اصلی مخاطب را شفاف نشان بده.")
                        appendLine("  نکته دوم: راه‌حل عملی با محوریت $topic را مرحله‌به‌مرحله بگو.")
                        appendLine("  نکته سوم: یک مثال ملموس و قابل لمس اضافه کن.")
                        appendLine()
                        appendLine("• متن نریشن (Voice-over):")
                        appendLine("  «خیلی‌ها دنبال نتیجه سریع در $topic هستن، اما تفاوت واقعی توی همین جزئیات ساده‌ست...»")
                        appendLine()
                        appendLine("• پیشنهاد صحنه‌ها:")
                        appendLine("  صحنه ۱: کلوزآپ چهره یا محصول با تیتر درشت.")
                        appendLine("  صحنه ۲: کات سریع به نمایش کاربرد واقعی.")
                        appendLine("  صحنه ۳: جمع‌بندی با نور تمیز و لبخند.")
                        appendLine()
                        appendLine("• دعوت به اقدام (CTA):")
                        appendLine("  «این پست رو ذخیره کن تا گمش نکنی و نظرت رو توی کامنت بنویس!»")
                    },
                    ""
                )
            }

            ContentType.CAPTION -> Triple(
                "کپشن ($mode): $topic",
                buildString {
                    appendLine("سبک: $mode | لحن: $tone | پلتفرم: $platform")
                    appendLine()
                    appendLine("گاهی یک انتخاب کوچک در $topic می‌تواند تجربه روزانه را کاملاً متفاوت کند.")
                    appendLine("اگر دنبال کیفیت، وضوح و نتیجه واقعی هستی، جزئیات این پست را تا انتها بخوان.")
                    appendLine()
                    appendLine("چند نکته کلیدی:")
                    appendLine("• شروع با هدف شفاف برای مخاطب")
                    appendLine("• توضیح کوتاه و خوانا در پاراگراف‌های منظم")
                    appendLine("• پایان با یک سوال ساده برای شروع گفتگو")
                    appendLine()
                    appendLine("تجربه تو با $topic چطور بوده؟ همین پایین بنویس.")
                },
                ""
            )

            ContentType.HASHTAGS -> Triple(
                "هشتگ‌ها ($mode): $topic",
                buildString {
                    appendLine("دسته‌بندی‌شده برای $platform ($mode):")
                    appendLine()
                    appendLine("• موضوعی فارسی:")
                    appendLine("#تولید_محتوا #بازاریابی_اینستاگرام #کسب_و_کار_آنلاین #آموزش_کاربردی")
                    appendLine()
                    appendLine("• انگلیسی بین‌المللی:")
                    appendLine("#ContentCreator #SocialMediaTips #InstagramReels #TikTokCreator #DigitalMarketing")
                    appendLine()
                    appendLine("• برند و جامعه مخاطب:")
                    appendLine("#فروشگاه_آنلاین #رشد_ارگانیک #ایده_محتوا #BrandBuilding")
                },
                noGuarantee
            )

            ContentType.IMAGE_ANALYSIS -> Triple(
                "تحلیل نمونه تصویر ($mode)",
                buildString {
                    appendLine("فایل پیوست: تصویر کاربر از گالری (بارگذاری محلی بدون مجوز ذخیره‌سازی گسترده)")
                    appendLine("حالت انتخاب‌شده: $mode | هدف: $topic")
                    appendLine()
                    appendLine("• توضیح نمونه تصویر:")
                    appendLine("  کادربندی تمیز با تمرکز روی سوژه اصلی. پس‌زمینه ساده به خوانایی متن روی تصویر کمک می‌کند.")
                    appendLine("• پیشنهاد توضیح محصول:")
                    appendLine("  روی جزئیات بصری، حس لمس محصول و کاربرد روزمره تمرکز کنید.")
                    appendLine("• ایده کپشن تبلیغاتی:")
                    appendLine("  «کیفیتی که همین نگاه اول دیده می‌شود — برای جزئیات بیشتر پیام دهید.»")
                    appendLine("• نکته: برای تحلیل واقعی پیکسل‌های تصویر توسط Gemini Multimodal، Firebase را فعال کنید.")
                },
                ""
            )

            ContentType.REWRITER -> Triple(
                "متن ویرایش‌شده ($mode)",
                buildString {
                    appendLine("عملیات: $mode | لحن: $tone")
                    appendLine()
                    appendLine("متن ورودی:")
                    appendLine(topic)
                    appendLine()
                    appendLine("نسخه نمونه بازنویسی‌شده:")
                    appendLine("«$topic» — این متن در نسخه زنده Gemini با تمرکز بر روان‌نویسی، ساختار حرفه‌ای، املای دقیق و لحن $tone بازنویسی یا ترجمه می‌شود.")
                },
                ""
            )

            ContentType.MARKETING -> Triple(
                "برنامه بازاریابی ($mode): $topic",
                buildString {
                    appendLine("هدف: $mode | پلتفرم: $platform | لحن: $tone")
                    appendLine()
                    appendLine("۱. جایگاه‌یابی برند:")
                    appendLine("   یک مزیت مشخص درباره $topic را در یک جمله کوتاه برای بیوی پیج بنویسید.")
                    appendLine("۲. ستون‌های محتوا (Content Pillars):")
                    appendLine("   ۴۰٪ آموزشی • ۳۰٪ اعتمادسازی و پشت‌صحنه • ۲۰٪ معرفی محصول • ۱۰٪ تعاملی")
                    appendLine("۳. قیف تبدیل ساده:")
                    appendLine("   ریلز آگاهی‌بخش -> کاروسل راهنما -> استوری معرفی پیشنهاد -> پیام مستقیم/لینک خرید")
                    appendLine("۴. متن تبلیغاتی نمونه:")
                    appendLine("   «وقتشه تجربه‌ات از $topic رو حرفه‌ای‌تر کنی. جزئیات کامل همین‌جا در دسترس توئه.»")
                },
                ""
            )
        }
    }

    private fun buildEnglishSample(
        request: AiGenerationRequest,
        topic: String,
        platform: String,
    ): Triple<String, String, String> {
        val tone = request.tone.ifBlank { "Friendly" }
        val mode = request.subOption.ifBlank { "Default" }
        val noGuarantee = "Note: No hashtag or idea guarantees viral reach."

        return when (request.type) {
            ContentType.IDEAS -> Triple(
                "Content Ideas ($mode): $topic",
                buildString {
                    appendLine("Platform: $platform | Mode: $mode | Tone: $tone")
                    appendLine()
                    appendLine("1. \"3 Common Myths About $topic — Explained Simply\"")
                    appendLine("   Format: Short vertical video with bold on-screen text.")
                    appendLine("2. Behind-the-scenes story of building $topic")
                    appendLine("   Format: Authentic talking-head clip to build audience trust.")
                    appendLine("3. Quick side-by-side comparison for beginners in $topic")
                    appendLine("   Format: 5-slide carousel or fast-cut demo.")
                    appendLine("4. Answer your #1 audience FAQ on $topic")
                    appendLine("   Format: Reply video encouraging follow-up questions.")
                },
                noGuarantee
            )

            ContentType.SCRIPT -> {
                val dur = if (request.durationSeconds.isNotBlank()) "${request.durationSeconds}s" else mode
                Triple(
                    "Video Script ($dur): $topic",
                    buildString {
                        appendLine("Duration: $dur | Platform: $platform | Tone: $tone")
                        appendLine()
                        appendLine("• Hook (0–3s):")
                        appendLine("  \"Stop scrolling if you want better results with $topic — here is the simple framework.\"")
                        appendLine()
                        appendLine("• Main Script:")
                        appendLine("  Point 1: Frame the relatable problem clearly.")
                        appendLine("  Point 2: Walk through the practical fix centered on $topic.")
                        appendLine("  Point 3: Show one quick, real-world proof or example.")
                        appendLine()
                        appendLine("• Voice-over:")
                        appendLine("  \"Most creators overcomplicate $topic. Focus on these three crisp steps instead...\"")
                        appendLine()
                        appendLine("• Scene Suggestions:")
                        appendLine("  Scene 1: Close-up framing with large headline caption.")
                        appendLine("  Scene 2: B-roll demonstrating the core step.")
                        appendLine("  Scene 3: Clean wrap-up shot facing camera.")
                        appendLine()
                        appendLine("• Call to Action:")
                        appendLine("  \"Save this for your next shoot and drop your topic below!\"")
                    },
                    ""
                )
            }

            ContentType.CAPTION -> Triple(
                "Caption ($mode): $topic",
                buildString {
                    appendLine("Style: $mode | Tone: $tone | Platform: $platform")
                    appendLine()
                    appendLine("Small improvements in $topic add up faster than you think.")
                    appendLine("Keep the message clear, lead with value, and close with an easy conversation starter.")
                    appendLine()
                    appendLine("Key takeaways:")
                    appendLine("• Strong opening line above the fold")
                    appendLine("• Short, scannable spacing")
                    appendLine("• Clear CTA matched to your goal")
                    appendLine()
                    appendLine("What is your biggest challenge with $topic right now?")
                },
                ""
            )

            ContentType.HASHTAGS -> Triple(
                "Hashtags ($mode): $topic",
                buildString {
                    appendLine("Grouped sets for $platform ($mode):")
                    appendLine()
                    appendLine("• English Niche & Core:")
                    appendLine("#ContentCreator #SocialMediaStrategy #InstagramReels #TikTokTips #CreatorEconomy")
                    appendLine()
                    appendLine("• Persian Bilingual:")
                    appendLine("#تولید_محتوا #بازاریابی_دیجیتال #ایده_اینستاگرام #رشد_پیج")
                    appendLine()
                    appendLine("• Brand & Discovery:")
                    appendLine("#DigitalMarketing #BrandStorytelling #SmallBusinessTips #ContentCalendar")
                },
                noGuarantee
            )

            ContentType.IMAGE_ANALYSIS -> Triple(
                "Sample Image Analysis ($mode)",
                buildString {
                    appendLine("Attachment: Image selected via zero-permission Android Photo Picker")
                    appendLine("Mode: $mode | Goal note: $topic")
                    appendLine()
                    appendLine("• Sample Description:")
                    appendLine("  Clean subject hierarchy suitable for mobile feed cropping and overlay text.")
                    appendLine("• Product Description Draft:")
                    appendLine("  Highlight visual texture, key benefits, and everyday use cases.")
                    appendLine("• Ad Caption Idea:")
                    appendLine("  \"Crafted to stand out in every scroll — tap to explore details.\"")
                    appendLine("• Note: Enable Firebase AI Logic for real Gemini multimodal pixel analysis.")
                },
                ""
            )

            ContentType.REWRITER -> Triple(
                "Rewritten Text ($mode)",
                buildString {
                    appendLine("Action: $mode | Tone: $tone")
                    appendLine()
                    appendLine("Original:")
                    appendLine(topic)
                    appendLine()
                    appendLine("Sample Output:")
                    appendLine("\"$topic\" — With live Gemini connected via Firebase, this text will be cleanly rewritten, translated, expanded, or grammar-checked in a $tone voice.")
                },
                ""
            )

            ContentType.MARKETING -> Triple(
                "Marketing Plan ($mode): $topic",
                buildString {
                    appendLine("Focus: $mode | Platform: $platform | Tone: $tone")
                    appendLine()
                    appendLine("1. Positioning:")
                    appendLine("   Define one unmistakable promise for $topic in your bio header.")
                    appendLine("2. Content Pillars:")
                    appendLine("   40% Educational • 30% Proof & BTS • 20% Product/Offer • 10% Community")
                    appendLine("3. Simple Conversion Funnel:")
                    appendLine("   Discovery Reel -> Saveable Carousel -> Story Offer -> DM / Link Click")
                    appendLine("4. Sample Ad Copy:")
                    appendLine("   \"Ready to simplify $topic? Explore the smarter workflow built for creators.\"")
                },
                ""
            )
        }
    }
}
