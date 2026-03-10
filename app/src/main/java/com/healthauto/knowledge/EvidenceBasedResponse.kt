package com.healthauto.knowledge

/**
 * EvidenceBasedResponse
 *
 * A structured model ensuring every AI response cites its source.
 * This shifts the AI from open-ended generation to grounded,
 * evidence-based health communication.
 */
data class EvidenceBasedResponse(
    val answer: String,
    val source: String,        // e.g. "WHO Hypertension Guidelines 2023"
    val sourceUrl: String = "",
    val disclaimer: String = "This information is for educational purposes only and is not a substitute for professional medical advice."
)

/**
 * MedicalGuideline
 *
 * A single curated fact or guideline from a trusted medical source.
 * Used by [MedicalKnowledgeBase] for keyword-based retrieval.
 */
data class MedicalGuideline(
    val id: String,
    val source: String,        // CDC, WHO, etc.
    val topic: String,         // e.g. "hypertension", "diabetes"
    val keywords: List<String>,
    val content: String
)
