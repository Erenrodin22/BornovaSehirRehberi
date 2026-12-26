package tr.edu.ege.bornovasehirrehberi.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.PlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.ReviewsTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.SavedPlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.UsersTable

/**
 * Hafta 9 (SQLiteOpenHelper - Building Your Initial Database):
 * Derste işlenen CrimeBaseHelper sınıfı gibi SQLite veritabanı dosyasını uygulama sandbox'ında
 * (/data/data/tr.edu.ege.bornovasehirrehberi/databases/) oluşturur, tabloları kurar ve
 * ilk açılışta Bornova/Ege Üniversitesi hazır verilerini yükler.
 */
class CityGuideDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    CityGuideDbSchema.DATABASE_NAME,
    null,
    CityGuideDbSchema.DATABASE_VERSION
) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        // Bir mekan silindiğinde ona ait yorumların ve favori kayıtlarının da tutarlı silinmesi için:
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Kullanıcılar Tablosu
        db.execSQL(
            """
            CREATE TABLE ${UsersTable.NAME} (
                ${UsersTable.Cols.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${UsersTable.Cols.USERNAME} TEXT NOT NULL UNIQUE COLLATE NOCASE,
                ${UsersTable.Cols.PASSWORD} TEXT NOT NULL,
                ${UsersTable.Cols.FULL_NAME} TEXT NOT NULL,
                ${UsersTable.Cols.BIO} TEXT NOT NULL DEFAULT '',
                ${UsersTable.Cols.CREATED_AT} INTEGER NOT NULL
            )
            """.trimIndent()
        )

        // 2. Mekanlar ve Etkinlikler Tablosu
        db.execSQL(
            """
            CREATE TABLE ${PlacesTable.NAME} (
                ${PlacesTable.Cols.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${PlacesTable.Cols.TITLE} TEXT NOT NULL,
                ${PlacesTable.Cols.CATEGORY} TEXT NOT NULL,
                ${PlacesTable.Cols.DESCRIPTION} TEXT NOT NULL,
                ${PlacesTable.Cols.ADDRESS} TEXT NOT NULL,
                ${PlacesTable.Cols.WORKING_HOURS} TEXT NOT NULL,
                ${PlacesTable.Cols.LATITUDE} REAL NOT NULL,
                ${PlacesTable.Cols.LONGITUDE} REAL NOT NULL,
                ${PlacesTable.Cols.IMAGE_URI} TEXT,
                ${PlacesTable.Cols.CREATED_BY_USER_ID} INTEGER NOT NULL,
                ${PlacesTable.Cols.CREATED_AT} INTEGER NOT NULL,
                FOREIGN KEY(${PlacesTable.Cols.CREATED_BY_USER_ID})
                    REFERENCES ${UsersTable.NAME}(${UsersTable.Cols.ID}) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        // 3. Yorumlar ve Yıldız Puanları Tablosu (1-5 Yıldız)
        db.execSQL(
            """
            CREATE TABLE ${ReviewsTable.NAME} (
                ${ReviewsTable.Cols.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${ReviewsTable.Cols.PLACE_ID} INTEGER NOT NULL,
                ${ReviewsTable.Cols.USER_ID} INTEGER NOT NULL,
                ${ReviewsTable.Cols.RATING} INTEGER NOT NULL CHECK(${ReviewsTable.Cols.RATING} BETWEEN 1 AND 5),
                ${ReviewsTable.Cols.COMMENT} TEXT NOT NULL,
                ${ReviewsTable.Cols.CREATED_AT} INTEGER NOT NULL,
                FOREIGN KEY(${ReviewsTable.Cols.PLACE_ID})
                    REFERENCES ${PlacesTable.NAME}(${PlacesTable.Cols.ID}) ON DELETE CASCADE,
                FOREIGN KEY(${ReviewsTable.Cols.USER_ID})
                    REFERENCES ${UsersTable.NAME}(${UsersTable.Cols.ID}) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        // 4. Çevrimdışı Kaydedilen Mekanlar (Favoriler) Tablosu
        db.execSQL(
            """
            CREATE TABLE ${SavedPlacesTable.NAME} (
                ${SavedPlacesTable.Cols.USER_ID} INTEGER NOT NULL,
                ${SavedPlacesTable.Cols.PLACE_ID} INTEGER NOT NULL,
                ${SavedPlacesTable.Cols.SAVED_AT} INTEGER NOT NULL,
                PRIMARY KEY (${SavedPlacesTable.Cols.USER_ID}, ${SavedPlacesTable.Cols.PLACE_ID}),
                FOREIGN KEY(${SavedPlacesTable.Cols.USER_ID})
                    REFERENCES ${UsersTable.NAME}(${UsersTable.Cols.ID}) ON DELETE CASCADE,
                FOREIGN KEY(${SavedPlacesTable.Cols.PLACE_ID})
                    REFERENCES ${PlacesTable.NAME}(${PlacesTable.Cols.ID}) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        // İlk kurulumda Bornova & Ege Kampüs hazır veri setini tek transaction içinde yükle
        BornovaSeedData.seed(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${SavedPlacesTable.NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${ReviewsTable.NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${PlacesTable.NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${UsersTable.NAME}")
        onCreate(db)
    }
}
