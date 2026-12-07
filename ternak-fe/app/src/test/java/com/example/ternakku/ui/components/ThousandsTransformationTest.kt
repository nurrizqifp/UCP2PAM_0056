package com.example.ternakku.ui.components

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThousandsTransformationTest {

    private val transformation = ThousandsTransformation()

    @Test
    fun filter_formatsDigitsWithDotSeparators() {
        assertEquals("", transformation.filter(AnnotatedString("")).text.text)
        assertEquals("100", transformation.filter(AnnotatedString("100")).text.text)
        assertEquals("1.000", transformation.filter(AnnotatedString("1000")).text.text)
        assertEquals("12.500.000", transformation.filter(AnnotatedString("12500000")).text.text)
        assertEquals("1.234.567.890", transformation.filter(AnnotatedString("1234567890")).text.text)
    }

    @Test
    fun offsetMapping_preservesBoundsAndMonotonicityAcrossLengths() {
        val samples = listOf("", "5", "12", "123", "1000", "12345", "123456", "12500000", "1234567890")
        for (raw in samples) {
            val result = transformation.filter(AnnotatedString(raw))
            val mapping = result.offsetMapping
            val n = raw.length
            val m = result.text.text.length

            assertEquals(0, mapping.originalToTransformed(0))
            assertEquals(n, mapping.transformedToOriginal(m))

            var prevTrans = -1
            for (i in 0..n) {
                val mapped = mapping.originalToTransformed(i)
                assertTrue("Out of bounds for $raw at $i: $mapped", mapped in 0..m)
                assertTrue("Not monotonic for $raw at $i", mapped >= prevTrans)
                prevTrans = mapped
            }
            assertEquals(m, mapping.originalToTransformed(n))

            var prevOrig = -1
            for (j in 0..m) {
                val mapped = mapping.transformedToOriginal(j)
                assertTrue("Out of bounds reverse for $raw at $j: $mapped", mapped in 0..n)
                assertTrue("Reverse not monotonic for $raw at $j", mapped >= prevOrig)
                prevOrig = mapped
            }
            assertEquals(0, mapping.transformedToOriginal(0))
        }
    }
}
