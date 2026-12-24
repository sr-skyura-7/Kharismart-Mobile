package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.domain.model.CategoryTemplates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryTemplateTest {

    @Test
    fun `all template groups have non-empty unique category names`() {
        assertTrue(CategoryTemplates.ALL_GROUPS.isNotEmpty())
        val groupIds = CategoryTemplates.ALL_GROUPS.map { it.id }
        assertEquals(groupIds.size, groupIds.distinct().size)

        CategoryTemplates.ALL_GROUPS.forEach { group ->
            assertTrue("Group ${group.id} should not be empty", group.categories.isNotEmpty())
            group.categories.forEach { name ->
                assertTrue("Category name in ${group.id} must not be blank", name.isNotBlank())
                assertEquals("Category name should be trimmed", name.trim(), name)
            }
            val uniqueNormalized = group.categories.map { it.lowercase() }.distinct()
            assertEquals("Duplicate category in ${group.id}", group.categories.size, uniqueNormalized.size)
        }
    }

    @Test
    fun `filterNewCategories trims blanks deduplicates and skips existing case-insensitively`() {
        val existing = listOf("Minuman", "  sembako & bahan pokok ")
        val candidates = listOf(
            "",
            "   ",
            "minuman",
            "MINUMAN",
            "Sembako & Bahan Pokok",
            "  Snack  ",
            "snack",
            "Roti & Kue"
        )

        val result = CategoryTemplates.filterNewCategories(candidates, existing)
        assertEquals(listOf("Snack", "Roti & Kue"), result)
    }

    @Test
    fun `filterNewCategories returns empty when all candidates exist`() {
        val existing = listOf("Minuman", "Lain-lain")
        val candidates = listOf("minuman", "lain-lain")

        val result = CategoryTemplates.filterNewCategories(candidates, existing)
        assertTrue(result.isEmpty())
    }
}
