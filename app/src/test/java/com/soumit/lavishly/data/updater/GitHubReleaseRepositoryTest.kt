package com.soumit.lavishly.data.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GitHubReleaseRepositoryTest {

    private val sampleHash = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"

    @Test
    fun extractSha256FromDigest_parsesValidGitHubDigest() {
        val result = GitHubReleaseRepository.extractSha256FromDigest(
            "sha256:${sampleHash.uppercase()}"
        )
        assertEquals(sampleHash, result)
    }

    @Test
    fun extractSha256FromDigest_rejectsMalformedDigests() {
        assertNull(GitHubReleaseRepository.extractSha256FromDigest(""))
        assertNull(GitHubReleaseRepository.extractSha256FromDigest("sha256:short"))
        assertNull(GitHubReleaseRepository.extractSha256FromDigest("sha256:" + "z".repeat(64)))
    }

    @Test
    fun extractSha256FromChangelog_findsChecksumInReleaseNotes() {
        val notes = """
            ## What's New
            - Security improvements
            SHA-256: $sampleHash
        """.trimIndent()
        assertEquals(sampleHash, GitHubReleaseRepository.extractSha256FromChangelog(notes))
    }

    @Test
    fun extractSha256FromChangelog_returnsNullWhenMissing() {
        assertNull(GitHubReleaseRepository.extractSha256FromChangelog("Bug fixes only"))
    }
}
