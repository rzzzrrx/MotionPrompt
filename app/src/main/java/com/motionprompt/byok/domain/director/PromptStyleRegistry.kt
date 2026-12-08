package com.motionprompt.byok.domain.director

import androidx.compose.runtime.Immutable
import com.motionprompt.byok.domain.model.TargetAiOption

enum class ContentMode(
    val label: String,
    val narrativeStructure: String,
) {
    INFORMATIONAL(
        label = "Explainer",
        narrativeStructure = "Hook -> Core Concept -> Visual Analogy -> Key Takeaway",
    ),
    STORYTELLING(
        label = "Storytelling",
        narrativeStructure = "Opening Tension -> Rising Action -> Turning Point -> Payoff",
    ),
    INVESTIGATIVE(
        label = "Deep Dive / Docu",
        narrativeStructure = "Cold Open -> Evidence & Context -> Real-World Breakdown -> Closing Thought",
    ),
    SHOWCASE(
        label = "Showcase",
        narrativeStructure = "Pain Point -> Reveal -> Feature in Action -> Final Impression",
    ),
    QUICK_TIPS(
        label = "Quick Breakdown",
        narrativeStructure = "Bold Hook -> 3-4 Rapid Visual Beats -> Punchy Summary",
    ),
}

@Immutable
data class StyleDirectives(
    val aesthetic: String,
    val lighting: String,
    val camera: String,
    val avoid: String,
)

@Immutable
data class VisualStylePreset(
    val id: String,
    val label: String,
    val keywords: List<String>,
    val secondaryKeywords: List<String> = emptyList(),
    val recommendedMode: ContentMode? = null,
    val boostForCodeAi: Boolean = false,
    val directives: StyleDirectives,
)

@Immutable
data class StyleRecommendation(
    val recommendedStyleIds: List<String> = emptyList(),
    val suggestedMode: ContentMode? = null,
)

object PromptStyleRegistry {
    const val AUTO_MATCH_ID = "auto_match"
    const val CUSTOM_ID = "custom"

    val presets: List<VisualStylePreset> = listOf(
        VisualStylePreset(
            id = AUTO_MATCH_ID,
            label = "Auto-Match Topic",
            keywords = emptyList(),
            recommendedMode = null,
            boostForCodeAi = false,
            directives = StyleDirectives(
                aesthetic = "Invent the optimal visual language directly from the topic and content mode, defining a cohesive tactile world and palette in style_bible.",
                lighting = "Choose a signature lighting mood tailored to the subject's emotional tone and keep it consistent across all scenes.",
                camera = "Design purposeful camera choreography matched to the narrative pacing and aspect ratio.",
                avoid = "Generic stock-footage look, inconsistent visual themes between scenes, cliché glowing green matrix code.",
            ),
        ),
        VisualStylePreset(
            id = "visual_metaphor_3d",
            label = "3D Visual Metaphor",
            keywords = listOf(
                "privacy", "security", "encryption", "hack", "phishing", "vpn", "data",
                "ai", "algorithm", "finance", "crypto", "psychology",
                "privasi", "keamanan", "enkripsi", "penipuan", "peretas", "siber", "algoritma",
            ),
            recommendedMode = ContentMode.INFORMATIONAL,
            boostForCodeAi = false,
            directives = StyleDirectives(
                aesthetic = "Photoreal abstract glass, translucent prisms, brushed metal, light filaments, and physical sculptures representing invisible digital or mental concepts.",
                lighting = "Controlled dark studio key light with crisp specular rim highlights, caustic refractions, and subtle volumetric haze.",
                camera = "Slow precision macro glides, controlled orbital arcs, and deliberate rack-focus reveals.",
                avoid = "Cliché green matrix rain, cheesy hooded hackers typing on glowing keyboards, flat clip-art icons.",
            ),
        ),
        VisualStylePreset(
            id = "cinematic_noir",
            label = "Cinematic Noir",
            keywords = listOf(
                "spy", "surveillance", "scam", "crime", "mystery", "threat", "dark",
                "hacker", "dystopia", "thriller",
                "mata-mata", "misteri", "ancaman", "pengawasan", "gelap", "kasus",
            ),
            secondaryKeywords = listOf(
                "privacy", "security", "phishing", "encryption", "privasi", "keamanan", "penipuan", "peretas", "siber",
            ),
            recommendedMode = ContentMode.INVESTIGATIVE,
            boostForCodeAi = false,
            directives = StyleDirectives(
                aesthetic = "High-contrast neo-noir atmosphere with deep ink shadows, wet reflective surfaces, and tense architectural framing.",
                lighting = "Hard directional chiaroscuro shadows, moody sodium-amber or cold steel-blue rim lighting cutting through haze.",
                camera = "Slow creeping dolly-ins, low-angle tension holds, and unhurried pan reveals across shadow lines.",
                avoid = "Flat bright daytime lighting, cartoonish colors, chaotic whip-pans.",
            ),
        ),
        VisualStylePreset(
            id = "docu_surveillance",
            label = "Docu / Surveillance",
            keywords = listOf(
                "documentary", "real", "news", "case study", "cctv", "tracking", "leaked",
                "exposed", "history",
                "dokumenter", "investigasi", "fakta", "sejarah", "bocor", "pelacakan",
            ),
            recommendedMode = ContentMode.INVESTIGATIVE,
            boostForCodeAi = false,
            directives = StyleDirectives(
                aesthetic = "Grounded investigative documentary realism combining archival evidence textures, subtle CCTV framing, and tactile paper/map overlays.",
                lighting = "Naturalistic overcast, fluorescent practicals, and moody screen-glow ambient illumination.",
                camera = "Subtle handheld micro-drift, slow push-in on evidence details, and wide-to-tight observational framing.",
                avoid = "Over-glossy CGI polish, sci-fi holograms, overly stylized cartoon shading.",
            ),
        ),
        VisualStylePreset(
            id = "motion_infographic",
            label = "Motion Infographic",
            keywords = listOf(
                "how", "guide", "tips", "stats", "data", "compare", "system",
                "architecture", "code", "tutorial",
                "cara", "panduan", "perbandingan", "sistem", "statistik",
            ),
            recommendedMode = ContentMode.QUICK_TIPS,
            boostForCodeAi = true,
            directives = StyleDirectives(
                aesthetic = "Editorial dark motion graphics with razor-sharp geometric diagrams, modular data cards, and clean HUD indicator layers.",
                lighting = "Crisp self-illuminated vector accents over deep obsidian matte layers with restrained glow hierarchy.",
                camera = "Snappy geometric pans, clean scale-zoom focus shifts between diagram nodes, and smooth ease-out settles.",
                avoid = "Cluttered walls of unreadable text, messy rainbow gradients, noisy particle clutter.",
            ),
        ),
        VisualStylePreset(
            id = "minimal_tech",
            label = "Minimal Tech",
            keywords = listOf(
                "app", "software", "tech", "gadget", "coding", "ui", "startup", "developer",
                "teknologi", "aplikasi",
            ),
            recommendedMode = ContentMode.SHOWCASE,
            boostForCodeAi = true,
            directives = StyleDirectives(
                aesthetic = "Ultra-clean matte anodized hardware and glass-layered UI surfaces with disciplined Swiss-grid spacing.",
                lighting = "Precision softbox studio lighting with subtle edge-light sweeps across dark matte surfaces.",
                camera = "Smooth gimbal product glides, slight 3D tilt reveals, and crisp spring-settled macro framing.",
                avoid = "Busy backgrounds, harsh neon overload, dated skeuomorphic clutter.",
            ),
        ),
        VisualStylePreset(
            id = "science_space",
            label = "Science & Space",
            keywords = listOf(
                "space", "planet", "cosmos", "universe", "physics", "star", "biology",
                "atom", "science",
                "luar angkasa", "bintang", "fisika", "sains",
            ),
            recommendedMode = ContentMode.INFORMATIONAL,
            boostForCodeAi = false,
            directives = StyleDirectives(
                aesthetic = "Awe-inspiring macro-to-cosmic scale shifts blending tactile planetary bodies, cellular structures, and luminous energy fields.",
                lighting = "Volumetric stellar rim light, bioluminescent glow gradients, and deep cosmic contrast.",
                camera = "Weightless orbital sweeps, continuous scale-zoom transitions from microscopic to cosmic vistas.",
                avoid = "Flat textbook diagrams, harsh white flashes, low-detail stock starfields.",
            ),
        ),
        VisualStylePreset(
            id = "stylized_cozy",
            label = "Stylized / Cozy",
            keywords = listOf(
                "game", "cozy", "indie", "cute", "animation", "fantasy", "adventure", "pet",
                "karakter", "petualangan", "lucu", "santai",
            ),
            recommendedMode = ContentMode.STORYTELLING,
            boostForCodeAi = false,
            directives = StyleDirectives(
                aesthetic = "Charming miniature diorama 3D and storybook illustration feel with tactile clay/felt textures and warm inviting palettes.",
                lighting = "Golden-hour sunbeams, soft lantern bounce light, and gentle ambient occlusion.",
                camera = "Gentle floating diorama pans, playful slight push-ins, and bouncy spring-eased transitions.",
                avoid = "Cold sterile minimalism, harsh gritty shadows, uncanny photorealism.",
            ),
        ),
        VisualStylePreset(
            id = CUSTOM_ID,
            label = "Custom",
            keywords = emptyList(),
            recommendedMode = null,
            boostForCodeAi = false,
            directives = StyleDirectives(
                aesthetic = "Follow the user's custom visual style description strictly.",
                lighting = "Derive lighting directly from the custom style description and keep it unified.",
                camera = "Match camera motion to the custom style's tone and pacing.",
                avoid = "Drifting away from the custom visual style or adding generic filler.",
            ),
        ),
    )

    fun findById(id: String): VisualStylePreset =
        presets.firstOrNull { it.id == id } ?: presets.first()

    fun orderedForUi(recommendedStyleIds: List<String>): List<VisualStylePreset> {
        val autoMatch = findById(AUTO_MATCH_ID)
        val custom = findById(CUSTOM_ID)
        val middle = presets.filter { it.id != AUTO_MATCH_ID && it.id != CUSTOM_ID }
        val recommendedSet = recommendedStyleIds.toSet()
        val recommended = recommendedStyleIds.mapNotNull { recId ->
            middle.firstOrNull { it.id == recId }
        }
        val remaining = middle.filterNot { it.id in recommendedSet }
        return buildList {
            add(autoMatch)
            addAll(recommended)
            addAll(remaining)
            add(custom)
        }
    }

    fun computeRecommendations(
        topic: String,
        targetAi: TargetAiOption,
    ): StyleRecommendation {
        val normalized = topic.trim().lowercase()
        val isCodeAi = targetAi == TargetAiOption.CODE_ANIMATION
        if (normalized.isEmpty() && !isCodeAi) {
            return StyleRecommendation()
        }

        val scored = presets
            .filter { it.id != AUTO_MATCH_ID && it.id != CUSTOM_ID }
            .map { preset ->
                var score = 0
                if (normalized.isNotEmpty()) {
                    for (keyword in preset.keywords) {
                        if (matchesKeyword(normalized, keyword)) {
                            score += 3
                        }
                    }
                    for (secondary in preset.secondaryKeywords) {
                        if (matchesKeyword(normalized, secondary)) {
                            score += 2
                        }
                    }
                }
                if (isCodeAi && preset.boostForCodeAi) {
                    score += 2
                }
                preset to score
            }
            .filter { (_, score) -> score > 0 }
            .sortedByDescending { (_, score) -> score }

        val topPresets = scored.take(2).map { it.first }
        return StyleRecommendation(
            recommendedStyleIds = topPresets.map { it.id },
            suggestedMode = topPresets.firstOrNull()?.recommendedMode,
        )
    }

    private fun matchesKeyword(normalizedTopic: String, keyword: String): Boolean {
        return if (keyword.length <= 3 && !keyword.contains(' ') && !keyword.contains('-')) {
            Regex("\\b${Regex.escape(keyword)}\\b").containsMatchIn(normalizedTopic)
        } else {
            normalizedTopic.contains(keyword)
        }
    }
}
