package com.example.domain

enum class EvidenceLabel(val text: String) {
    SUPPORTED("Evidence-supported behavior strategy"),
    INDIVIDUAL("Possible individual experience"),
    NOT_ESTABLISHED("Not scientifically established")
}

data class ScienceTimelineEntry(
    val dayRange: String,
    val minDay: Int,
    val focusArea: String,
    val possibleProgress: String,
    val evidenceStatus: String,
    val explanation: String,
    val label: EvidenceLabel,
    val actionTip: String
)

data class ScienceReference(
    val source: String,
    val title: String,
    val summary: String
)

object ScienceContent {

    const val DISCLAIMER =
        "Sexual abstinence does not produce guaranteed biological benefits. Masturbation is generally considered a normal sexual behavior. This tracker is a personal commitment tool, not a medical treatment or diagnostic tool."

    const val MYTH_VS_FACT_SUMMARY =
        "Avoid absolute timelines like 'testosterone permanently spikes on day 7' or 'brain/dopamine resets in 30 or 90 days.' Habit change is gradual, contextual, and deeply individual."

    val timeline: List<ScienceTimelineEntry> = listOf(
        ScienceTimelineEntry(
            dayRange = "DAY 1",
            minDay = 1,
            focusArea = "Commitment and self-awareness",
            possibleProgress = "Establishing a clear personal goal and identifying behavioral triggers.",
            evidenceStatus = "Goal setting and self-monitoring are established behavior-change techniques.",
            explanation = "Defining specifically what you want to change (e.g., reducing unwanted pornography use rather than vague restriction) and writing down cues increases self-awareness right away.",
            label = EvidenceLabel.SUPPORTED,
            actionTip = "Write down your specific commitment and top 2 environments where urges usually start."
        ),
        ScienceTimelineEntry(
            dayRange = "DAY 2–3",
            minDay = 2,
            focusArea = "Recognizing triggers",
            possibleProgress = "Beginning to identify situations, emotions, and environments associated with unwanted habits.",
            evidenceStatus = "Self-monitoring can help identify behavioral patterns.",
            explanation = "Tracking boredom, stress, late-night phone use, or fatigue helps reveal patterns so you can change the cue before the urge escalates.",
            label = EvidenceLabel.SUPPORTED,
            actionTip = "When an urge appears, pause for 60 seconds and name the emotion (bored, stressed, tired, lonely)."
        ),
        ScienceTimelineEntry(
            dayRange = "DAY 4–7",
            minDay = 4,
            focusArea = "Building alternative routines",
            possibleProgress = "Practicing alternative activities when urges or habitual cues occur.",
            evidenceStatus = "Habit substitution and implementation intentions are recognized behavior-change strategies.",
            explanation = "If-then plans ('If I feel restless scrolling in bed, then I plug my phone across the room and read') outperform pure willpower. Claims that testosterone permanently rises at day 7 are not supported by strong clinical evidence.",
            label = EvidenceLabel.SUPPORTED,
            actionTip = "Keep one 5-minute physical or Korean flashcard reset ready for high-risk hours."
        ),
        ScienceTimelineEntry(
            dayRange = "DAY 8–14",
            minDay = 8,
            focusArea = "Consistency",
            possibleProgress = "More opportunities to practice self-regulation and maintain a chosen commitment.",
            evidenceStatus = "Individual experiences vary. There is no scientifically established universal transformation at day 14.",
            explanation = "Some people notice clearer time boundaries or less guilt; others feel no dramatic shift. Measuring concrete behaviors (sleep time, study hours) keeps expectations grounded.",
            label = EvidenceLabel.INDIVIDUAL,
            actionTip = "Compare your average Korean study minutes and sleep time against week one."
        ),
        ScienceTimelineEntry(
            dayRange = "DAY 15–21",
            minDay = 15,
            focusArea = "Habit development",
            possibleProgress = "Repeating healthier routines and recognizing recurring triggers.",
            evidenceStatus = "Habit formation depends on the person, behavior, and environment. It does not follow a fixed 21-day rule.",
            explanation = "Research by Lally et al. (2010) observed wide variation in habit automaticity—ranging from 18 to 254 days, averaging around 66 days—not a universal 21-day switch.",
            label = EvidenceLabel.NOT_ESTABLISHED,
            actionTip = "Focus on cue-routine consistency rather than waiting for day 21 to feel effortless."
        ),
        ScienceTimelineEntry(
            dayRange = "DAY 22–30",
            minDay = 22,
            focusArea = "Reviewing progress",
            possibleProgress = "Evaluating whether reduced unwanted behavior has created more time, improved focus, or better alignment with personal goals.",
            evidenceStatus = "These outcomes should be measured individually, not assumed.",
            explanation = "A full month gives useful data on what actually helped—like keeping devices outside the bedroom—and whether the goal genuinely supports your mental wellbeing.",
            label = EvidenceLabel.INDIVIDUAL,
            actionTip = "Run a quick review: which single habit prevented the most setbacks this month?"
        ),
        ScienceTimelineEntry(
            dayRange = "DAY 31–60",
            minDay = 31,
            focusArea = "Long-term consistency",
            possibleProgress = "Identifying which strategies are sustainable and which situations still require attention.",
            evidenceStatus = "There is no universal 30- or 60-day brain reset.",
            explanation = "Popular online claims about a fixed 30- or 60-day 'dopamine reset' oversimplify neurobiology. Sustainable change comes from managing stress, sleep, relationships, and digital environment.",
            label = EvidenceLabel.NOT_ESTABLISHED,
            actionTip = "Update your environment for long-term ease instead of relying on strict rules alone."
        ),
        ScienceTimelineEntry(
            dayRange = "DAY 61–90",
            minDay = 61,
            focusArea = "Maintaining behavioral change",
            possibleProgress = "Developing stronger awareness of triggers and more consistent coping strategies.",
            evidenceStatus = "Long-term results vary. Abstinence duration alone does not establish recovery.",
            explanation = "A 90-day streak is a meaningful personal milestone, not a medically validated cure or guaranteed biological transformation. Overall life functioning and distress reduction matter most.",
            label = EvidenceLabel.NOT_ESTABLISHED,
            actionTip = "If compulsive habits ever cause significant distress or loss of control, consider speaking with a qualified clinician."
        ),
        ScienceTimelineEntry(
            dayRange = "DAY 90+",
            minDay = 90,
            focusArea = "Sustainable self-management",
            possibleProgress = "Maintaining personal boundaries, healthy routines, and a balanced relationship with sexuality.",
            evidenceStatus = "Progress should be assessed through wellbeing and personal functioning, not streak length alone.",
            explanation = "The aim is autonomy, mental clarity, and values-aligned living—not obsessing over a streak counter or treating normal sexuality as shameful.",
            label = EvidenceLabel.SUPPORTED,
            actionTip = "Evaluate success by how well your daily life reflects your values and relationships."
        )
    )

    val references: List<ScienceReference> = listOf(
        ScienceReference(
            source = "Lally et al. (2010), European Journal of Social Psychology",
            title = "How are habits formed: Modelling habit formation in the real world",
            summary = "Found habit automaticity varied widely across individuals (18–254 days; median ~66 days), contradicting the popular 21-day myth."
        ),
        ScienceReference(
            source = "Gollwitzer & Sheeran (2006), Advances in Experimental Social Psychology",
            title = "Implementation intentions and goal achievement: A meta-analysis",
            summary = "Meta-analysis of 94 studies showing 'if-then' planning significantly improves follow-through on personal goals."
        ),
        ScienceReference(
            source = "Cleveland Clinic Health Essentials",
            title = "Masturbation: Health facts and common myths",
            summary = "Notes that masturbation is a normal, common sexual behavior and does not cause physical harm; concerns usually arise only when behavior interferes with daily life."
        ),
        ScienceReference(
            source = "NHS (UK National Health Service)",
            title = "Mental wellbeing & behavior change guidance",
            summary = "Recommends self-monitoring, realistic goal setting, sleep routines, physical activity, and seeking professional support when habits feel compulsive or distressing."
        ),
        ScienceReference(
            source = "WHO ICD-11 (Compulsive Sexual Behaviour Disorder notes)",
            title = "Clinical distinction between frequency and distress",
            summary = "Distinguishes high frequency or moral disapproval alone from clinically significant loss of control and functional impairment."
        )
    )
}
