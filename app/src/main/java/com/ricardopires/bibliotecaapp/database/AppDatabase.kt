package com.ricardopires.bibliotecaapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ricardopires.bibliotecaapp.model.Emprestimo
import com.ricardopires.bibliotecaapp.model.Leitor
import com.ricardopires.bibliotecaapp.model.Livro
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Livro::class, Leitor::class, Emprestimo::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bibliotecaDao(): BibliotecaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "biblioteca_db"
                )
                    .addCallback(DatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    // Callback interno para injeção de dados
    private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)

            CoroutineScope(Dispatchers.IO).launch {
                val dao = getInstance(context).bibliotecaDao()
                preencherLivrosIniciais(dao)
            }
        }

        private suspend fun preencherLivrosIniciais(dao: BibliotecaDao) {
            val catalogo = listOf(
                Livro(
                    titulo = "1984",
                    autor = "George Orwell",
                    isbn = "0451524934",
                    quantidadeTotal = 5,
                    quantidadeDisponivel = 3
                ),
                Livro(
                    titulo = "To Kill a Mockingbird",
                    autor = "Harper Lee",
                    isbn = "0446310786",
                    quantidadeTotal = 3,
                    quantidadeDisponivel = 0
                ),
                Livro(
                    titulo = "The Great Gatsby",
                    autor = "F. Scott Fitzgerald",
                    isbn = "0743273567",
                    quantidadeTotal = 4,
                    quantidadeDisponivel = 4
                ),
                Livro(
                    titulo = "The Catcher in the Rye",
                    autor = "J.D. Salinger",
                    isbn = "0316769177",
                    quantidadeTotal = 2,
                    quantidadeDisponivel = 1
                ),
                Livro(
                    titulo = "The Hobbit",
                    autor = "J.R.R. Tolkien",
                    isbn = "0345339681",
                    quantidadeTotal = 6,
                    quantidadeDisponivel = 6
                ),
                Livro(
                    titulo = "Fahrenheit 451",
                    autor = "Ray Bradbury",
                    isbn = "1451673310",
                    quantidadeTotal = 3,
                    quantidadeDisponivel = 2
                ),
                Livro(
                    titulo = "Animal Farm",
                    autor = "George Orwell",
                    isbn = "0451526341",
                    quantidadeTotal = 4,
                    quantidadeDisponivel = 1
                ),
                Livro(
                    titulo = "Brave New World",
                    autor = "Aldous Huxley",
                    isbn = "0060850523",
                    quantidadeTotal = 5,
                    quantidadeDisponivel = 5
                ),
                Livro(
                    titulo = "The Little Prince",
                    autor = "Antoine de Saint-Exupéry",
                    isbn = "0156012197",
                    quantidadeTotal = 8,
                    quantidadeDisponivel = 4
                ),
                Livro(
                    titulo = "The Lord of the Rings",
                    autor = "J.R.R. Tolkien",
                    isbn = "0618640150",
                    quantidadeTotal = 2,
                    quantidadeDisponivel = 0
                ),
                Livro(
                    titulo = "Pride and Prejudice",
                    autor = "Jane Austen",
                    isbn = "0141439513",
                    quantidadeTotal = 4,
                    quantidadeDisponivel = 3
                ),
                Livro(
                    titulo = "The Chronicles of Narnia",
                    autor = "C.S. Lewis",
                    isbn = "0066238501",
                    quantidadeTotal = 7,
                    quantidadeDisponivel = 7
                ),
                Livro(
                    titulo = "The Kite Runner",
                    autor = "Khaled Hosseini",
                    isbn = "1594480001",
                    quantidadeTotal = 3,
                    quantidadeDisponivel = 2
                ),
                Livro(
                    titulo = "The Book Thief",
                    autor = "Markus Zusak",
                    isbn = "0375842209",
                    quantidadeTotal = 5,
                    quantidadeDisponivel = 5
                ),
                Livro(
                    titulo = "The Da Vinci Code",
                    autor = "Dan Brown",
                    isbn = "0307474275",
                    quantidadeTotal = 6,
                    quantidadeDisponivel = 1
                ),
                Livro(
                    titulo = "The Alchemist",
                    autor = "Paulo Coelho",
                    isbn = "0062502174",
                    quantidadeTotal = 10,
                    quantidadeDisponivel = 10
                ),
                Livro(
                    titulo = "One Hundred Years of Solitude",
                    autor = "Gabriel García Márquez",
                    isbn = "0060883286",
                    quantidadeTotal = 3,
                    quantidadeDisponivel = 2
                ),
                Livro(
                    titulo = "Lolita",
                    autor = "Vladimir Nabokov",
                    isbn = "0679723161",
                    quantidadeTotal = 2,
                    quantidadeDisponivel = 2
                ),
                Livro(
                    titulo = "Moby Dick",
                    autor = "Herman Melville",
                    isbn = "0142437247",
                    quantidadeTotal = 4,
                    quantidadeDisponivel = 0
                ),
                Livro(
                    titulo = "Crime and Punishment",
                    autor = "Fyodor Dostoevsky",
                    isbn = "0486415872",
                    quantidadeTotal = 3,
                    quantidadeDisponivel = 1
                ),
                Livro(
                    titulo = "Frankenstein",
                    autor = "Mary Shelley",
                    isbn = "0486282114",
                    quantidadeTotal = 5,
                    quantidadeDisponivel = 4
                ),
                Livro(
                    titulo = "Dracula",
                    autor = "Bram Stoker",
                    isbn = "0486411095",
                    quantidadeTotal = 4,
                    quantidadeDisponivel = 3
                ),
                Livro(
                    titulo = "The Odyssey",
                    autor = "Homer",
                    isbn = "0140268863",
                    quantidadeTotal = 3,
                    quantidadeDisponivel = 3
                ),
                Livro(
                    titulo = "The Iliad",
                    autor = "Homer",
                    isbn = "0140275363",
                    quantidadeTotal = 2,
                    quantidadeDisponivel = 1
                ),
                Livro(
                    titulo = "The Picture of Dorian Gray",
                    autor = "Oscar Wilde",
                    isbn = "0486278077",
                    quantidadeTotal = 6,
                    quantidadeDisponivel = 5
                ),
                Livro(
                    titulo = "The Metamorphosis",
                    autor = "Franz Kafka",
                    isbn = "0393967972",
                    quantidadeTotal = 4,
                    quantidadeDisponivel = 4
                ),
                Livro(
                    titulo = "Wuthering Heights",
                    autor = "Emily Brontë",
                    isbn = "0141439556",
                    quantidadeTotal = 3,
                    quantidadeDisponivel = 0
                ),
                Livro(
                    titulo = "Jane Eyre",
                    autor = "Charlotte Brontë",
                    isbn = "0141441143",
                    quantidadeTotal = 5,
                    quantidadeDisponivel = 2
                ),
                Livro(
                    titulo = "Catch-22",
                    autor = "Joseph Heller",
                    isbn = "0684833395",
                    quantidadeTotal = 2,
                    quantidadeDisponivel = 1
                ),
                Livro(
                    titulo = "Slaughterhouse-Five",
                    autor = "Kurt Vonnegut",
                    isbn = "0385333846",
                    quantidadeTotal = 4,
                    quantidadeDisponivel = 3
                )
            )

            for (livro in catalogo) {
                dao.inserirLivro(livro)
            }
        }
    }
}