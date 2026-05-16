import org.jetbrains.exposed.v1.jdbc.Database

object DatabaseConfig {
    const val DB_URL = "jdbc:h2:./MP4/h2/db"
    const val DRIVER = "org.h2.Driver"
    const val USER = "sa"
    const val PASSWORD = ""
    fun connect() = Database.connect(DB_URL, driver = DRIVER, user = USER, password = PASSWORD)
}
