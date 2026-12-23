package com.adhkar.tools.importer

/**
 * Proposal table: OpenDua collection slug -> app window / situational
 * category. Every decision here is a *proposal for review*; nothing is
 * bundled into the app until the user (and, where flagged, a scholar)
 * approves the generated report.
 *
 * Slugs are the OpenDua downloads-page collection identifiers, which are
 * also the prefix of each entry slug (e.g. "when-you-wake-up-1").
 */
sealed interface Mapping {
    /** Enters a timeline window (see WindowMapping.timelineWindowIds). */
    data class ToWindow(val windowId: String, val category: String) : Mapping

    /** Situational/seasonal set, reachable via the floating button. */
    data class Situational(val category: String) : Mapping

    /** Needs an entry-level split before it can enter the timeline. */
    data class Ambiguous(val note: String) : Mapping

    /** Instruction/narration content: virtue-note material, not a dua. */
    data class Held(val note: String) : Mapping

    /** Slug present in the catalogue but absent from this table. */
    data class Unknown(val note: String) : Mapping
}

object WindowMapping {

    val timelineWindowIds = setOf(
        "waking",
        "night_last_third",
        "fajr_morning",
        "duha_daywork",
        "dhuhr_meals",
        "asr_evening",
        "maghrib_home",
        "isha_sleep",
    )

    private val ambiguousMorningEvening = Mapping.Ambiguous(
        "24 entries cover BOTH morning and evening adhkar. An entry-level " +
            "split (scholar review) is required before these enter the timeline. " +
            "Candidate targets: morning items -> fajr_morning, evening items -> asr_evening.",
    )

    private val heldVirtue = Mapping.Held(
        "Narration/instruction entries (virtue context for \"Why say this?\"). " +
            "Held for manual extraction; not standalone duas.",
    )

    val mapping: Map<String, Mapping> = linkedMapOf(
        // ---- Timeline windows -------------------------------------------------
        "when-you-wake-up" to Mapping.ToWindow("waking", "WAKING"),
        "when-leaving-the-home" to Mapping.ToWindow("duha_daywork", "LEAVING_HOME"),
        "before-eating" to Mapping.ToWindow("dhuhr_meals", "BEFORE_EATING"),
        "after-eating" to Mapping.ToWindow("dhuhr_meals", "AFTER_EATING"),
        "when-entering-the-home" to Mapping.ToWindow("maghrib_home", "ENTERING_HOME"),
        "seek-allahs-protection-for-children" to Mapping.ToWindow("maghrib_home", "CHILDREN"),
        "before-sleeping" to Mapping.ToWindow("isha_sleep", "SLEEP"),
        "if-you-stir-in-the-night" to Mapping.ToWindow("isha_sleep", "NIGHT"),
        "if-you-are-afraid-to-go-to-sleep-or-feel-lonely-and-depressed" to
            Mapping.ToWindow("isha_sleep", "SLEEP"),
        "if-you-have-a-bad-dream-or-nightmare" to Mapping.ToWindow("isha_sleep", "NIGHT"),
        "qunut-in-the-witr-prayer" to Mapping.ToWindow("isha_sleep", "WITR"),
        "immediately-following-the-witr-prayer" to Mapping.ToWindow("isha_sleep", "WITR"),
        "repentance-and-seeking-forgiveness" to Mapping.ToWindow("night_last_third", "ISTIGHFAR"),
        // ---- Ambiguous --------------------------------------------------------
        "morning-and-evening" to ambiguousMorningEvening,
        // ---- Situational: purification and dress -------------------------------
        "when-getting-dressed" to Mapping.Situational("PURIFICATION_DRESS"),
        "when-putting-on-new-clothes" to Mapping.Situational("PURIFICATION_DRESS"),
        "when-undressing" to Mapping.Situational("PURIFICATION_DRESS"),
        "entering-the-restroom" to Mapping.Situational("PURIFICATION_DRESS"),
        "leaving-the-restroom" to Mapping.Situational("PURIFICATION_DRESS"),
        "before-performing-ablution" to Mapping.Situational("PURIFICATION_DRESS"),
        "completing-ablution" to Mapping.Situational("PURIFICATION_DRESS"),
        // ---- Situational: salah flow -------------------------------------------
        "going-to-the-mosque" to Mapping.Situational("SALAH_FLOW"),
        "entering-the-mosque" to Mapping.Situational("SALAH_FLOW"),
        "leaving-the-mosque" to Mapping.Situational("SALAH_FLOW"),
        "hearing-the-athan-call-to-prayer" to Mapping.Situational("SALAH_FLOW"),
        "beginning-of-the-prayer" to Mapping.Situational("SALAH_FLOW"),
        "during-ruki-bowing-in-prayer" to Mapping.Situational("SALAH_FLOW"),
        "rising-from-the-ruki" to Mapping.Situational("SALAH_FLOW"),
        "during-sujood" to Mapping.Situational("SALAH_FLOW"),
        "sitting-between-two-prostrations" to Mapping.Situational("SALAH_FLOW"),
        "prostrating-due-to-recitation-of-the-quran" to Mapping.Situational("SALAH_FLOW"),
        "at-tashahhud-sitting-in-prayer" to Mapping.Situational("SALAH_FLOW"),
        "recite-blessings-on-the-prophet-after-the-tashahhud" to Mapping.Situational("SALAWAT"),
        "after-the-final-tash-ahhud-and-before-ending-the-prayer" to
            Mapping.Situational("SALAH_FLOW"),
        "after-completing-the-prayer" to Mapping.Situational("SALAH_FLOW"),
        "distractions-of-satan-during-the-prayer-and-recitation-of-the-quran" to
            Mapping.Situational("SALAH_FLOW"),
        // ---- Situational: decisions ----------------------------------------------
        "istikharah-seeking-allahs-counsel" to Mapping.Situational("DECISIONS"),
        // ---- Situational: anxiety and hardship ----------------------------------
        "times-of-worry-and-grief" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "anguish" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "when-you-meet-an-adversary-or-a-powerful-ruler" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "oppression-of-rulers" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "an-enemy" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "if-you-fear-people-may-harm-you" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "if-you-are-stricken-by-doubt-in-your-faith" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "settling-of-a-debt" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "when-you-find-something-becoming-difficult-for-you" to
            Mapping.Situational("ANXIETY_HARDSHIP"),
        "if-you-commit-a-sin" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "devil-and-his-promptings" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "when-something-you-dislike-happens-or-for-when-you-fail-to-achieve" to
            Mapping.Situational("ANXIETY_HARDSHIP"),
        "anger" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "allahs-protection-from-the-false-messiah" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "fear-of-shirk" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "evil-portent" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "when-you-feel-frightened" to Mapping.Situational("ANXIETY_HARDSHIP"),
        "foil-the-devils-plots" to Mapping.Situational("ANXIETY_HARDSHIP"),
        // ---- Situational: illness --------------------------------------------------
        "visiting-the-sick" to Mapping.Situational("ILLNESS_HARDSHIP"),
        "terminally-ill" to Mapping.Situational("ILLNESS_HARDSHIP"),
        "what-to-encourage-the-dying-person-to-say" to Mapping.Situational("ILLNESS_HARDSHIP"),
        "when-you-feel-a-pain-in-your-body" to Mapping.Situational("ILLNESS_HARDSHIP"),
        // ---- Situational: death and bereavement -------------------------------------
        "when-tragedy-strikes" to Mapping.Situational("DEATH_BEREAVEMENT"),
        "closing-the-eyes-of-the-dead" to Mapping.Situational("DEATH_BEREAVEMENT"),
        "dead-in-the-funeral-prayer" to Mapping.Situational("DEATH_BEREAVEMENT"),
        "a-child-in-the-funeral-prayer" to Mapping.Situational("DEATH_BEREAVEMENT"),
        "bereaved" to Mapping.Situational("DEATH_BEREAVEMENT"),
        "when-placing-the-dead-in-his-grave" to Mapping.Situational("DEATH_BEREAVEMENT"),
        "after-burying-the-dead" to Mapping.Situational("DEATH_BEREAVEMENT"),
        "visiting-the-graves" to Mapping.Situational("DEATH_BEREAVEMENT"),
        // ---- Situational: weather and nature ----------------------------------------
        "when-the-wind-blows" to Mapping.Situational("WEATHER_NATURE"),
        "when-it-thunders" to Mapping.Situational("WEATHER_NATURE"),
        "rain" to Mapping.Situational("WEATHER_NATURE"),
        "when-it-rains" to Mapping.Situational("WEATHER_NATURE"),
        "after-it-rains" to Mapping.Situational("WEATHER_NATURE"),
        "withholding-of-the-rain" to Mapping.Situational("WEATHER_NATURE"),
        "sighting-the-new-moon" to Mapping.Situational("WEATHER_NATURE"),
        // ---- Situational: Ramadan and fasting ------------------------------------------
        "breaking-the-fast" to Mapping.Situational("RAMADAN_FASTING"),
        "a-family-who-invites-you-to-break-your-fast-with-them" to
            Mapping.Situational("RAMADAN_FASTING"),
        "someone-who-offers-you-food-when-you-are-fasting-which-you-decline" to
            Mapping.Situational("RAMADAN_FASTING"),
        "when-you-are-fasting-and-someone-is-rude-to-you" to
            Mapping.Situational("RAMADAN_FASTING"),
        // ---- Situational: hospitality -----------------------------------------------
        "a-dinner-guests-invocation-for-his-host" to Mapping.Situational("HOSPITALITY"),
        "someone-who-gives-you-drink-or-offers-it-to-you" to Mapping.Situational("HOSPITALITY"),
        // ---- Situational: everyday ---------------------------------------------------
        "when-you-see-the-first-dates-of-the-season" to Mapping.Situational("EVERYDAY"),
        "sneezing" to Mapping.Situational("EVERYDAY"),
        "disbeliever-if-he-sneezes-and-praises-allah" to Mapping.Situational("EVERYDAY"),
        "if-something-happens-to-please-you-or-to-displease-you" to Mapping.Situational("EVERYDAY"),
        "when-surprised-or-startled" to Mapping.Situational("EVERYDAY"),
        "when-something-that-pleases-you-happens" to Mapping.Situational("EVERYDAY"),
        "hearing-the-cocks-crow-or-the-bray-of-a-donkey" to Mapping.Situational("EVERYDAY"),
        "hearing-a-dog-barking-in-the-night" to Mapping.Situational("EVERYDAY"),
        // ---- Situational: social ------------------------------------------------------
        "someone-who-has-put-on-new-clothes" to Mapping.Situational("SOCIAL"),
        "if-you-see-someone-afflicted-by-misfortune" to Mapping.Situational("SOCIAL"),
        "while-sitting-in-an-assembly" to Mapping.Situational("SOCIAL"),
        "expiation-of-assembly-kaffaratul-majlis" to Mapping.Situational("SOCIAL"),
        "someone-who-says-may-allah-forgive-you" to Mapping.Situational("SOCIAL"),
        "someone-who-does-good-to-you" to Mapping.Situational("SOCIAL"),
        "someone-who-tells-you-i-love-you-for-the-sake-of-allah" to Mapping.Situational("SOCIAL"),
        "someone-who-offers-you-a-share-of-his-wealth" to Mapping.Situational("SOCIAL"),
        "receipt-of-the-loan-for-someone-who-lends-you-money" to Mapping.Situational("SOCIAL"),
        "someone-who-tells-you-may-allah-bless-you" to Mapping.Situational("SOCIAL"),
        "reply-to-a-disbeliever-if-he-says-salam-to-you" to Mapping.Situational("SOCIAL"),
        "someone-you-have-spoken-ill-to" to Mapping.Situational("SOCIAL"),
        "how-a-muslim-should-praise-another-muslim" to Mapping.Situational("SOCIAL"),
        "what-a-muslim-should-say-when-he-is-praised" to Mapping.Situational("SOCIAL"),
        "when-you-fear-you-may-afflict-something-with-the-evil-eye" to Mapping.Situational("SOCIAL"),
        // ---- Situational: family life ----------------------------------------------------
        "congratulations-for-new-parents-and-how-they-should-respond" to
            Mapping.Situational("FAMILY_LIFE"),
        "groom" to Mapping.Situational("FAMILY_LIFE"),
        "grooms-supplication-on-the-wedding-night-or-when-buying-an-animal" to
            Mapping.Situational("FAMILY_LIFE"),
        "before-intercourse" to Mapping.Situational("FAMILY_LIFE"),
        // ---- Situational: travel ---------------------------------------------------------
        "riding-in-a-vehicle-or-on-an-animal" to Mapping.Situational("TRAVEL"),
        "traveling" to Mapping.Situational("TRAVEL"),
        "entering-a-town-or-city" to Mapping.Situational("TRAVEL"),
        "entering-a-market" to Mapping.Situational("TRAVEL"),
        "when-your-vehicle-or-mount-begins-to-fail" to Mapping.Situational("TRAVEL"),
        "travelers-invocation-for-the-one-he-leaves-behind" to Mapping.Situational("TRAVEL"),
        "residents-invocations-for-the-traveler" to Mapping.Situational("TRAVEL"),
        "glorifying-and-magnifying-allah-on-the-journey" to Mapping.Situational("TRAVEL"),
        "travelers-invocation-at-dawn" to Mapping.Situational("TRAVEL"),
        "a-layover-stopping-along-the-way-on-the-journey" to Mapping.Situational("TRAVEL"),
        "returning-from-a-journey" to Mapping.Situational("TRAVEL"),
        // ---- Situational: Hajj and Umrah ---------------------------------------------------
        "pilgrims-announcement-of-his-arrival-for-hajj-or-umrah" to Mapping.Situational("HAJJ_UMRAH"),
        "saying-allahu-akbar-when-passing-the-black-stone" to Mapping.Situational("HAJJ_UMRAH"),
        "between-the-yemenite-corner-and-the-black-stone" to Mapping.Situational("HAJJ_UMRAH"),
        "while-standing-at-safa-and-marwah" to Mapping.Situational("HAJJ_UMRAH"),
        "on-the-day-of-arafat" to Mapping.Situational("HAJJ_UMRAH"),
        "at-the-sacred-area-of-muzdalifah" to Mapping.Situational("HAJJ_UMRAH"),
        "saying-allahu-akbar-while-stoning-the-three-pillars-at-mina" to
            Mapping.Situational("HAJJ_UMRAH"),
        "when-slaughtering-or-sacrificing-an-animal" to Mapping.Situational("HAJJ_UMRAH"),
        // ---- Held: virtue context -----------------------------------------------------------
        "excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh" to heldVirtue,
        "excellence-of-remembering-allah" to heldVirtue,
        "how-the-prophet-glorified-allah" to heldVirtue,
        "types-of-goodness-and-good-etiquette-for-community-life" to heldVirtue,
        "spreading-the-greetings-of-salam-peace" to heldVirtue,
        "reward-for-visiting-the-sick" to heldVirtue,
    )

    fun decisionFor(collectionSlug: String?): Mapping =
        mapping[collectionSlug] ?: Mapping.Unknown(
            "Collection slug not in the mapping table. Review before import.",
        )

    /**
     * Essential-mode proposal (beginner-friendly short set). These are
     * *editorial* picks expressed as entry slugs from the dataset; no text
     * is altered. Rule of thumb: the first invocation of each timeline
     * collection (waking, leaving home, before/after eating, entering home,
     * children, before sleeping) plus the single repentance dua. Reviewable
     * and adjustable without touching religious text.
     */
    val essentialSlugs: Set<String> = setOf(
        "when-you-wake-up-1",
        "when-leaving-the-home-1",
        "before-eating-1",
        "after-eating-1",
        "when-entering-the-home",
        "seek-allahs-protection-for-children",
        "before-sleeping-1",
        "repentance-and-seeking-forgiveness-3",
    )

    fun isEssentialProposal(entrySlug: String): Boolean = entrySlug in essentialSlugs
}
