package com.lismoica.data.local

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LectureDaoTest {
    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = AppDatabase.creerEnMemoire(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun ajouteLectureAvecCategorieParDefaut() = runTest {
        val categorie = db.categorieDao().parNom("Médicament")
        assertNotNull(categorie)

        val lectureId = db.lectureDao().ajouter(
            Lecture(
                date = 1_700_000_000_000,
                texteLu = "Dexilant 30 mg",
                texteVoix = "Dexilant trente milligrammes",
                langue = "fr",
                categorieId = categorie!!.id,
                medicamentId = null,
            ),
        )

        val lectures = db.lectureDao().lectures().first()
        assertEquals(1, lectures.size)
        assertEquals(lectureId, lectures.first().id)
        assertEquals(categorie.id, lectures.first().categorieId)
    }
}
