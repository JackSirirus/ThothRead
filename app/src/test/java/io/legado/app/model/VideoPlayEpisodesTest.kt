package io.legado.app.model

import io.legado.app.data.entities.BookChapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class VideoPlayEpisodesTest {

    private lateinit var videoPlay: VideoPlay

    @Before
    fun setUp() {
        videoPlay = VideoPlay
    }

    private fun chapter(index: Int, title: String = "Chapter $index", isVolume: Boolean = false): BookChapter {
        return BookChapter(
            index = index,
            title = title,
            isVolume = isVolume,
            url = "http://example.com/$index",
            bookUrl = "http://example.com/book"
        )
    }

    //region upEpisodes - empty volumes

    @Test
    fun `upEpisodes with empty volumes sets durVolume to null`() {
        videoPlay.volumes.clear()
        videoPlay.toc = listOf(chapter(0), chapter(1))
        videoPlay.durVolumeIndex = 0

        videoPlay.upEpisodes()

        assertNull(videoPlay.durVolume)
    }

    @Test
    fun `upEpisodes with empty volumes sets episodes to toc`() {
        val toc = listOf(chapter(0), chapter(1), chapter(2))
        videoPlay.volumes.clear()
        videoPlay.toc = toc
        videoPlay.durVolumeIndex = 0

        videoPlay.upEpisodes()

        assertEquals(toc, videoPlay.episodes)
    }

    //endregion

    //region upEpisodes - with volumes

    @Test
    fun `upEpisodes with volumes sets durVolume correctly`() {
        val volume1 = chapter(0, "Vol 1", isVolume = true)
        val volume2 = chapter(3, "Vol 2", isVolume = true)
        videoPlay.volumes.clear()
        videoPlay.volumes.add(volume1)
        videoPlay.volumes.add(volume2)
        videoPlay.durVolumeIndex = 0
        videoPlay.toc = listOf(
            volume1,
            chapter(1),
            chapter(2),
            volume2,
            chapter(4)
        )

        videoPlay.upEpisodes()

        assertEquals(volume1, videoPlay.durVolume)
    }

    @Test
    fun `upEpisodes with volumes sets episodes to subList`() {
        val volume1 = chapter(0, "Vol 1", isVolume = true)
        val volume2 = chapter(3, "Vol 2", isVolume = true)
        videoPlay.volumes.clear()
        videoPlay.volumes.add(volume1)
        videoPlay.volumes.add(volume2)
        videoPlay.durVolumeIndex = 0
        val chapter1 = chapter(1)
        val chapter2 = chapter(2)
        videoPlay.toc = listOf(
            volume1,
            chapter1,
            chapter2,
            volume2,
            chapter(4)
        )

        videoPlay.upEpisodes()

        assertEquals(listOf(chapter1, chapter2), videoPlay.episodes)
    }

    @Test
    fun `upEpisodes with invalid durVolumeIndex resets to 0`() {
        val volume1 = chapter(0, "Vol 1", isVolume = true)
        videoPlay.volumes.clear()
        videoPlay.volumes.add(volume1)
        videoPlay.durVolumeIndex = 5
        videoPlay.toc = listOf(volume1, chapter(1))

        videoPlay.upEpisodes()

        assertEquals(0, videoPlay.durVolumeIndex)
        assertEquals(volume1, videoPlay.durVolume)
    }

    //endregion

    //region upEpisodes - edge cases

    @Test
    fun `upEpisodes with single volume`() {
        val volume = chapter(0, "Vol 1", isVolume = true)
        videoPlay.volumes.clear()
        videoPlay.volumes.add(volume)
        videoPlay.durVolumeIndex = 0
        val chapter1 = chapter(1)
        videoPlay.toc = listOf(volume, chapter1)

        videoPlay.upEpisodes()

        assertEquals(volume, videoPlay.durVolume)
        assertEquals(listOf(chapter1), videoPlay.episodes)
    }

    @Test
    fun `upEpisodes with null toc does nothing`() {
        val volume = chapter(0, "Vol 1", isVolume = true)
        videoPlay.volumes.clear()
        videoPlay.volumes.add(volume)
        videoPlay.durVolumeIndex = 0
        videoPlay.toc = null

        videoPlay.upEpisodes()

        assertNull(videoPlay.toc)
    }

    //endregion
}
