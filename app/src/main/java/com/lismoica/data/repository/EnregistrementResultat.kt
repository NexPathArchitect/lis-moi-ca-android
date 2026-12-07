package com.lismoica.data.repository

/**
 * Identifiants locaux retournés après l'enregistrement d'un médicament et de sa lecture.
 * [medicamentId] peut réutiliser un médicament déjà enregistré pour le même produit.
 */
data class EnregistrementResultat(
    val medicamentId: Long,
    val lectureId: Long,
)
