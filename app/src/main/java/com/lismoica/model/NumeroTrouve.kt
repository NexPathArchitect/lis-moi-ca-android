package com.lismoica.model

/** Numéro DIN ou NPN (8 chiffres) trouvé dans le texte lu par l'OCR. */
data class NumeroTrouve(
    val numero: String,
    val type: TypeNumero
)