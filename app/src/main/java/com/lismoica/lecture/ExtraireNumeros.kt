package com.lismoica.lecture

import com.lismoica.model.NumeroTrouve
import com.lismoica.model.TypeNumero

// « DIN » parfois mal lu : « bIN », « DlN », « D1N »
private val ETIQUETTE_DIN = Regex("^[DdBb][Il1|L][Nn]$")
private val ETIQUETTE_NPN = Regex("^[Nn][Pp][Nn]$")
private val SEPARATEURS = Regex("[\\s:#.,;()\\[\\]]+")

/**
 * Cherche les numéros DIN/NPN (8 chiffres) dans le texte lu par l'OCR.
 * - accepte les confusions corrigées par CorrectionsOcr (au moins 6 vrais chiffres) ;
 * - ignore les nombres d'une autre longueur : no d'ordonnance (6-7), lot (10), UPC (12) ;
 * - type : d'après l'étiquette « DIN »/« NPN » juste avant, sinon NPN si le numéro commence par 8.
 * Le numéro n'est pas validé ici : c'est l'API de Santé Canada qui le confirme.
 */
fun extraireNumeros(texte: String): List<NumeroTrouve> {
    val mots = texte.split(SEPARATEURS).filter { it.isNotEmpty() }
    val trouves = linkedSetOf<NumeroTrouve>()

    for ((i, motBrut) in mots.withIndex()) {
        var mot = motBrut
        var etiquette: TypeNumero? = null

        // Étiquette collée au numéro : « DIN02354950 »
        if (mot.length == 11) {
            val prefixe = mot.substring(0, 3)
            when {
                ETIQUETTE_DIN.matches(prefixe) -> { etiquette = TypeNumero.DIN; mot = mot.substring(3) }
                ETIQUETTE_NPN.matches(prefixe) -> { etiquette = TypeNumero.NPN; mot = mot.substring(3) }
            }
        }
        // Étiquette dans le mot précédent : « DIN 02354950 »
        if (etiquette == null && i > 0) {
            val precedent = mots[i - 1]
            etiquette = when {
                ETIQUETTE_DIN.matches(precedent) -> TypeNumero.DIN
                ETIQUETTE_NPN.matches(precedent) -> TypeNumero.NPN
                else -> null
            }
        }

        if (mot.length != 8) continue
        if (!mot.all { it in CorrectionsOcr.caracteresAcceptes }) continue
        if (mot.count { it.isDigit() } < 6) continue

        val numero = CorrectionsOcr.corriger(mot)
        if (!numero.all { it.isDigit() }) continue

        // Sans étiquette, un DIN commence par 0 et un NPN par 8 : écarte les dates (Exp 2027-03-10 lu « 20270310 »)
        if (etiquette == null && numero[0] != '0' && numero[0] != '8') continue
        val type = etiquette ?: if (numero.startsWith("8")) TypeNumero.NPN else TypeNumero.DIN
        trouves += NumeroTrouve(numero, type)
    }
    return trouves.toList()
}