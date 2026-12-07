package br.edu.ifpe.avancajovem.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import br.edu.ifpe.avancajovem.data.local.dao.ConclusaoDao
import br.edu.ifpe.avancajovem.data.local.dao.EstudanteDao
import br.edu.ifpe.avancajovem.data.local.dao.LegacyMigrationDao
import br.edu.ifpe.avancajovem.data.local.dao.MetaDao
import br.edu.ifpe.avancajovem.data.local.dao.RecompensaDao
import br.edu.ifpe.avancajovem.data.local.dao.SubtarefaDao
import br.edu.ifpe.avancajovem.data.local.entity.ConclusaoEntity
import br.edu.ifpe.avancajovem.data.local.entity.EstudanteEntity
import br.edu.ifpe.avancajovem.data.local.entity.LegacyMigrationEntity
import br.edu.ifpe.avancajovem.data.local.entity.MetaEntity
import br.edu.ifpe.avancajovem.data.local.entity.RecompensaEntity
import br.edu.ifpe.avancajovem.data.local.entity.SubtarefaEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `student_new` (
                `id` INTEGER NOT NULL,
                `nome` TEXT NOT NULL,
                `pontos` INTEGER NOT NULL,
                `ownerUid` TEXT NOT NULL,
                `updatedAt` INTEGER NOT NULL DEFAULT 0,
                `revision` INTEGER NOT NULL DEFAULT 1,
                `deleted` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`, `ownerUid`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO `student_new` (`id`, `nome`, `pontos`, `ownerUid`)
            SELECT `id`, `nome`, `pontos`, '$LEGACY_OWNER_UID'
            FROM `estudante`
            """.trimIndent()
        )
        db.execSQL("DROP TABLE `estudante`")
        db.execSQL("ALTER TABLE `student_new` RENAME TO `estudante`")

        db.execSQL("ALTER TABLE `meta` ADD COLUMN `ownerUid` TEXT NOT NULL DEFAULT '$LEGACY_OWNER_UID'")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `remoteId` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `updatedAt` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `revision` INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `deleted` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE `meta` SET `remoteId` = 'legacy-meta-' || `id` WHERE `remoteId` = ''")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_meta_ownerUid` ON `meta` (`ownerUid`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_meta_remoteId` ON `meta` (`remoteId`)")

        db.execSQL("ALTER TABLE `conclusao` ADD COLUMN `ownerUid` TEXT NOT NULL DEFAULT '$LEGACY_OWNER_UID'")
        db.execSQL("ALTER TABLE `conclusao` ADD COLUMN `remoteId` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `conclusao` ADD COLUMN `updatedAt` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `conclusao` ADD COLUMN `revision` INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE `conclusao` ADD COLUMN `deleted` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE `conclusao` SET `remoteId` = 'legacy-conclusao-' || `id` WHERE `remoteId` = ''")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_conclusao_ownerUid` ON `conclusao` (`ownerUid`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_conclusao_remoteId` ON `conclusao` (`remoteId`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `legacy_migration` (
                `ownerUid` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `migratedAt` INTEGER NOT NULL,
                PRIMARY KEY(`ownerUid`)
            )
            """.trimIndent()
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `favorita` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `prioridade` TEXT NOT NULL DEFAULT 'MEDIA'")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `categoria` TEXT NOT NULL DEFAULT 'Geral'")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `prazo` INTEGER DEFAULT NULL")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `dataCriacao` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `dataConclusao` INTEGER DEFAULT NULL")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `arquivada` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `excluida` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `meta` ADD COLUMN `dataExclusao` INTEGER DEFAULT NULL")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `subtarefa` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `metaId` INTEGER NOT NULL,
                `titulo` TEXT NOT NULL,
                `concluida` INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(`metaId`) REFERENCES `meta`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_subtarefa_metaId` ON `subtarefa` (`metaId`)")
    }
}

@Database(
    entities = [
        EstudanteEntity::class,
        MetaEntity::class,
        RecompensaEntity::class,
        ConclusaoEntity::class,
        LegacyMigrationEntity::class,
        SubtarefaEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun estudanteDao(): EstudanteDao
    abstract fun metaDao(): MetaDao
    abstract fun recompensaDao(): RecompensaDao
    abstract fun conclusaoDao(): ConclusaoDao
    abstract fun legacyMigrationDao(): LegacyMigrationDao
    abstract fun subtarefaDao(): SubtarefaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "avancajovem_database"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedDatabase(database)
                    }
                }
            }
        }

        suspend fun seedDatabase(database: AppDatabase) {
            // Seed Estudante
            if (database.estudanteDao().getEstudanteSync(1L, LEGACY_OWNER_UID) == null) {
                database.estudanteDao().insertOrUpdate(
                    EstudanteEntity(
                        id = 1L,
                        nome = "Estudante",
                        pontos = 0,
                        ownerUid = LEGACY_OWNER_UID
                    )
                )
            }

            // Seed Recompensas if empty
            if (database.recompensaDao().countRecompensas() == 0) {
                val initialRecompensas = listOf(
                    RecompensaEntity(
                        nome = "Momento de Lazer",
                        descricao = "Reserve 30 minutos para seu hobby ou jogo favorito.",
                        pontosNecessarios = 50
                    ),
                    RecompensaEntity(
                        nome = "Episódio Extra de Série",
                        descricao = "Assista a um episódio da sua série favorita sem culpa.",
                        pontosNecessarios = 100
                    ),
                    RecompensaEntity(
                        nome = "Lanche Especial",
                        descricao = "Escolha seu lanche preferido para saborear no fim de semana.",
                        pontosNecessarios = 150
                    ),
                    RecompensaEntity(
                        nome = "Passeio com Amigos",
                        descricao = "Organize uma saída divertida com seus colegas de classe.",
                        pontosNecessarios = 250
                    ),
                    RecompensaEntity(
                        nome = "Dia Livre de Estudos",
                        descricao = "Tire um dia do fim de semana sem pensar em lição de casa.",
                        pontosNecessarios = 400
                    )
                )
                database.recompensaDao().insertAll(initialRecompensas)
            }

            // Optional sample initial goals
            if (database.metaDao().countMetas() == 0) {
                database.metaDao().insertMeta(
                    MetaEntity(
                        titulo = "Revisar matemática",
                        descricao = "Estudar equações do 2º grau e resolver 5 exercícios",
                        pontos = 20,
                        concluida = false,
                        ownerUid = LEGACY_OWNER_UID,
                        remoteId = "legacy-seed-revisar-matematica"
                    )
                )
                database.metaDao().insertMeta(
                    MetaEntity(
                        titulo = "Ler 10 páginas de história",
                        descricao = "Leitura do capítulo sobre o Brasil Império",
                        pontos = 15,
                        concluida = false,
                        ownerUid = LEGACY_OWNER_UID,
                        remoteId = "legacy-seed-ler-historia"
                    )
                )
            }
        }
    }
}
