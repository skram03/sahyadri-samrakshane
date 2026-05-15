package com.sahyadri.samrakshane.services

import android.graphics.BitmapFactory
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.sahyadri.samrakshane.domain.model.AiAnalysisResult
import com.sahyadri.samrakshane.domain.model.AlertSeverity
import com.sahyadri.samrakshane.domain.model.AlertType
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * AI-powered image analysis using ML Kit on-device image labeling.
 * No network required – fully offline capable.
 */
@Singleton
class AiAnalysisService @Inject constructor() {

    private val labeler = ImageLabeling.getClient(
        ImageLabelerOptions.Builder().setConfidenceThreshold(0.5f).build()
    )

    // Maps ML Kit labels to our AlertTypes
    private val fireKeywords = setOf("fire", "flame", "smoke", "wildfire", "burning", "blaze", "heat")
    private val landslideKeywords = setOf("landslide", "mud", "debris", "rockslide", "erosion", "collapse", "soil")
    private val treeKeywords = setOf("tree", "wood", "lumber", "stump", "logging", "chainsaw", "deforestation")
    private val wildlifeKeywords = setOf("animal", "wildlife", "elephant", "tiger", "leopard", "deer", "monkey", "snake", "bird")

    suspend fun analyzeImage(imagePath: String): AiAnalysisResult {
        return try {
            val bitmap = BitmapFactory.decodeFile(imagePath)
                ?: return buildFallbackResult()

            val image = InputImage.fromBitmap(bitmap, 0)
            val labels = detectLabels(image)

            Timber.d("ML Kit labels: $labels")

            val detectedType = detectAlertType(labels)
            val confidence = labels.maxOfOrNull { it.second } ?: 0f
            val severity = predictSeverity(detectedType, confidence)

            AiAnalysisResult(
                detectedType = detectedType,
                confidence = confidence,
                summary = generateSummary(detectedType, labels.map { it.first }),
                recommendation = generateRecommendation(detectedType, severity),
                severity = severity
            )
        } catch (e: Exception) {
            Timber.e(e, "AI analysis failed")
            buildFallbackResult()
        }
    }

    private suspend fun detectLabels(image: InputImage): List<Pair<String, Float>> =
        suspendCancellableCoroutine { cont ->
            labeler.process(image)
                .addOnSuccessListener { labels ->
                    cont.resume(labels.map { it.text.lowercase() to it.confidence })
                }
                .addOnFailureListener { e ->
                    Timber.e(e, "ML Kit labeling failed")
                    cont.resume(emptyList())
                }
        }

    private fun detectAlertType(labels: List<Pair<String, Float>>): AlertType? {
        val labelTexts = labels.map { it.first }.toSet()

        return when {
            labelTexts.any { it in fireKeywords } -> AlertType.FOREST_FIRE
            labelTexts.any { it in landslideKeywords } -> AlertType.LANDSLIDE
            labelTexts.any { it in wildlifeKeywords } -> AlertType.WILDLIFE_SIGHTING
            labelTexts.any { it in treeKeywords } -> AlertType.ILLEGAL_TREE_CUTTING
            else -> null
        }
    }

    private fun predictSeverity(type: AlertType?, confidence: Float): AlertSeverity {
        if (type == null) return AlertSeverity.LOW
        return when {
            confidence >= 0.85f && type == AlertType.FOREST_FIRE -> AlertSeverity.HIGH
            confidence >= 0.75f && type == AlertType.LANDSLIDE -> AlertSeverity.HIGH
            confidence >= 0.70f -> AlertSeverity.MEDIUM
            else -> AlertSeverity.LOW
        }
    }

    private fun generateSummary(type: AlertType?, labels: List<String>): String {
        val topLabels = labels.take(3).joinToString(", ")
        return when (type) {
            AlertType.FOREST_FIRE ->
                "Possible forest fire detected with visible smoke or flames near dense vegetation area. Detected features: $topLabels."
            AlertType.LANDSLIDE ->
                "Potential landslide or debris flow identified. Ground instability indicators observed: $topLabels."
            AlertType.ILLEGAL_TREE_CUTTING ->
                "Suspected illegal tree cutting or logging activity detected. Observed features: $topLabels."
            AlertType.WILDLIFE_SIGHTING ->
                "Wildlife sighting recorded in the area. Identified features: $topLabels."
            null ->
                "Environmental incident captured. Image analysis detected: $topLabels. Manual review recommended."
        }
    }

    private fun generateRecommendation(type: AlertType?, severity: AlertSeverity): String {
        return when (type) {
            AlertType.FOREST_FIRE -> when (severity) {
                AlertSeverity.HIGH -> "⚠️ URGENT: Evacuate the area immediately. Contact the Forest Fire Department (1926) and local fire brigade. Do not attempt to fight the fire alone."
                AlertSeverity.MEDIUM -> "Stay upwind and maintain a safe distance. Alert local authorities and Forest Department immediately."
                AlertSeverity.LOW -> "Monitor the situation and report to the nearest Forest Range Officer."
            }
            AlertType.LANDSLIDE -> when (severity) {
                AlertSeverity.HIGH -> "⚠️ URGENT: Evacuate the slope area immediately. Avoid drainage channels and river banks. Contact NDRF: 011-24363260."
                AlertSeverity.MEDIUM -> "Stay away from the affected zone. Alert local authorities and road department."
                AlertSeverity.LOW -> "Exercise caution and monitor the slope. Report to the District Collector's office."
            }
            AlertType.ILLEGAL_TREE_CUTTING ->
                "Document as much evidence as possible and report to the Forest Department. Contact forest helpline: 1800-425-4425."
            AlertType.WILDLIFE_SIGHTING ->
                "Maintain a safe distance from the animal. Do not provoke or feed wildlife. Report to the Wildlife Warden's office."
            null ->
                "Submit your report and await verification from environmental authorities."
        }
    }

    private fun buildFallbackResult() = AiAnalysisResult(
        detectedType = null,
        confidence = 0f,
        summary = "Environmental incident recorded. Awaiting manual verification by authorities.",
        recommendation = "Submit your report and stay safe. Authorities will review and respond shortly.",
        severity = AlertSeverity.MEDIUM
    )
}
