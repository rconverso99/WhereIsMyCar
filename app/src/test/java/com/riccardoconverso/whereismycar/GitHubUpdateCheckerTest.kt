package com.riccardoconverso.whereismycar

import com.riccardoconverso.whereismycar.data.update.GitHubUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdateCheckerTest {

    @Test
    fun `confronto versioni semantiche`() {
        assertTrue(GitHubUpdateChecker.isNewerVersion("v0.2.0", "0.1.0"))
        assertTrue(GitHubUpdateChecker.isNewerVersion("0.10.0", "0.9.9"))
        assertTrue(GitHubUpdateChecker.isNewerVersion("1.0", "0.9.9"))
        assertFalse(GitHubUpdateChecker.isNewerVersion("v0.1.0", "0.1.0"))
        assertFalse(GitHubUpdateChecker.isNewerVersion("v0.1.0", "0.2.0"))
        assertFalse(GitHubUpdateChecker.isNewerVersion("not-a-version", "0.1.0"))
    }

    @Test
    fun `release con apk piu recente`() {
        val json = """
            {
              "tag_name": "v0.2.0",
              "name": "WhereIsMyCar v0.2.0",
              "body": "Aggiornamento automatico",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "WhereIsMyCar-0.2.0.apk",
                  "size": 12345678,
                  "browser_download_url": "https://github.com/rconverso99/WhereIsMyCar/releases/download/v0.2.0/WhereIsMyCar-0.2.0.apk"
                }
              ]
            }
        """.trimIndent()

        val update = GitHubUpdateChecker.parseRelease(json, "0.1.0")

        assertEquals("0.2.0", update?.versionName)
        assertEquals(
            "https://github.com/rconverso99/WhereIsMyCar/releases/download/v0.2.0/WhereIsMyCar-0.2.0.apk",
            update?.downloadUrl
        )
        assertEquals(12345678L, update?.sizeBytes)
        assertEquals("Aggiornamento automatico", update?.releaseNotes)
    }

    @Test
    fun `bozze prerelease e versioni uguali vengono ignorate`() {
        val draft = releaseJson(tag = "v0.2.0", draft = true)
        val prerelease = releaseJson(tag = "v0.2.0", prerelease = true)
        val sameVersion = releaseJson(tag = "v0.1.0")

        assertNull(GitHubUpdateChecker.parseRelease(draft, "0.1.0"))
        assertNull(GitHubUpdateChecker.parseRelease(prerelease, "0.1.0"))
        assertNull(GitHubUpdateChecker.parseRelease(sameVersion, "0.1.0"))
    }

    @Test
    fun `release senza asset apk viene ignorata`() {
        val json = """
            {
              "tag_name": "v0.2.0",
              "draft": false,
              "prerelease": false,
              "assets": []
            }
        """.trimIndent()

        assertNull(GitHubUpdateChecker.parseRelease(json, "0.1.0"))
    }

    private fun releaseJson(
        tag: String,
        draft: Boolean = false,
        prerelease: Boolean = false
    ): String = """
        {
          "tag_name": "$tag",
          "draft": $draft,
          "prerelease": $prerelease,
          "assets": [
            {
              "name": "WhereIsMyCar.apk",
              "size": 1,
              "browser_download_url": "https://example.com/WhereIsMyCar.apk"
            }
          ]
        }
    """.trimIndent()
}
