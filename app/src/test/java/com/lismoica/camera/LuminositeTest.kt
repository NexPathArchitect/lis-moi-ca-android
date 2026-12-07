package com.lismoica.camera

import java.nio.ByteBuffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LuminositeTest {

    @Test
    fun imageNoire() {
        assertEquals(0.0, luminositeMoyenne(ByteBuffer.wrap(ByteArray(100) { 0 })), 0.001)
    }

    @Test
    fun imageBlanche() {
        // L'octet -1 vaut 255 une fois lu sans signe
        assertEquals(255.0, luminositeMoyenne(ByteBuffer.wrap(ByteArray(100) { -1 })), 0.001)
    }

    @Test
    fun moyenne() {
        val octets = ByteArray(100) { i -> if (i % 2 == 0) 0 else 100 }
        assertEquals(50.0, luminositeMoyenne(ByteBuffer.wrap(octets), pas = 1), 0.001)
    }

    @Test
    fun positionDuTamponInchangee() {
        val tampon = ByteBuffer.wrap(ByteArray(100) { 10 })
        luminositeMoyenne(tampon)
        assertEquals(0, tampon.position())
    }

    @Test
    fun lampeApresDixImagesSombres() {
        val detecteur = DetecteurObscurite()
        repeat(9) { assertEquals(false, detecteur.ajouter(20.0)) }
        assertTrue(detecteur.ajouter(20.0))
    }

    @Test
    fun moyennementSombre() {
        // Pièce moyennement sombre : la luminosité oscille autour de 75
        val detecteur = DetecteurObscurite()
        val valeurs = listOf(70.0, 82.0, 74.0, 79.0, 68.0, 85.0, 72.0, 77.0, 71.0, 80.0)
        val resultats = valeurs.map { detecteur.ajouter(it) }
        assertTrue(resultats.last())
    }

    @Test
    fun pieceEclaireeAvecUneOmbre() {
        // Une main passe devant l'objectif dans une pièce éclairée : pas de lampe
        val detecteur = DetecteurObscurite()
        repeat(9) { detecteur.ajouter(100.0) }
        assertEquals(false, detecteur.ajouter(10.0))
    }

    @Test
    fun reinitialiser() {
        val detecteur = DetecteurObscurite()
        repeat(9) { detecteur.ajouter(20.0) }
        detecteur.reinitialiser()
        assertEquals(false, detecteur.ajouter(20.0))
    }
}