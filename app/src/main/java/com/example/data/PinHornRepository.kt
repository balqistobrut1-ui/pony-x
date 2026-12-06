package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.R
import com.example.model.Board
import com.example.model.ModerationLog
import com.example.model.Pin
import com.example.model.PinReport
import com.example.model.SavedPin
import com.example.model.StarterPinCatalog
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class PinHornRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna wajib masuk dengan Google sebelum mengakses data.")
    }

    private fun <T> wrapStreamError(
        flow: Flow<T>,
        operationType: OperationType,
        path: String,
        uid: String
    ): Flow<T> = flow.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi pengguna tidak cocok." }
        val docRef = db.collection("users").document(uid)
        emitAll(
            wrapStreamError(
                docRef.snapshots().map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                },
                OperationType.GET,
                docRef.path,
                uid
            )
        )
    }

    fun observeActivePins(): Flow<List<Pin>> = flow {
        val uid = requireUserId()
        val path = "pins"
        emitAll(
            wrapStreamError(
                db.collection(path)
                    .whereEqualTo("moderationStatus", "active")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(Pin::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeMyCreatedPins(userId: String): Flow<List<Pin>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi pengguna tidak cocok." }
        val path = "pins"
        emitAll(
            wrapStreamError(
                db.collection(path)
                    .whereEqualTo("authorId", uid)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(Pin::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeBoards(userId: String): Flow<List<Board>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi pengguna tidak cocok." }
        val path = "users/$uid/boards"
        emitAll(
            wrapStreamError(
                db.collection("users").document(uid).collection("boards")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(Board::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeSavedPins(userId: String): Flow<List<SavedPin>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sesi pengguna tidak cocok." }
        val path = "users/$uid/saved_pins"
        emitAll(
            wrapStreamError(
                db.collection("users").document(uid).collection("saved_pins")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(SavedPin::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeAllReportsForAdmin(): Flow<List<PinReport>> = flow {
        val uid = requireUserId()
        val path = "reports"
        emitAll(
            wrapStreamError(
                db.collection(path)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(PinReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeAllPinsForAdmin(): Flow<List<Pin>> = flow {
        val uid = requireUserId()
        val path = "pins"
        emitAll(
            wrapStreamError(
                db.collection(path)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(Pin::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeModerationLogsForAdmin(): Flow<List<ModerationLog>> = flow {
        val uid = requireUserId()
        val path = "moderation_logs"
        emitAll(
            wrapStreamError(
                db.collection(path)
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(ModerationLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    suspend fun ensureUserProfileAndStarterData(user: FirebaseUser): Result<Unit> {
        val userDocPath = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            check(uid == user.uid) { "Pengguna berubah saat inisialisasi profil." }

            val userRef = db.collection("users").document(uid)
            val snapshot = userRef.get().await()
            val displayName = user.displayName?.takeIf { it.isNotBlank() }?.take(60)
                ?: user.email?.substringBefore("@")?.take(60)
                ?: "Kreator PinHorn"
            val defaultUsername = (user.email?.substringBefore("@") ?: "kreator")
                .lowercase()
                .replace(Regex("[^a-z0-9_.]"), "")
                .take(40)
                .ifBlank { "kreator" }

            var needsStarterSeed = false
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "email" to (user.email ?: "").take(160),
                    "displayName" to displayName,
                    "username" to defaultUsername,
                    "photoUrl" to user.photoUrl?.toString()?.take(600),
                    "bio" to "Kolektor inspirasi visual & papan ide PinHorn",
                    "safeModeEnabled" to true,
                    "allowAdult18Plus" to false,
                    "ageVerified18Plus" to false,
                    "devModerationAlertsEnabled" to true,
                    "darkThemeMode" to "system",
                    "hasSeededStarterPins" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(payload).await()
                needsStarterSeed = true
            } else {
                val seeded = snapshot.getBoolean("hasSeededStarterPins") ?: false
                needsStarterSeed = !seeded
            }

            // Ensure user has default starter boards
            val boardsCol = userRef.collection("boards")
            val existingBoards = boardsCol.limit(1).get().await()
            if (existingBoards.isEmpty) {
                val batch = db.batch()
                val defaultBoards = listOf(
                    "board_favorit" to ("Inspirasi Favorit" to "Koleksi pin pilihan untuk referensi harian"),
                    "board_arsitektur" to ("Arsitektur & Ruang" to "Ide desain bangunan, interior, dan material")
                )
                for ((boardId, pair) in defaultBoards) {
                    val boardRef = boardsCol.document(boardId)
                    batch.set(
                        boardRef,
                        mapOf(
                            "userId" to uid,
                            "title" to pair.first,
                            "description" to pair.second,
                            "secretBoard" to false,
                            "pinCount" to 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }

            // Seed starter pins into shared gallery only once if shared gallery has no active pins yet
            if (needsStarterSeed) {
                val existingActive = db.collection("pins")
                    .whereEqualTo("moderationStatus", "active")
                    .limit(1)
                    .get()
                    .await()
                val batch = db.batch()
                if (existingActive.isEmpty) {
                    for (seed in StarterPinCatalog.seeds) {
                        val pinRef = db.collection("pins").document(seed.docId)
                        val existingPin = pinRef.get().await()
                        if (!existingPin.exists()) {
                            batch.set(
                                pinRef,
                                mapOf(
                                    "authorId" to uid,
                                    "authorName" to seed.authorName,
                                    "title" to seed.title,
                                    "description" to seed.description,
                                    "category" to seed.category,
                                    "tags" to seed.tags,
                                    "imageSourceType" to seed.imageSourceType,
                                    "imageRef" to seed.imageRef,
                                    "accentColorHex" to seed.accentColorHex,
                                    "aspectRatio" to seed.aspectRatio,
                                    "sensitive" to seed.sensitive,
                                    "adult18Plus" to seed.adult18Plus,
                                    "moderationStatus" to "active",
                                    "reportCount" to 0L,
                                    "saveCount" to 0L,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }
                }
                batch.update(
                    userRef,
                    mapOf(
                        "hasSeededStarterPins" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDocPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        safeModeEnabled: Boolean? = null,
        allowAdult18Plus: Boolean? = null,
        ageVerified18Plus: Boolean? = null,
        devModerationAlertsEnabled: Boolean? = null,
        darkThemeMode: String? = null,
        displayName: String? = null,
        bio: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (safeModeEnabled != null) updates["safeModeEnabled"] = safeModeEnabled
            if (allowAdult18Plus != null) updates["allowAdult18Plus"] = allowAdult18Plus
            if (ageVerified18Plus != null) updates["ageVerified18Plus"] = ageVerified18Plus
            if (devModerationAlertsEnabled != null) updates["devModerationAlertsEnabled"] = devModerationAlertsEnabled
            if (darkThemeMode != null && darkThemeMode in setOf("system", "light", "dark")) {
                updates["darkThemeMode"] = darkThemeMode
            }
            if (!displayName.isNullOrBlank()) {
                updates["displayName"] = displayName.trim().take(60)
            }
            if (bio != null) {
                updates["bio"] = bio.trim().take(240)
            }
            db.collection("users").document(activeUid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createBoard(
        title: String,
        description: String,
        secretBoard: Boolean
    ): Result<Board> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val cleanTitle = title.trim().take(60)
        require(cleanTitle.isNotEmpty()) { "Nama papan tidak boleh kosong." }
        val boardId = "board_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "users/$uid/boards/$boardId"
        return try {
            val activeUid = requireUserId()
            val cleanDesc = description.trim().take(200)
            val payload = mutableMapOf<String, Any>(
                "userId" to activeUid,
                "title" to cleanTitle,
                "secretBoard" to secretBoard,
                "pinCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanDesc.isNotEmpty()) {
                payload["description"] = cleanDesc
            }
            db.collection("users").document(activeUid).collection("boards")
                .document(boardId)
                .set(payload)
                .await()
            Result.success(
                Board(
                    id = boardId,
                    userId = activeUid,
                    title = cleanTitle,
                    description = cleanDesc.ifEmpty { null },
                    secretBoard = secretBoard,
                    pinCount = 0L
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun savePinToBoard(pin: Pin, board: Board): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val savedId = "${board.id}_${pin.id}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val path = "users/$uid/saved_pins/$savedId"
        return try {
            val activeUid = requireUserId()
            val savedRef = db.collection("users").document(activeUid)
                .collection("saved_pins").document(savedId)
            val existingSaved = savedRef.get().await()
            if (existingSaved.exists()) {
                return Result.success(Unit)
            }

            val batch = db.batch()
            batch.set(
                savedRef,
                mapOf(
                    "userId" to activeUid,
                    "pinId" to pin.id,
                    "boardId" to board.id,
                    "title" to pin.title.take(120),
                    "authorName" to pin.authorName.take(60),
                    "imageSourceType" to pin.imageSourceType,
                    "imageRef" to pin.imageRef,
                    "aspectRatio" to pin.aspectRatio.coerceIn(0.4, 2.5),
                    "sensitive" to pin.sensitive,
                    "adult18Plus" to pin.adult18Plus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val boardRef = db.collection("users").document(activeUid)
                .collection("boards").document(board.id)
            batch.update(
                boardRef,
                mapOf(
                    "pinCount" to FieldValue.increment(1),
                    "coverDrawableKey" to pin.imageRef.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (pin.moderationStatus == "active") {
                val pinRef = db.collection("pins").document(pin.id)
                batch.update(
                    pinRef,
                    mapOf(
                        "saveCount" to FieldValue.increment(1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeSavedPin(savedPin: SavedPin): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uid/saved_pins/${savedPin.id}"
        return try {
            val activeUid = requireUserId()
            val batch = db.batch()
            val savedRef = db.collection("users").document(activeUid)
                .collection("saved_pins").document(savedPin.id)
            batch.delete(savedRef)

            val boardRef = db.collection("users").document(activeUid)
                .collection("boards").document(savedPin.boardId)
            val boardSnap = boardRef.get().await()
            if (boardSnap.exists()) {
                val count = boardSnap.getLong("pinCount") ?: 0L
                if (count > 0L) {
                    batch.update(
                        boardRef,
                        mapOf(
                            "pinCount" to FieldValue.increment(-1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createPinFromPhotoPicker(
        context: Context,
        imageUri: Uri,
        title: String,
        description: String,
        category: String,
        tagsRaw: String,
        sensitive: Boolean,
        adult18Plus: Boolean,
        authorName: String,
        authorPhotoUrl: String?
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val pinId = "pin_${UUID.randomUUID().toString().replace("-", "").take(18)}"
        val path = "pins/$pinId"
        return try {
            val activeUid = requireUserId()
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Judul pin wajib diisi." }

            val (savedFileName, aspectRatio) = savePickedImageToInternalStorage(context, imageUri, pinId)
            val tags = tagsRaw.split(",", " ")
                .map { it.trim().removePrefix("#").lowercase() }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(10)

            val payload = mapOf(
                "authorId" to activeUid,
                "authorName" to authorName.ifBlank { "Kreator" }.take(60),
                "authorPhotoUrl" to authorPhotoUrl?.take(600),
                "title" to cleanTitle,
                "description" to description.trim().take(600),
                "category" to category.ifBlank { "Ilustrasi" }.take(40),
                "tags" to tags,
                "imageSourceType" to "local_file",
                "imageRef" to savedFileName,
                "accentColorHex" to "#E60023",
                "aspectRatio" to aspectRatio.coerceIn(0.4, 2.5),
                "sensitive" to (sensitive || adult18Plus),
                "adult18Plus" to adult18Plus,
                "moderationStatus" to "active",
                "reportCount" to 0L,
                "saveCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            db.collection("pins").document(pinId).set(payload).await()
            Result.success(pinId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private suspend fun savePickedImageToInternalStorage(
        context: Context,
        uri: Uri,
        pinId: String
    ): Pair<String, Double> = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        val origW = boundsOptions.outWidth.coerceAtLeast(1)
        val origH = boundsOptions.outHeight.coerceAtLeast(1)
        val aspectRatio = (origW.toDouble() / origH.toDouble()).coerceIn(0.45, 2.2)

        var sampleSize = 1
        while (origW / sampleSize > 1280 || origH / sampleSize > 1600) {
            sampleSize *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: throw IllegalStateException("Gagal membaca gambar dari Photo Picker.")

        val dir = File(context.filesDir, "pin_uploads").apply { mkdirs() }
        val fileName = "$pinId.jpg"
        val outFile = File(dir, fileName)
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 86, fos)
        }
        bitmap.recycle()
        fileName to aspectRatio
    }

    suspend fun reportAndQuarantinePin(
        pin: Pin,
        reason: String,
        details: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "reports/$reportId"
        return try {
            val activeUid = requireUserId()
            val email = auth.currentUser?.email ?: ""
            val cleanReason = reason.trim().ifBlank { "Konten Perlu Tinjauan" }.take(60)
            val cleanDetails = details.trim().take(400)

            val batch = db.batch()
            val reportRef = db.collection("reports").document(reportId)
            batch.set(
                reportRef,
                mapOf(
                    "pinId" to pin.id,
                    "pinTitle" to pin.title.ifBlank { "Tanpa Judul" }.take(120),
                    "pinAuthorId" to pin.authorId,
                    "pinImageSourceType" to pin.imageSourceType,
                    "pinImageRef" to pin.imageRef,
                    "reporterId" to activeUid,
                    "reporterEmail" to email.take(160),
                    "reason" to cleanReason,
                    "details" to cleanDetails,
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (pin.moderationStatus == "active") {
                val pinRef = db.collection("pins").document(pin.id)
                batch.update(
                    pinRef,
                    mapOf(
                        "moderationStatus" to "quarantined",
                        "reportCount" to FieldValue.increment(1),
                        "lastReportedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val logRef = db.collection("moderation_logs").document(logId)
            batch.set(
                logRef,
                mapOf(
                    "pinId" to pin.id,
                    "pinTitle" to pin.title.ifBlank { "Tanpa Judul" }.take(120),
                    "action" to "auto_quarantined",
                    "actorId" to activeUid,
                    "actorEmail" to email.take(160),
                    "reason" to cleanReason,
                    "readByDev" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun restoreQuarantinedPin(
        pinId: String,
        pinTitle: String,
        reportId: String?
    ): Result<Unit> {
        val path = "pins/$pinId"
        return try {
            val adminUid = requireUserId()
            val adminEmail = auth.currentUser?.email ?: AuthConstants.DEVELOPER_ADMIN_EMAIL
            val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(16)}"

            val batch = db.batch()
            val pinRef = db.collection("pins").document(pinId)
            batch.update(
                pinRef,
                mapOf(
                    "moderationStatus" to "active",
                    "reportCount" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (!reportId.isNullOrBlank()) {
                val reportRef = db.collection("reports").document(reportId)
                batch.update(
                    reportRef,
                    mapOf(
                        "status" to "restored",
                        "reviewedByEmail" to adminEmail.take(160),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val logRef = db.collection("moderation_logs").document(logId)
            batch.set(
                logRef,
                mapOf(
                    "pinId" to pinId,
                    "pinTitle" to pinTitle.ifBlank { "Pin Dipulihkan" }.take(120),
                    "action" to "restored",
                    "actorId" to adminUid,
                    "actorEmail" to adminEmail.take(160),
                    "reason" to "Dipulihkan oleh developer setelah tinjauan",
                    "readByDev" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun permanentlyDeletePin(
        pinId: String,
        pinTitle: String,
        reportId: String?
    ): Result<Unit> {
        val path = "pins/$pinId"
        return try {
            val adminUid = requireUserId()
            val adminEmail = auth.currentUser?.email ?: AuthConstants.DEVELOPER_ADMIN_EMAIL
            val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(16)}"

            val batch = db.batch()
            val pinRef = db.collection("pins").document(pinId)
            batch.delete(pinRef)

            if (!reportId.isNullOrBlank()) {
                val reportRef = db.collection("reports").document(reportId)
                batch.update(
                    reportRef,
                    mapOf(
                        "status" to "deleted_pin",
                        "reviewedByEmail" to adminEmail.take(160),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val logRef = db.collection("moderation_logs").document(logId)
            batch.set(
                logRef,
                mapOf(
                    "pinId" to pinId,
                    "pinTitle" to pinTitle.ifBlank { "Pin Dihapus" }.take(120),
                    "action" to "permanently_deleted",
                    "actorId" to adminUid,
                    "actorEmail" to adminEmail.take(160),
                    "reason" to "Dihapus permanen oleh developer",
                    "readByDev" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun markModerationLogRead(logId: String): Result<Unit> {
        val path = "moderation_logs/$logId"
        return try {
            requireUserId()
            db.collection("moderation_logs").document(logId).update(
                mapOf(
                    "readByDev" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
