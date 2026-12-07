package com.lismoica.lecture

import com.lismoica.model.NumeroTrouve
import com.lismoica.model.TypeNumero

/**
 * Valide un numéro tapé à la main : exactement 8 chiffres (espaces et tirets ignorés).
 * Type : NPN s'il commence par 8, sinon DIN (même règle que extraireNumeros).
 * Le numéro n'est pas validé ici : c'est l'API de Santé Canada qui le confirme.
 */
fun numeroSaisi(texte: String): NumeroTrouve? {
    val chiffres = texte.filter { it != ' ' && it != '-' }
    if (chiffres.length != 8 || !chiffres.all { it in '0'..'9' }) return null
    val type = if (chiffres.startsWith("8")) TypeNumero.NPN else TypeNumero.DIN
    return NumeroTrouve(chiffres, type)
}