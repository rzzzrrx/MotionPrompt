package com.motionprompt.byok.data.local.sample

import com.motionprompt.byok.domain.model.DesignBible
import com.motionprompt.byok.domain.model.FinalAssemblyPrompt
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.PromptPack
import com.motionprompt.byok.domain.model.ScenePrompt
import com.motionprompt.byok.domain.model.StoryboardScene

object SampleProjectSeed {

    const val SAMPLE_PROJECT_ID = "sample-petit-planet-45s"

    fun createSampleProject(): Project {
        val designBible = DesignBible(
            summary = "A warm, tactile cozy-space motion system built for 9:16 vertical storytelling. Deep twilight indigo canvases make miniature floating worlds glow with soft butter-gold rim light and mint-cyan telemetry badges.",
            colorPaletteHex = listOf(
                "#0B1026",
                "#182247",
                "#F9D689",
                "#7CE8D8",
                "#F48FB1",
                "#F8FAFC",
            ),
            backgroundRules = "Persistent deep space vertical gradient from #0B1026 (top) to #182247 (bottom) with 3-layer parallax starfield at 18% opacity and subtle radial nebula glow behind focal planetoids. Never flash pure white backgrounds.",
            easingRules = "Primary entrances use a smooth spring entrance with a gentle, weightless bounce; camera pans and orbital drifts glide with a silky ease-out settle.",
            captionSafeZoneRule = "Strictly reserve the bottom 22% of the 9:16 vertical frame (bottom fifth) for kinetic captions. Zero hero planets, labels, or buttons may cross into this lower caption band.",
            typographyAndStyleNotes = "Rounded geometric display headlines (Plus Jakarta Sans Bold, #F8FAFC) with soft #0B1026 contrast halo; clean monospace telemetry pills in #7CE8D8 with a subtle translucent tint.",
            animationPrompt = """
                [PHASE A · DESIGN BIBLE · PETIT PLANET 45S COZY SPACE EXPLAINER]
                Format: 9:16 vertical (1080x1920), 45 seconds total.
                Palette: Void Indigo #0B1026, Twilight Navy #182247, Lantern Gold #F9D689, Mint Orbit #7CE8D8, Cozy Rose #F48FB1, Cloud White #F8FAFC.
                Background: Continuous multi-layer parallax starfield over #0B1026 -> #182247 gradient with soft nebula bokeh. Keep the starfield uninterrupted across all scene transitions.
                Motion Language: Smooth spring entrances with gentle weightless bounce for pop-ins; silky ease-out glides for orbital camera sweeps.
                Safe Zone: Bottom 22% of the vertical frame strictly reserved for captions. Keep all focal planets, cottages, and callouts comfortably in the upper and middle 78% of the frame.
                Negative Rules: No harsh strobe flashes, no cluttered HUD text, no photorealistic stock footage, no elements overlapping the bottom caption band.
            """.trimIndent(),
        )

        val storyboard = listOf(
            StoryboardScene(
                sceneNumber = 1,
                startTime = "0:00",
                endTime = "0:07",
                title = "The Pocket-Sized Universe Hook",
                voiceoverLine = "What if an entire galaxy could fit inside a cozy neighborhood you can walk across in five minutes?",
                visualBeat = "A glowing lantern-lit miniature planetoid pops into center frame as tiny orbiting moons trace dotted mint rings around it.",
            ),
            StoryboardScene(
                sceneNumber = 2,
                startTime = "0:07",
                endTime = "0:15",
                title = "Meet Your Own Petit Planet",
                voiceoverLine = "In Petit Planet, every traveler shapes a miniature world—planting starlit gardens, winding paths, and tiny hillside cottages.",
                visualBeat = "Planet rotates smoothly as three modular diorama tiles (garden, stone path, warm cottage) spring upward from the curved horizon.",
            ),
            StoryboardScene(
                sceneNumber = 3,
                startTime = "0:15",
                endTime = "0:22",
                title = "Day-to-Starlight Mood Shift",
                voiceoverLine = "As the sky drifts from golden afternoon into velvet twilight, paper lanterns flicker on and fireflies swirl between the trees.",
                visualBeat = "Warm amber sunset arc sweeps behind the planet, transitioning sky tint into deep twilight while cottage windows and firefly trails glow.",
            ),
            StoryboardScene(
                sceneNumber = 4,
                startTime = "0:22",
                endTime = "0:30",
                title = "Hop Across Neighboring Moons",
                voiceoverLine = "When you are ready for company, launch a tiny star-skiff along shimmering orbital bridges to visit friends across the cluster.",
                visualBeat = "Camera zooms out to reveal three cozy neighboring planets connected by dotted #7CE8D8 flight arcs as a miniature skiff glides between them.",
            ),
            StoryboardScene(
                sceneNumber = 5,
                startTime = "0:30",
                endTime = "0:38",
                title = "Cozy Rituals & Shared Stargazing",
                voiceoverLine = "Trade rare meteor seeds, brew comet tea by the campfire, and watch constellations draw themselves overhead.",
                visualBeat = "Split card-free composition: campfire spark particles float up into animated constellation line art connecting three bright stars.",
            ),
            StoryboardScene(
                sceneNumber = 6,
                startTime = "0:38",
                endTime = "0:45",
                title = "Your Small World Awaits",
                voiceoverLine = "Small worlds feel bigger when you build them together. Ready to claim your own corner of the cosmos?",
                visualBeat = "Hero planet settles gently at upper-center while title lockup 'PETIT PLANET' and subtle glowing CTA badge fade in cleanly above safe zone.",
            ),
        )

        val scenePrompts = listOf(
            ScenePrompt(
                sceneNumber = 1,
                title = "The Pocket-Sized Universe Hook",
                timeRange = "0:00 - 0:07",
                transitionIn = "Soft iris bloom from a single #F9D689 star point over the continuous #0B1026 starfield.",
                placement = "Hero miniature planetoid centered at x=540px, y=760px (diameter 460px), dotted orbital rings extending to x=140..940px. Bottom 22% kept clear.",
                motionBeats = listOf(
                    "0.0s-1.2s: Central star point expands with a smooth spring entrance into a stylized pastel-indigo miniature planet.",
                    "1.2s-3.0s: Two dotted #7CE8D8 orbital paths draw smoothly clockwise around the planet.",
                    "3.0s-5.2s: Tiny lantern-glowing moon and miniature floating mailbox enter orbit with a gentle floating bob.",
                    "5.2s-7.0s: Subtle slow camera push-in with drifting stardust bokeh preparing for surface reveal.",
                ),
                negativeConstraints = listOf(
                    "Do not place any orbital ring or planet edge inside the bottom 22% caption safe zone.",
                    "No harsh neon glare or fast jittery camera shake.",
                    "No text overlays competing with the bottom caption safe zone.",
                ),
                captionSync = "Sync kinetic highlight on 'entire galaxy' at 1.4s and 'five minutes' at 5.0s inside bottom 22% band.",
                fullAnimationPrompt = """
                    Create Scene 1 (0:00-0:07, 9:16 vertical) following the Petit Planet Design Bible.
                    Transition In: Soft iris bloom from a single Lantern Gold (#F9D689) star point over the continuous #0B1026 -> #182247 parallax starfield.
                    Framing: Center a stylized tactile miniature planetoid in the upper-middle frame with two inclined dotted Mint Orbit (#7CE8D8) rings. Keep everything strictly above the bottom 22% caption safe zone.
                    Second-by-Second Motion:
                    - 0.0s-1.2s: Star bursts smoothly with a weightless spring entrance into the floating planetoid with soft gold rim lighting.
                    - 1.2s-3.0s: Dotted orbital tracks trace clockwise around the equator.
                    - 3.0s-5.2s: A tiny glowing moon and floating cottage mailbox glide onto the tracks with a gentle floating hover.
                    - 5.2s-7.0s: Smooth ease-out camera push-in as stardust drifts upward.
                    Negative Constraints: No elements entering the bottom 22% caption band, no photorealistic textures, no rapid flashing.
                    Caption Sync: Emphasize 'entire galaxy' (1.4s) and 'five minutes' (5.0s) in bottom caption zone.
                """.trimIndent(),
            ),
            ScenePrompt(
                sceneNumber = 2,
                title = "Meet Your Own Petit Planet",
                timeRange = "0:07 - 0:15",
                transitionIn = "Continuous 35-degree clockwise planet roll from Scene 1 with zero hard cut.",
                placement = "Curved planet horizon occupying y=780px to y=1380px; diorama tiles pop along the upper arc between y=420px and y=1020px.",
                motionBeats = listOf(
                    "0.0s-1.8s: Camera tilts closer to the upper hemisphere as the planet rotates smoothly into place.",
                    "1.8s-3.6s: Starlit garden patch with tiny pastel flowers springs out of the left crest with staggered petal bounce.",
                    "3.6s-5.4s: Curved stepping-stone path tiles ripple sequentially across the center ridge.",
                    "5.4s-8.0s: Cozy hillside cottage with chimney smoke curl pops up on the right crest while a small Mint Orbit pill badge reads 'CUSTOM BIOME'.",
                ),
                negativeConstraints = listOf(
                    "Keep planet bottom silhouette cleanly above y=1460px.",
                    "Avoid overlapping UI badges with cottage roof.",
                    "No sharp linear motion; every pop must overshoot softly via spring easing.",
                ),
                captionSync = "Sync tile pops to 'starlit gardens' (2.2s), 'winding paths' (4.1s), and 'hillside cottages' (5.8s).",
                fullAnimationPrompt = """
                    Create Scene 2 (0:07-0:15, 9:16 vertical) continuing directly from Scene 1's planetoid.
                    Transition In: Seamless clockwise roll of the miniature planet with no hard cut.
                    Framing: Frame the upper curved horizon in the middle of the canvas so three modular diorama elements rise cleanly into the upper-middle showcase area. Bottom 22% stays completely clear.
                    Second-by-Second Motion:
                    - 0.0s-1.8s: Smooth camera glide toward the northern hemisphere.
                    - 1.8s-3.6s: Starlit garden cluster pops upward on the left arc with a gentle staggered spring entrance.
                    - 3.6s-5.4s: Stepping-stone tiles ripple in one-by-one along the center curve with a quick playful stagger.
                    - 5.4s-8.0s: Warm hillside cottage pops on the right crest with gentle curling chimney smoke and a floating pill badge 'CUSTOM BIOME' in #7CE8D8.
                    Negative Constraints: Never cross into the bottom 22% caption zone, no cluttered labels, no jerky motion.
                    Caption Sync: Match diorama pops to 'starlit gardens' (2.2s), 'winding paths' (4.1s), 'hillside cottages' (5.8s).
                """.trimIndent(),
            ),
            ScenePrompt(
                sceneNumber = 3,
                title = "Day-to-Starlight Mood Shift",
                timeRange = "0:15 - 0:22",
                transitionIn = "Warm #F9D689 sunlight sweep arcs left-to-right across the Scene 2 cottage horizon.",
                placement = "Cottage silhouette and glowing lantern trees centered at y=600..1240px; celestial arc sweeps behind at y=300..650px.",
                motionBeats = listOf(
                    "0.0s-2.0s: Golden afternoon glow washes over the planet surface as a stylized sun disc glides down behind the right horizon.",
                    "2.0s-4.2s: Sky shifts smoothly into rich velvet twilight (#0B1026) while cottage windows illuminate in #F9D689.",
                    "4.2s-6.0s: Hanging paper lanterns ignite one by one along the winding path with soft radial halos.",
                    "6.0s-7.0s: 14 glowing #F9D689 and #7CE8D8 firefly particles trace curling Lissajous ribbons upward.",
                ),
                negativeConstraints = listOf(
                    "Do not let glow bloom wash out text contrast or spill below y=1480px.",
                    "No abrupt lighting cut; color grading must interpolate smoothly over 2.2 seconds.",
                ),
                captionSync = "Match lighting shift to 'velvet twilight' (2.5s) and firefly swirl to 'between the trees' (5.6s).",
                fullAnimationPrompt = """
                    Create Scene 3 (0:15-0:22, 9:16 vertical) transforming the Scene 2 hillside into twilight.
                    Transition In: Golden #F9D689 sunlight arc sweeps smoothly from left to right behind the cottage.
                    Framing: Keep cottage and lantern trees framed in the center band with the celestial sun-to-moon arc sweeping behind in the upper sky; bottom 22% strictly clear.
                    Second-by-Second Motion:
                    - 0.0s-2.0s: Stylized sun sets gently along the upper orbital arc, warming the horizon.
                    - 2.0s-4.2s: Sky crossfades smoothly into deep twilight #0B1026 as cottage windows warm up with soft #F9D689 glow.
                    - 4.2s-6.0s: Miniature paper lanterns along the path flicker on sequentially in a gentle wave.
                    - 6.0s-7.0s: Luminous gold and mint fireflies spiral lazily upward through the trees.
                    Negative Constraints: No harsh exposure flashes, no elements entering bottom 22% caption zone.
                    Caption Sync: Time twilight shift with 'velvet twilight' (2.5s) and lantern glow with 'paper lanterns' (4.4s).
                """.trimIndent(),
            ),
            ScenePrompt(
                sceneNumber = 4,
                title = "Hop Across Neighboring Moons",
                timeRange = "0:22 - 0:30",
                transitionIn = "Pull-back zoom-out (1.0x -> 0.42x) from the glowing twilight planet into a cozy 3-planet constellation cluster.",
                placement = "Three distinct miniature planets arranged in a balanced triangle across x=220..860px, y=360..1280px, linked by curved #7CE8D8 dotted flight bridges.",
                motionBeats = listOf(
                    "0.0s-2.0s: Smooth zoom-out reveals two neighboring worlds—one cozy rose cherry-blossom moon (#F48FB1), one mint crystal observatory moon (#7CE8D8).",
                    "2.0s-4.0s: Glowing dotted orbital bridges draw between the planets with pulsing light chevrons.",
                    "4.0s-6.8s: A tiny lantern-powered star-skiff launches from the home planet and glides along the curved Bezier arc to the rose moon, leaving a soft comet ribbon.",
                    "6.8s-8.0s: Arrival ripple ring expands gently on the destination planet.",
                ),
                negativeConstraints = listOf(
                    "Keep lower planet well above y=1440px.",
                    "Avoid tiny unreadable icons on the star-skiff; keep silhouette bold and readable on phone screens.",
                ),
                captionSync = "Align skiff launch with 'tiny star-skiff' (3.8s) and arrival ripple with 'visit friends' (6.6s).",
                fullAnimationPrompt = """
                    Create Scene 4 (0:22-0:30, 9:16 vertical) expanding from Scene 3 into a multi-planet cluster.
                    Transition In: Smooth ease-out camera pull-back turning the twilight planet into the lower-left node of a 3-world triangle.
                    Framing: Position three stylized miniature planets in a balanced triangle across the upper-middle canvas (Home Indigo, Cherry Rose #F48FB1, Mint Observatory #7CE8D8). Reserve bottom 22% for captions.
                    Second-by-Second Motion:
                    - 0.0s-2.0s: Camera zooms out smoothly as neighboring planets float gently into frame.
                    - 2.0s-4.0s: Curved dotted #7CE8D8 flight arcs draw between all three worlds.
                    - 4.0s-6.8s: Miniature star-skiff arcs gracefully from Home Planet to Cherry Rose Planet with a fading #F9D689 stardust trail.
                    - 6.8s-8.0s: Soft concentric landing ripple pulses on arrival.
                    Negative Constraints: Zero overlap with the bottom 22% caption zone, no busy HUD clutter.
                    Caption Sync: Sync skiff takeoff to 'tiny star-skiff' (3.8s) and ripple to 'visit friends' (6.6s).
                """.trimIndent(),
            ),
            ScenePrompt(
                sceneNumber = 5,
                title = "Cozy Rituals & Shared Stargazing",
                timeRange = "0:30 - 0:38",
                transitionIn = "Landing ripple expands softly to frame a cozy campfire overlook on the Cherry Rose moon.",
                placement = "Two cozy silhouettes + crackling campfire at y=980..1360px; overhead sky canvas y=260..920px dedicated to animated constellation lines.",
                motionBeats = listOf(
                    "0.0s-2.2s: Two floating collectible badges ('Meteor Seed' in #F48FB1 and 'Comet Tea' in #F9D689) bob gently left and right of the campfire.",
                    "2.2s-4.5s: Warm embers drift upward from the fire, morphing seamlessly into bright anchor stars in the upper sky.",
                    "4.5s-7.0s: Fine #7CE8D8 constellation lines connect the anchor stars to draw a smiling teacup-and-planet emblem.",
                    "7.0s-8.0s: Constellation pulses once with soft radial shimmer before drifting gently upward.",
                ),
                negativeConstraints = listOf(
                    "Keep campfire base above y=1380px so captions never cover the characters.",
                    "No dark muddy contrast; maintain crisp rim light on silhouettes.",
                ),
                captionSync = "Sync badges to 'meteor seeds' (1.0s) and 'comet tea' (2.6s); draw constellation on 'constellations draw themselves' (4.8s).",
                fullAnimationPrompt = """
                    Create Scene 5 (0:30-0:38, 9:16 vertical) showing cozy rituals and stargazing.
                    Transition In: Soft circular ripple wipe from Scene 4's landing ring into a campfire hilltop scene.
                    Framing: Campfire and two minimalist stargazer silhouettes sit in the lower-middle third above the safe zone; the upper sky hosts animated constellation line art. Keep bottom 22% clear.
                    Second-by-Second Motion:
                    - 0.0s-2.2s: Glowing floating badges for 'Meteor Seed' (#F48FB1) and 'Comet Tea' (#F9D689) pop in with a soft spring entrance.
                    - 2.2s-4.5s: Rising amber campfire sparks float upward and lock into seven luminous star points.
                    - 4.5s-7.0s: Crisp #7CE8D8 constellation lines trace smoothly between the stars forming a charming cosmos-teacup emblem.
                    - 7.0s-8.0s: Soft shimmer wave sweeps through the constellation.
                    Negative Constraints: Keep all ground art above the bottom 22% caption zone, no rapid strobing embers.
                    Caption Sync: Match badges to 'meteor seeds' (1.0s), 'comet tea' (2.6s), and line draw to 'constellations' (4.8s).
                """.trimIndent(),
            ),
            ScenePrompt(
                sceneNumber = 6,
                title = "Your Small World Awaits",
                timeRange = "0:38 - 0:45",
                transitionIn = "Constellation star points converge gracefully back into the hero miniature planetoid.",
                placement = "Hero planet settles at x=540px, y=620px (340px diameter); title 'PETIT PLANET' at y=980px; soft pill CTA 'EXPLORE THE CLUSTER' at y=1140px. Bottom 22% reserved.",
                motionBeats = listOf(
                    "0.0s-2.0s: Stars pull inward into a polished hero miniature planetoid glowing with warm #F9D689 rim light.",
                    "2.0s-3.8s: 'PETIT PLANET' title rises 24px with spring fade-in and subtle letter-spacing settle.",
                    "3.8s-5.4s: Rounded pill CTA 'CLAIM YOUR COSMOS' appears with gentle #7CE8D8 border shimmer.",
                    "5.4s-7.0s: Peaceful looping orbital drift holding cleanly for end-card readability.",
                ),
                negativeConstraints = listOf(
                    "Do not place CTA button inside the bottom 22% caption zone.",
                    "No sudden black cut at 45s; allow 0.5s gentle ambient star fade.",
                ),
                captionSync = "Final voiceover lands cleanly at 5.2s leaving 1.8s breathing room on the hero lockup.",
                fullAnimationPrompt = """
                    Create Scene 6 (0:38-0:45, 9:16 vertical) as the closing hero end-card.
                    Transition In: Scene 5's constellation stars swirl inward to reform the glowing hero Petit Planet.
                    Framing: Hero planet centered in the upper half, bold display title 'PETIT PLANET' (#F8FAFC) below it, and subtle pill badge 'CLAIM YOUR COSMOS' (#7CE8D8 outline) underneath. Bottom 22% stays clean for final captions.
                    Second-by-Second Motion:
                    - 0.0s-2.0s: Star convergence reforms the rotating planet with soft golden rim glow.
                    - 2.0s-3.8s: Title lockup glides upward gently with a smooth spring entrance.
                    - 3.8s-5.4s: Pill CTA fades in with a slow diagonal sheen sweep.
                    - 5.4s-7.0s: Calm weightless idle drift with gently twinkling background stars.
                    Negative Constraints: Keep CTA well above the bottom 22% caption band, no jarring abrupt ending.
                    Caption Sync: Voiceover finishes by 5.2s so the final 1.8s breathes cleanly.
                """.trimIndent(),
            ),
        )

        val finalAssembly = FinalAssemblyPrompt(
            title = "Master 45s Stitch & Delivery",
            stitchingNotes = "Stitch Scenes 1-6 into one continuous 45-second timeline sharing a persistent parallax starfield background layer so scene transitions feel like a single uninterrupted camera flight.",
            audioAndCaptionSyncNotes = "Generate warm English narration from the full 6-scene script, sync word-highlighted 2-line captions inside the bottom 22% safe zone (#F8FAFC base / #F9D689 active word), and duck a cozy ambient lo-fi kalimba music bed to ~15-20% volume underneath the voiceover with a smooth 1.0s end fade-out.",
            assemblyPromptNoAudio = """
                [FINAL ASSEMBLY · NO AUDIO MIX · VISUAL-ONLY MASTER 45S]
                Format: 9:16 vertical (1080x1920), 45.0 seconds total.
                Shared Persistent Layer: Keep the #0B1026 -> #182247 starfield and subtle nebula parallax running continuously underneath all scenes so transitions never reset star positions.
                Timeline & Transitions:
                - Scene 1 (0:00-0:07): Smooth overlapping spring transition into Scene 2.
                - Scene 2 (0:07-0:15): Continuous clockwise planet horizon roll into Scene 3.
                - Scene 3 (0:15-0:22): Smooth ease-out camera pull-back bridge into Scene 4.
                - Scene 4 (0:22-0:30): Concentric arrival ripple wipe into Scene 5.
                - Scene 5 (0:30-0:38): Constellation star convergence into Scene 6.
                - Scene 6 (0:38-0:45): Calm weightless idle drift ending with a 0.5s starlight fade.
                Safe Zone: Preserve a completely clean, uncluttered bottom 22% safe zone across the entire 45-second runtime for external captions.
                Strict Output Rules: Visuals ONLY. Do NOT generate any audio, narration voiceover, sound effects, background music, or baked-in text captions/subtitles.
            """.trimIndent(),
            assemblyPromptWithAudio = """
                [FINAL ASSEMBLY · WITH AUDIO MIX · ALL-IN-ONE AI AGENT 45S]
                Format: 9:16 vertical (1080x1920), 45.0 seconds total.
                Shared Persistent Layer: Keep the #0B1026 -> #182247 starfield and subtle nebula parallax running continuously underneath all scenes so transitions never reset star positions.
                Timeline & Transitions:
                - Scene 1 (0:00-0:07): Smooth overlapping spring transition into Scene 2.
                - Scene 2 (0:07-0:15): Continuous clockwise planet horizon roll into Scene 3.
                - Scene 3 (0:15-0:22): Smooth ease-out camera pull-back bridge into Scene 4.
                - Scene 4 (0:22-0:30): Concentric arrival ripple wipe into Scene 5.
                - Scene 5 (0:30-0:38): Constellation star convergence into Scene 6.
                - Scene 6 (0:38-0:45): Calm weightless idle drift with a 0.5s starlight fade.
                Voiceover Narration (English): Generate warm, clear, friendly English narration speaking the full 6-scene storyboard script timed precisely to each scene window (0:00-0:07, 0:07-0:15, 0:15-0:22, 0:22-0:30, 0:30-0:38, 0:38-0:45), finishing by 0:43.2 so the final 1.8s breathes cleanly on the hero end-card.
                Synced Captions: Render centered 2-line word-highlighted captions strictly inside the bottom 22% safe zone using bold rounded sans-serif (#F8FAFC base, #F9D689 active spoken word, soft translucent #0B1026 backdrop) tightly synchronized to the generated voiceover.
                Background Music & Mix: Mix a subtle cozy ambient lo-fi kalimba/synth music bed ducked underneath the narration at ~15-20% volume with gentle soft chime transitions and a smooth 1.0s fade-out at 0:44-0:45.
            """.trimIndent(),
        )

        return Project(
            id = SAMPLE_PROJECT_ID,
            title = "Petit Planet - 45s Cozy Space Explainer",
            topic = "Petit Planet cozy miniature-world space game explainer",
            durationSeconds = 45,
            aspectRatio = "9:16",
            visualStyle = "Space Explainer",
            language = "English",
            modelUsed = GeminiModel.GEMINI_4_HYDROGEN.apiId,
            createdAtMillis = 1_735_689_600_000L,
            isSample = true,
            promptPack = PromptPack(
                projectTitle = "Petit Planet - 45s Cozy Space Explainer",
                designBible = designBible,
                storyboard = storyboard,
                scenePrompts = scenePrompts,
                finalAssembly = finalAssembly,
            ),
            completedStepIds = setOf("design_bible"),
        )
    }
}
