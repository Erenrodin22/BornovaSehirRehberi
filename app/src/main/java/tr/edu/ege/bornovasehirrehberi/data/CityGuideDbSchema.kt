package tr.edu.ege.bornovasehirrehberi.data

/**
 * Hafta 9 (SQLite Databases - Defining a Schema):
 * Derste incelenen CriminalIntent (CrimeDbSchema) yapısına birebir uygun olarak
 * tüm veritabanı tablo ve sütun isimlerini tek bir merkezi şema nesnesinde toplar.
 */
object CityGuideDbSchema {

    const val DATABASE_NAME = "bornova_city_guide.db"
    const val DATABASE_VERSION = 1

    object UsersTable {
        const val NAME = "users"

        object Cols {
            const val ID = "_id"
            const val USERNAME = "username"
            const val PASSWORD = "password"
            const val FULL_NAME = "full_name"
            const val BIO = "bio"
            const val CREATED_AT = "created_at"
        }
    }

    object PlacesTable {
        const val NAME = "places"

        object Cols {
            const val ID = "_id"
            const val TITLE = "title"
            const val CATEGORY = "category"
            const val DESCRIPTION = "description"
            const val ADDRESS = "address"
            const val WORKING_HOURS = "working_hours"
            const val LATITUDE = "latitude"
            const val LONGITUDE = "longitude"
            const val IMAGE_URI = "image_uri"
            const val CREATED_BY_USER_ID = "created_by_user_id"
            const val CREATED_AT = "created_at"
        }
    }

    object ReviewsTable {
        const val NAME = "reviews"

        object Cols {
            const val ID = "_id"
            const val PLACE_ID = "place_id"
            const val USER_ID = "user_id"
            const val RATING = "rating"
            const val COMMENT = "comment"
            const val CREATED_AT = "created_at"
        }
    }

    object SavedPlacesTable {
        const val NAME = "saved_places"

        object Cols {
            const val USER_ID = "user_id"
            const val PLACE_ID = "place_id"
            const val SAVED_AT = "saved_at"
        }
    }
}
