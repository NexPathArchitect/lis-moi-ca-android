package com.lismoica.camera

import java.nio.ByteBuffer

/**
 * Luminosité moyenne (0 = noir, 255 = blanc) du plan Y d'une image de la caméra.
 * Le plan Y (luminance) de l'image YUV contient un octet de luminosité par pixel.
 * On ne lit qu'un octet sur [pas] : c'est assez précis et beaucoup plus rapide.
 * Lecture par index : la position du tampon ne change pas (ML Kit lit la même image ensuite).
 */
fun luminositeMoyenne(plan: ByteBuffer, pas: Int = 16): Double {
    val debut = plan.position()
    val fin = plan.limit()
    if (fin <= debut) return 255.0
    var somme = 0L
    var nombre = 0
    var i = debut
    while (i < fin) {
        somme += plan.get(i).toInt() and 0xFF // octet non signé : 0 à 255
        nombre++
        i += pas
    }
    return somme.toDouble() / nombre
}

/**
 * Décide d'allumer la lampe d'après la MOYENNE des [imagesNecessaires] dernières images.
 * Une moyenne glissante réagit mieux qu'un compteur d'images sombres de suite :
 * dans une pièce moyennement sombre, la luminosité oscille autour du seuil, et une seule
 * image un peu plus claire remettait le compteur à zéro.
 * Seuil mesuré sur le Samsung S25 : pièce sombre ≈ 60, pièce éclairée ≈ 100.
 */
class DetecteurObscurite(
    private val seuil: Double = 80.0,
    private val imagesNecessaires: Int = 10
) {
    private val dernieres = ArrayDeque<Double>()

    /** Ajoute la luminosité d'une image ; renvoie true quand la moyenne récente est sous le seuil. */
    @Synchronized
    fun ajouter(luminosite: Double): Boolean {
        dernieres.addLast(luminosite)
        if (dernieres.size > imagesNecessaires) dernieres.removeFirst()
        return dernieres.size == imagesNecessaires && dernieres.average() < seuil
    }

    @Synchronized
    fun reinitialiser() {
        dernieres.clear()
    }
}