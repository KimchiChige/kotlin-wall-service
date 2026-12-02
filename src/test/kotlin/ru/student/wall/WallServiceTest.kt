package ru.student.wall

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WallServiceTest {
    @BeforeTest
    fun clearBeforeTest() {
        WallService.clear()
    }

    @Test
    fun addAssignsId() {
        val result = WallService.add(Post(text = "Первый пост"))

        assertEquals(1, result.id)
    }

    @Test
    fun updateExistingPost() {
        val addedPost = WallService.add(Post(text = "Старый текст"))
        val updatedPost = addedPost.copy(text = "Новый текст", likes = LikesInfo(count = 5))

        assertTrue(WallService.update(updatedPost))
        assertEquals(updatedPost, WallService.getById(addedPost.id))
    }

    @Test
    fun updateMissingPost() {
        assertFalse(WallService.update(Post(id = 100, text = "Такого поста нет")))
    }

    @Test
    fun addAssignsUniqueIdsAndDoesNotChangeOriginal() {
        val original = Post(id = 99, text = "Пост")
        val first = WallService.add(original)
        val second = WallService.add(original)

        assertEquals(1, first.id)
        assertEquals(2, second.id)
        assertEquals(99, original.id)
        assertEquals(first, WallService.getById(first.id))
        assertEquals(second, WallService.getById(second.id))
    }

    @Test
    fun addSupportsNullProperties() {
        val result = WallService.add(Post())

        assertNull(result.createdBy)
        assertNull(result.replyOwnerId)
        assertNull(result.replyPostId)
        assertNull(result.copyright)
        assertNull(result.signerId)
        assertEquals(result, WallService.getById(result.id))
    }

    @Test
    fun updateReplacesNullableValuesWithNull() {
        val original = Post(
            createdBy = 10, replyOwnerId = 20, replyPostId = 30,
            copyright = "Источник", signerId = 40
        )
        val added = WallService.add(original)
        val updated = added.copy(
            createdBy = null, replyOwnerId = null, replyPostId = null,
            copyright = null, signerId = null
        )

        assertTrue(WallService.update(updated))
        assertEquals(updated, WallService.getById(added.id))
    }

    @Test
    fun updateReplacesNullWithValues() {
        val added = WallService.add(Post())
        val updated = added.copy(
            createdBy = 10, replyOwnerId = 20, replyPostId = 30,
            copyright = "Источник", signerId = 40
        )

        assertTrue(WallService.update(updated))
        assertEquals(updated, WallService.getById(added.id))
    }

    @Test
    fun updateDoesNotChangeOtherPosts() {
        val first = WallService.add(Post(text = "Первый"))
        val second = WallService.add(Post(text = "Второй"))
        val updated = second.copy(text = "Изменённый")

        assertTrue(WallService.update(updated))
        assertEquals(first, WallService.getById(first.id))
        assertEquals(updated, WallService.getById(second.id))
    }

    @Test
    fun updateMissingPostDoesNotChangeStoredPost() {
        val added = WallService.add(Post(text = "Существующий"))

        assertFalse(WallService.update(Post(id = 100)))
        assertEquals(added, WallService.getById(added.id))
        assertNull(WallService.getById(100))
    }

    @Test
    fun clearRemovesPostsAndResetsId() {
        val added = WallService.add(Post())
        WallService.clear()

        assertNull(WallService.getById(added.id))
        assertFalse(WallService.update(added))
        assertEquals(1, WallService.add(Post()).id)
    }
}
