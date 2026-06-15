package com.example.data

import kotlin.math.abs
import kotlin.math.max

/**
 * Data structures for FeedFlow Personalization Engine
 */

data class UserProfile(
    val userId: String,
    val focusLevel: Float = 0.8f, // 0.0 to 1.0 (controlling strictness of interest filtering)
    val overallPersonalizationScore: Float = 94.0f,
    val totalProcessedCount: Int = 0,
    val biasFactor: Float = 0.1f // overall system boost for matched profiles
)

data class InterestGraph(
    val nodes: Map<String, InterestNode>,
    val edges: Map<String, List<InterestEdge>> // SourceId -> Edges
)

data class InterestNode(
    val interestId: String,
    val name: String,
    val category: String,
    val weight: Float,
    val isSelected: Boolean
)

data class InterestEdge(
    val targetId: String,
    val strength: Float // Relationship index (e.g., 0.0 to 1.0)
)

data class ContentItem(
    val id: String,
    val caption: String,
    val hashtags: List<String>,
    val author: String,
    val category: String,
    val basePopularity: Float = 0.5f,
    val ageHours: Int = 1
)

data class ScoredSignal(
    val contentItem: ContentItem,
    val finalScore: Float, // 0.0 to 100.0
    val exactMatchScore: Float,
    val graphBoostScore: Float,
    val popularityWeight: Float,
    val agePenalty: Float,
    val decision: String // "PRIORITIZE" | "REINFORCE" | "PASS" | "MUTED"
)

object PersonalizationEngine {

    /**
     * Build an Interest Graph dynamically based on category intersection and active selections.
     */
    fun buildInterestGraph(interests: List<Interest>): InterestGraph {
        val nodes = interests.associate { it.id to InterestNode(it.id, it.name, it.category, it.weight, it.isSelected) }
        val edges = mutableMapOf<String, List<InterestEdge>>()

        // Build adjacency vectors. Nodes in the same category have an organic semantic edge strength.
        for (source in interests) {
            val sourceEdges = mutableListOf<InterestEdge>()
            for (target in interests) {
                if (source.id != target.id) {
                    var strength = 0.0f
                    // If same category, assign organic 0.5 semantic boost
                    if (source.category.equals(target.category, ignoreCase = true)) {
                        strength += 0.5f
                    }
                    if (source.name.split(" ").any { w -> target.name.contains(w, ignoreCase = true) }) {
                        strength += 0.3f
                    }

                    if (strength > 0f) {
                        sourceEdges.add(InterestEdge(target.id, strength.coerceAtMost(1.0f)))
                    }
                }
            }
            edges[source.id] = sourceEdges
        }

        return InterestGraph(nodes, edges)
    }

    /**
     * Compute recommendation alignment for a content post.
     * Score = (ExactMatch * Weight) + (GraphBoost * SecondaryWeight) - AgePenalty + BasePopularity
     */
    fun calculateAlignmentScore(
        item: ContentItem,
        profile: UserProfile,
        graph: InterestGraph
    ): ScoredSignal {
        var exactMatchScore = 0.0f
        var graphBoostScore = 0.0f
        
        // Find if user-selected interests directly align with content tags or caption
        val activeNodes = graph.nodes.values.filter { it.isSelected }
        
        for (node in activeNodes) {
            var nodeMatches = false
            // Direct tag matches
            if (item.category.equals(node.category, ignoreCase = true) || 
                item.caption.contains(node.name, ignoreCase = true) || 
                item.hashtags.any { h -> node.name.contains(h, ignoreCase = true) || h.contains(node.interestId, ignoreCase = true) }) {
                nodeMatches = true
            }

            if (nodeMatches) {
                // Exact weight is directly proportionate to user's assigned weight config slider
                exactMatchScore += (node.weight * 50.0f)
            } else {
                // Check if graph edges connect this node with any of the content categories
                val edgesFromNode = graph.edges[node.interestId] ?: emptyList()
                val edgeToMatchCategory = edgesFromNode.find { edge ->
                    val targetNode = graph.nodes[edge.targetId]
                    targetNode != null && (item.category.equals(targetNode.category, ignoreCase = true) || item.caption.contains(targetNode.name, ignoreCase = true))
                }
                if (edgeToMatchCategory != null) {
                    // Indirect recommendation boost!
                    graphBoostScore += (node.weight * edgeToMatchCategory.strength * 20.0f)
                }
            }
        }

        // Cap individual score components
        exactMatchScore = exactMatchScore.coerceAtMost(60.0f)
        graphBoostScore = graphBoostScore.coerceAtMost(25.0f)

        // Popularity element
        val popularityWeight = item.basePopularity * 15.0f

        // Exponential decay algorithm for age penalty (freshness keeps feeds interactive)
        val agePenalty = (item.ageHours * 0.4f).coerceAtMost(10.0f)

        // Final score calculation
        var finalScore = exactMatchScore + graphBoostScore + popularityWeight - agePenalty + (profile.biasFactor * 10f)
        finalScore = finalScore.coerceIn(5.0f, 99.8f)

        // Rule-based decision generation
        val focusThreshold = (1.0f - profile.focusLevel) * 40.0f + 15.0f // e.g., if focus is 0.8, threshold is 23.0f below which it gets filtered
        val decision = when {
            finalScore >= 75.0f -> "PRIORITIZE"
            finalScore >= focusThreshold -> "REINFORCE"
            finalScore >= focusThreshold - 10.0f -> "PASS"
            else -> "MUTED"
        }

        return ScoredSignal(
            contentItem = item,
            finalScore = finalScore,
            exactMatchScore = exactMatchScore,
            graphBoostScore = graphBoostScore,
            popularityWeight = popularityWeight,
            agePenalty = agePenalty,
            decision = decision
        )
    }

    /**
     * Generate content items dynamically representing real-time system ingestion.
     */
    fun getSimulatedInflow(): List<ContentItem> {
        return listOf(
            ContentItem(
                id = "post_1",
                caption = "Artificial Intelligence is transforming code synthesis globally. Large model inference speedups are now 4x faster.",
                hashtags = listOf("AI", "GenerativeModel", "Coding"),
                author = "@lex_dev",
                category = "Tech",
                basePopularity = 0.85f,
                ageHours = 2
            ),
            ContentItem(
                id = "post_2",
                caption = "Ten tips to kickstart your career in FinTech and startup venture funding.",
                hashtags = listOf("FinTech", "Startups", "VCCapital"),
                author = "@venture_capitalist",
                category = "Business",
                basePopularity = 0.65f,
                ageHours = 4
            ),
            ContentItem(
                id = "post_3",
                caption = "The new SpaceX orbital trajectory calculations look stellar. Launch planned next Wednesday.",
                hashtags = listOf("SpaceTech", "Aerospace", "SpaceX"),
                author = "@martian_engineer",
                category = "Science",
                basePopularity = 0.90f,
                ageHours = 1
            ),
            ContentItem(
                id = "post_4",
                caption = "Just had the most amazing cinnamon latte and chocolate muffin at this small street cafe!",
                hashtags = listOf("latte", "brunch", "aestheticCafe"),
                author = "@lucy_bakes",
                category = "Food",
                basePopularity = 0.40f,
                ageHours = 6
            ),
            ContentItem(
                id = "post_5",
                caption = "Check out this minimalist dashboard for tracking daily wellness and hydration.",
                hashtags = listOf("minimalist_design", "WellTech", "UI"),
                author = "@bento_designer",
                category = "Design",
                basePopularity = 0.75f,
                ageHours = 3
            ),
            ContentItem(
                id = "post_6",
                caption = "Why modern web layout systems are dropping flexbox for clean, robust CSS bento grids.",
                hashtags = listOf("CSSLayout", "BentoGrid", "Frontend"),
                author = "@bento_coder",
                category = "Tech",
                basePopularity = 0.55f,
                ageHours = 5
            ),
            ContentItem(
                id = "post_7",
                caption = "Extremely funny compilation of failure clips during extreme skateboard tricks. Hilarious!",
                hashtags = listOf("SkateboardFail", "ViralLaughs", "Humor"),
                author = "@shredder_memes",
                category = "Social",
                basePopularity = 0.98f,
                ageHours = 1
            ),
            ContentItem(
                id = "post_8",
                caption = "How to optimize SQLite query pipelines for local Room database indexing schemas.",
                hashtags = listOf("RoomDB", "AndroidDev", "Storage"),
                author = "@kotlin_connoisseur",
                category = "Tech",
                basePopularity = 0.70f,
                ageHours = 8
            )
        )
    }
}
