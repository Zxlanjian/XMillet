package io.github.univers629.millet.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TxTest {

    @Test
    fun plainStringIsNotEncoded() {
        assertFalse(Tx.isEncoded("com.example"))
        assertFalse(Tx.isEncoded(""))
        assertFalse(Tx.isEncoded(null))
        assertNull(Tx.parse("plain"))
    }

    @Test
    fun roundTripsNameAndArgs() {
        val ref = Tx.parse(Tx.of("diag_title", "com.example", 42))!!
        assertEquals("diag_title", ref.name)
        assertFalse(ref.plural)
        assertEquals(listOf("com.example", "42"), ref.args)
    }

    @Test
    fun roundTripsPlural() {
        val ref = Tx.parse(Tx.plural("stats_apps", 3, "x"))!!
        assertTrue(ref.plural)
        assertEquals(3, ref.count)
        assertEquals(listOf("x"), ref.args)
    }

    @Test
    fun nestedArgStaysSingleArgument() {
        val inner = Tx.of("gate_reason_label", "a", "b")
        val ref = Tx.parse(Tx.of("outer", inner, "tail"))!!
        assertEquals(2, ref.args.size)
        assertEquals(inner, ref.args[0])
        assertEquals("tail", ref.args[1])
        assertEquals(listOf("a", "b"), Tx.parse(ref.args[0])!!.args)
    }

    @Test
    fun multiLevelNestedArgsRoundTrip() {
        val leaf = Tx.of("leaf", "x", "y")
        val mid = Tx.of("mid", leaf, "z")
        val outer = Tx.parse(Tx.of("outer", mid, "tail"))!!
        assertEquals(listOf(mid, "tail"), outer.args)
        val parsedMid = Tx.parse(outer.args[0])!!
        assertEquals(listOf(leaf, "z"), parsedMid.args)
        assertEquals(listOf("x", "y"), Tx.parse(parsedMid.args[0])!!.args)
    }

    @Test
    fun survivesPipeSanitizingCodecs() {
        val encoded = Tx.of("k", "v")
        val sanitized = encoded.replace('|', '/').replace('\n', ' ').trim()
        assertEquals(encoded, sanitized)
    }
}
