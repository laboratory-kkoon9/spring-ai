package com.laboratorykkoon9.springai.rac

import org.springframework.ai.transformer.splitter.TextSplitter
import kotlin.math.min

class LengthTextSplitter(chunkSize: Int, chunkOverlap: Int) : TextSplitter() {
    private val chunkSize: Int
    private val chunkOverlap: Int

    init {
        require(chunkSize > 0) { "chunkSize must be positive." }
        require(!(chunkOverlap < 0 || chunkOverlap >= chunkSize)) { "chunkOverlap must be >= 0 and < chunkSize." }
        this.chunkSize = chunkSize
        this.chunkOverlap = chunkOverlap
    }

    override fun splitText(text: String): List<String> {
        if (text.isBlank()) return emptyList()

        if (text.length <= chunkOverlap) return listOf(text)

        return buildList {
            var position = 0
            while (position < text.length) {
                val end = (position + chunkSize).coerceAtMost(text.length)
                add(text.substring(position, end))
                val nextPosition = end - chunkOverlap
                if (nextPosition <= position) break
                position = nextPosition
            }
        }
    }
}
