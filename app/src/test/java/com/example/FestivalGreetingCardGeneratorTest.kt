package com.example

import com.example.data.ai.BharatAiService
import com.example.data.ai.FestivalGreetingCatalog
import com.example.data.ai.GreetingCardFestival
import com.example.data.ai.GreetingWishTone
import com.example.localization.IndianLanguageRegistry
import com.example.ui.GreetingCardBitmapRenderer
import com.example.ui.InstantCardTemplate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FestivalGreetingCardGeneratorTest {

    @Test
    fun all23Languages_produceLocalizedCardStudioLabelsTonesWishesAndSignatures() {
        val languages = IndianLanguageRegistry.allLanguages
        assertEquals(23, languages.size)

        val sampleFestival = GreetingCardFestival(
            id = "diwali_2026",
            defaultName = "Diwali",
            localizedNames = mapOf(
                "hi" to "दीपावली",
                "ta" to "தீபாவளி",
                "te" to "దీపావళి",
                "bn" to "দীপাবলি",
                "mr" to "दिवाळी",
                "gu" to "દિવાળી",
                "kn" to "ದೀಪಾವಳಿ",
                "or" to "ଦୀପାବଳି"
            ),
            dateIso = "2026-11-08",
            tradition = "Pan-India Festival of Lights",
            description = "Celebration of light over darkness with diyas, rangoli, and Lakshmi Puja."
        )

        for (lang in languages) {
            val ui = FestivalGreetingCatalog.uiLabelsFor(lang)
            assertTrue("Studio subtitle blank for ${lang.code}", ui.studioSubtitle.isNotBlank())
            assertTrue("Step 1 title blank for ${lang.code}", ui.step1FestivalTitle.isNotBlank())
            assertTrue("Step 2 title blank for ${lang.code}", ui.step2WishTitle.isNotBlank())
            assertTrue("Step 3 title blank for ${lang.code}", ui.step3ArtTitle.isNotBlank())
            assertTrue("AI compose wish button blank for ${lang.code}", ui.aiComposeWishButton.isNotBlank())
            assertTrue("One-tap full card button blank for ${lang.code}", ui.oneTapFullCardButton.isNotBlank())
            assertTrue("Refine artwork label blank for ${lang.code}", ui.refineArtworkLabel.isNotBlank())

            val localizedFestivalTitle = sampleFestival.displayTitle(lang.code)
            for (tone in GreetingWishTone.entries) {
                val toneLabel = tone.localizedLabel(lang.code)
                assertTrue("Tone label blank for ${lang.code} / ${tone.name}", toneLabel.isNotBlank())

                val wish = FestivalGreetingCatalog.defaultWishFor(
                    festivalTitle = localizedFestivalTitle,
                    language = lang,
                    recipientName = "Aarav",
                    tone = tone
                )
                assertTrue("Default wish blank for ${lang.code}", wish.isNotBlank())
                assertTrue("Recipient name missing in wish for ${lang.code}", wish.contains("Aarav"))
            }

            val salutation = FestivalGreetingCatalog.defaultSalutationFor(localizedFestivalTitle, lang.code)
            assertTrue("Salutation blank for ${lang.code}", salutation.isNotBlank())

            val signature = FestivalGreetingCatalog.formatSignatureLine("Nihar", lang.code)
            assertTrue("Signature missing sender name for ${lang.code}", signature.contains("Nihar"))
        }
    }

    @Test
    fun gujaratiAndKannada_haveDistinctNativeScriptWishesAcrossAll5Tones() {
        val gu = IndianLanguageRegistry.byCode("gu")
        val kn = IndianLanguageRegistry.byCode("kn")

        val guWishes = GreetingWishTone.entries.map {
            FestivalGreetingCatalog.defaultWishFor("દિવાળી", gu, "", it)
        }.toSet()
        val knWishes = GreetingWishTone.entries.map {
            FestivalGreetingCatalog.defaultWishFor("ದೀಪಾವಳಿ", kn, "", it)
        }.toSet()

        assertEquals(5, guWishes.size)
        assertEquals(5, knWishes.size)
        assertTrue(guWishes.all { it.contains("દિવાળી") })
        assertTrue(knWishes.all { it.contains("ದೀಪಾವಳಿ") })
    }

    @Test
    fun nativeScriptFontMappingAndInstantTemplates_coverCoreIndianScripts() {
        val coreIndicCodes = listOf("hi", "mr", "ta", "te", "bn", "gu", "kn")
        for (code in coreIndicCodes) {
            assertNotNull("Expected bundled font resource for $code", GreetingCardBitmapRenderer.fontResIdForLanguage(code))
        }
        assertEquals(R.font.noto_sans_devanagari, GreetingCardBitmapRenderer.fontResIdForLanguage("hi"))
        assertEquals(R.font.noto_sans_devanagari, GreetingCardBitmapRenderer.fontResIdForLanguage("mr"))
        assertEquals(R.font.noto_sans_tamil, GreetingCardBitmapRenderer.fontResIdForLanguage("ta"))
        assertEquals(R.font.noto_sans_telugu, GreetingCardBitmapRenderer.fontResIdForLanguage("te"))
        assertEquals(R.font.noto_sans_bengali, GreetingCardBitmapRenderer.fontResIdForLanguage("bn"))
        assertEquals(R.font.noto_sans_gujarati, GreetingCardBitmapRenderer.fontResIdForLanguage("gu"))
        assertEquals(R.font.noto_sans_kannada, GreetingCardBitmapRenderer.fontResIdForLanguage("kn"))

        val enTitleFont = GreetingCardBitmapRenderer.fontResIdForLanguage("en", isDisplayTitle = true)
        val enBodyFont = GreetingCardBitmapRenderer.fontResIdForLanguage("en", isDisplayTitle = false)
        assertNotNull(enTitleFont)
        assertNotNull(enBodyFont)
        assertNotEquals(enTitleFont, enBodyFont)

        assertEquals(5, InstantCardTemplate.entries.size)
        assertEquals(5, InstantCardTemplate.entries.map { it.id }.toSet().size)
    }

    @Test
    fun buildVisualPrompt_includesFestivalSpecificMotifsAndAll10ArtStyles() {
        assertEquals(10, FestivalGreetingCatalog.artStyles.size)

        val festivals = listOf(
            GreetingCardFestival("diwali", "Diwali", emptyMap(), "2026-11-08", "Hindu", "Festival of Lights"),
            GreetingCardFestival("pongal", "Thai Pongal", emptyMap(), "2026-01-14", "Tamil", "Harvest festival"),
            GreetingCardFestival("eid", "Eid al-Fitr", emptyMap(), "2026-03-20", "Islamic", "Celebration of Eid"),
            GreetingCardFestival("durga", "Durga Puja", emptyMap(), "2026-10-19", "Bengali", "Sharadotsav"),
            GreetingCardFestival("onam", "Thiruvonam (Onam)", emptyMap(), "2026-08-26", "Kerala", "Harvest festival"),
            GreetingCardFestival("bihu", "Rongali Bihu", emptyMap(), "2026-04-14", "Assam", "Assamese New Year")
        )

        for (fest in festivals) {
            for (style in FestivalGreetingCatalog.artStyles) {
                val prompt = FestivalGreetingCatalog.buildVisualPrompt(fest, style)
                assertTrue(prompt.contains(fest.defaultName))
                assertTrue(prompt.contains("no text", ignoreCase = true))
            }
        }
    }

    @Test
    fun parseGreetingPackageJson_parsesStructuredFirebaseAiGreetingAndVariations() {
        val rawJson = """
            {
              "festivalHeading": "शुभ दीपावली",
              "primaryWish": "प्रिय आरव, दीपों का यह पावन पर्व आपके जीवन में सुख, समृद्धि और उजाला लाए।",
              "poeticBlessing": "जगमग दीप जलें हर आँगन, खुशियों से महके आपका जीवन!",
              "traditionalSalutation": "॥ दीपावली की मंगलकामनाएँ ॥",
              "suggestedArtPrompt": "Golden Tanjore style Diwali greeting card with glowing brass diyas, lotus rangoli, and marigold garlands; clean bottom space for typography; no embedded text."
            }
        """.trimIndent()

        val pkg = BharatAiService.parseGreetingPackageJson(
            jsonText = rawJson,
            fallbackFestivalTitle = "दीपावली",
            fallbackArtPrompt = "Fallback prompt"
        )

        assertEquals("शुभ दीपावली", pkg.festivalHeading)
        assertTrue(pkg.primaryWish.contains("आरव"))
        assertTrue(pkg.poeticBlessing.contains("जगमग"))
        assertEquals("॥ दीपावली की मंगलकामनाएँ ॥", pkg.traditionalSalutation)
        assertTrue(pkg.suggestedArtPrompt.contains("Tanjore"))
        assertEquals(3, pkg.candidateWishes().size)
    }
}
