package com.example.manga.core.util

/**
 * Utility functions for string manipulation and normalization.
 */
object StringUtils {
    
    /**
     * Normalizes a manga title for consistent searching and comparison.
     */
    fun normalizeMangaTitle(title: String): String {
        return title
            .lowercase()
            .replace(Regex("[^a-z0-9\\s]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
    
    /**
     * Extracts chapter number from chapter title.
     * Handles formats like "Chapter 123", "Ch. 123", "123", etc.
     */
    fun extractChapterNumber(chapterTitle: String): Float? {
        val patterns = listOf(
            Regex("chapter\\s*(\\d+(?:\\.\\d+)?)", RegexOption.IGNORE_CASE),
            Regex("ch\\.?\\s*(\\d+(?:\\.\\d+)?)", RegexOption.IGNORE_CASE),
            Regex("^(\\d+(?:\\.\\d+)?)"),
            Regex("(\\d+(?:\\.\\d+)?)")
        )
        
        for (pattern in patterns) {
            pattern.find(chapterTitle)?.let { match ->
                return match.groupValues[1].toFloatOrNull()
            }
        }
        
        return null
    }
    
    /**
     * Truncates text to specified length with ellipsis.
     */
    fun truncate(text: String, maxLength: Int): String {
        return if (text.length <= maxLength) {
            text
        } else {
            text.substring(0, maxLength - 3) + "..."
        }
    }
    
    /**
     * Capitalizes the first letter of each word.
     */
    fun toTitleCase(text: String): String {
        return text.split(" ").joinToString(" ") { word ->
            word.lowercase().replaceFirstChar { 
                if (it.isLowerCase()) it.titlecase() else it.toString() 
            }
        }
    }
}
