package com.soumit.lavishly.data.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun normalize_stripsLeadingPrefixAndWhitespace() {
        assertEquals("1.2.3", VersionComparator.normalize("  v1.2.3 "))
        assertEquals("2.0", VersionComparator.normalize("V2.0"))
        assertEquals("1.0", VersionComparator.normalize("1.0"))
    }

    @Test
    fun isRemoteNewer_detectsHigherSemanticVersions() {
        assertTrue(VersionComparator.isRemoteNewer("v1.1", "1.0"))
        assertTrue(VersionComparator.isRemoteNewer("1.0.1", "1.0"))
        assertTrue(VersionComparator.isRemoteNewer("2.0.0", "1.9.99"))
    }

    @Test
    fun isRemoteNewer_returnsFalseForEqualOrOlderVersions() {
        assertFalse(VersionComparator.isRemoteNewer("v1.0", "1.0"))
        assertFalse(VersionComparator.isRemoteNewer("1.0.0", "1.0"))
        assertFalse(VersionComparator.isRemoteNewer("0.9.5", "1.0"))
        assertFalse(VersionComparator.isRemoteNewer("1.2.0", "1.2.1"))
    }
}
