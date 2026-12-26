package tr.edu.ege.bornovasehirrehberi.data

import android.database.Cursor
import android.database.CursorWrapper
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.PlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.ReviewsTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.UsersTable
import tr.edu.ege.bornovasehirrehberi.model.Place
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory
import tr.edu.ege.bornovasehirrehberi.model.Review
import tr.edu.ege.bornovasehirrehberi.model.User

/**
 * Hafta 9 (CursorWrapper Kullanımı - CrimeCursorWrapper Kalıbı):
 * SQLite sorgularından dönen ham Cursor satırlarını tip güvenli Kotlin model nesnelerine dönüştürür.
 */
class UserCursorWrapper(cursor: Cursor) : CursorWrapper(cursor) {
    fun getUser(): User {
        val id = getLong(getColumnIndexOrThrow(UsersTable.Cols.ID))
        val username = getString(getColumnIndexOrThrow(UsersTable.Cols.USERNAME))
        val fullName = getString(getColumnIndexOrThrow(UsersTable.Cols.FULL_NAME))
        val bio = getString(getColumnIndexOrThrow(UsersTable.Cols.BIO)) ?: ""
        val createdAt = getLong(getColumnIndexOrThrow(UsersTable.Cols.CREATED_AT))
        return User(
            id = id,
            username = username,
            fullName = fullName,
            bio = bio,
            createdAt = createdAt
        )
    }
}

class PlaceCursorWrapper(cursor: Cursor) : CursorWrapper(cursor) {
    fun getPlace(): Place {
        val id = getLong(getColumnIndexOrThrow(PlacesTable.Cols.ID))
        val title = getString(getColumnIndexOrThrow(PlacesTable.Cols.TITLE))
        val categoryKey = getString(getColumnIndexOrThrow(PlacesTable.Cols.CATEGORY))
        val description = getString(getColumnIndexOrThrow(PlacesTable.Cols.DESCRIPTION))
        val address = getString(getColumnIndexOrThrow(PlacesTable.Cols.ADDRESS))
        val workingHours = getString(getColumnIndexOrThrow(PlacesTable.Cols.WORKING_HOURS))
        val latitude = getDouble(getColumnIndexOrThrow(PlacesTable.Cols.LATITUDE))
        val longitude = getDouble(getColumnIndexOrThrow(PlacesTable.Cols.LONGITUDE))
        val imageIdx = getColumnIndexOrThrow(PlacesTable.Cols.IMAGE_URI)
        val imageUri = if (isNull(imageIdx)) null else getString(imageIdx)
        val createdByUserId = getLong(getColumnIndexOrThrow(PlacesTable.Cols.CREATED_BY_USER_ID))
        val createdAt = getLong(getColumnIndexOrThrow(PlacesTable.Cols.CREATED_AT))

        // JOIN sorgusundan gelen ek özet alanlar:
        val createdByNameIdx = getColumnIndex("creator_name")
        val createdByName = if (createdByNameIdx >= 0 && !isNull(createdByNameIdx)) {
            getString(createdByNameIdx)
        } else {
            "Kampüs Rehberi"
        }

        val avgIdx = getColumnIndex("avg_rating")
        val avgRating = if (avgIdx >= 0 && !isNull(avgIdx)) getFloat(avgIdx) else 0f

        val countIdx = getColumnIndex("review_count")
        val reviewCount = if (countIdx >= 0 && !isNull(countIdx)) getInt(countIdx) else 0

        val savedIdx = getColumnIndex("is_saved")
        val isSaved = savedIdx >= 0 && !isNull(savedIdx) && getInt(savedIdx) > 0

        return Place(
            id = id,
            title = title,
            category = PlaceCategory.fromDbKey(categoryKey),
            description = description,
            address = address,
            workingHours = workingHours,
            latitude = latitude,
            longitude = longitude,
            imageUri = imageUri,
            createdByUserId = createdByUserId,
            createdByName = createdByName,
            averageRating = avgRating,
            reviewCount = reviewCount,
            isSaved = isSaved,
            createdAt = createdAt
        )
    }
}

class ReviewCursorWrapper(cursor: Cursor) : CursorWrapper(cursor) {
    fun getReview(): Review {
        val id = getLong(getColumnIndexOrThrow(ReviewsTable.Cols.ID))
        val placeId = getLong(getColumnIndexOrThrow(ReviewsTable.Cols.PLACE_ID))
        val userId = getLong(getColumnIndexOrThrow(ReviewsTable.Cols.USER_ID))
        val rating = getInt(getColumnIndexOrThrow(ReviewsTable.Cols.RATING))
        val comment = getString(getColumnIndexOrThrow(ReviewsTable.Cols.COMMENT))
        val createdAt = getLong(getColumnIndexOrThrow(ReviewsTable.Cols.CREATED_AT))

        val usernameIdx = getColumnIndex("author_username")
        val username = if (usernameIdx >= 0 && !isNull(usernameIdx)) getString(usernameIdx) else "kullanici"

        val fullNameIdx = getColumnIndex("author_full_name")
        val fullName = if (fullNameIdx >= 0 && !isNull(fullNameIdx)) getString(fullNameIdx) else username

        return Review(
            id = id,
            placeId = placeId,
            userId = userId,
            username = username,
            userFullName = fullName,
            rating = rating,
            comment = comment,
            createdAt = createdAt
        )
    }
}
