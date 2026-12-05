package br.edu.ifpe.avancajovem.ui.navigation

sealed class NavTarget(val route: String) {
    object Login : NavTarget("login")
    object Profile : NavTarget("profile")
    object Home : NavTarget("home")
    object CriarMeta : NavTarget("criar_meta")
    object DetalheMeta : NavTarget("detalhe_meta/{metaId}") {
        fun createRoute(metaId: Long) = "detalhe_meta/$metaId"
    }
    object Historico : NavTarget("historico")
    object Recompensas : NavTarget("recompensas")
    object Lixeira : NavTarget("lixeira")
    object Arquivadas : NavTarget("arquivadas")
}
