package com.lismoica.data.repository

import com.lismoica.data.local.ProduitReference

/** Résultat prêt pour l'UI : le Repository ne jette pas d'exception réseau directe à l'écran. */
sealed class ResultatIdentification {
    data class Identifie(val medicament: MedicamentIdentifie) : ResultatIdentification()
    data object NumeroInconnu : ResultatIdentification()
    data class NonConcordant(val produit: ProduitReference) : ResultatIdentification()
    data object HorsLigneSansCache : ResultatIdentification()
    data class ErreurReseau(val message: String) : ResultatIdentification()
    data object ProduitNaturelNonPrisEnCharge : ResultatIdentification()
}
