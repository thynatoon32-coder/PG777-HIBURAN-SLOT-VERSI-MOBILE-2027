package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.model.TransactionDirection
import com.example.model.TransactionItem
import com.example.model.TransactionType
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "registered_accounts")
data class AccountEntity(
    @PrimaryKey val usernameKey: String,
    val displayUsername: String,
    val userId: String,
    val passwordHash: String,
    val passwordSalt: String,
    val pinHash: String,
    val pinSalt: String,
    val paymentType: String,
    val paymentProvider: String,
    val accountNumber: String,
    val accountHolder: String,
    val isPaymentBound: Boolean = true,
    val balance: Long = 0L,
    val failedAttempts: Int = 0,
    val lockoutUntilMillis: Long = 0L,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "account_transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val ownerUsernameKey: String,
    val typeName: String,
    val directionName: String,
    val title: String,
    val amount: Long,
    val statusNote: String,
    val timestampMillis: Long
) {
    fun toDomain(): TransactionItem {
        val type = runCatching { TransactionType.valueOf(typeName) }.getOrDefault(TransactionType.GAME)
        val dir = runCatching { TransactionDirection.valueOf(directionName) }.getOrDefault(TransactionDirection.NEUTRAL)
        return TransactionItem(
            id = id,
            type = type,
            direction = dir,
            title = title,
            amount = amount,
            statusNote = statusNote,
            timestampMillis = timestampMillis
        )
    }

    companion object {
        fun fromDomain(ownerKey: String, tx: TransactionItem): TransactionEntity {
            return TransactionEntity(
                id = tx.id,
                ownerUsernameKey = ownerKey,
                typeName = tx.type.name,
                directionName = tx.direction.name,
                title = tx.title,
                amount = tx.amount,
                statusNote = tx.statusNote,
                timestampMillis = tx.timestampMillis
            )
        }
    }
}

@Dao
interface AccountDao {
    @Query("SELECT * FROM registered_accounts WHERE usernameKey = :usernameKey LIMIT 1")
    suspend fun findByUsernameKey(usernameKey: String): AccountEntity?

    @Query("SELECT * FROM registered_accounts ORDER BY createdAtMillis DESC")
    fun observeAllAccounts(): Flow<List<AccountEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: AccountEntity)

    @Update
    suspend fun updateAccount(account: AccountEntity)

    @Query("UPDATE registered_accounts SET balance = :newBalance WHERE usernameKey = :usernameKey")
    suspend fun updateBalance(usernameKey: String, newBalance: Long)

    @Query("UPDATE registered_accounts SET pinHash = :pinHash, pinSalt = :pinSalt WHERE usernameKey = :usernameKey")
    suspend fun updatePinHash(usernameKey: String, pinHash: String, pinSalt: String)

    @Query("UPDATE registered_accounts SET failedAttempts = :attempts, lockoutUntilMillis = :lockoutUntil WHERE usernameKey = :usernameKey")
    suspend fun updateLockout(usernameKey: String, attempts: Int, lockoutUntil: Long)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM account_transactions WHERE ownerUsernameKey = :ownerKey ORDER BY timestampMillis DESC LIMIT 60")
    suspend fun getTransactionsForOwner(ownerKey: String): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: TransactionEntity)
}

@Database(
    entities = [AccountEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ArcadeDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: ArcadeDatabase? = null

        fun getInstance(context: Context): ArcadeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArcadeDatabase::class.java,
                    "pg77_e88_secure.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class SecureAccountRepository(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao
) {
    val allAccounts: Flow<List<AccountEntity>> = accountDao.observeAllAccounts()

    suspend fun getAccount(username: String): AccountEntity? {
        return accountDao.findByUsernameKey(username.trim().lowercase())
    }

    suspend fun createBoundAccount(account: AccountEntity) {
        accountDao.insertAccount(account)
    }

    suspend fun updateBalance(usernameKey: String, newBalance: Long) {
        accountDao.updateBalance(usernameKey, newBalance)
    }

    suspend fun updatePin(usernameKey: String, newPinHash: String, newPinSalt: String) {
        accountDao.updatePinHash(usernameKey, newPinHash, newPinSalt)
    }

    suspend fun updateLockout(usernameKey: String, attempts: Int, lockoutUntilMillis: Long) {
        accountDao.updateLockout(usernameKey, attempts, lockoutUntilMillis)
    }

    suspend fun getTransactions(usernameKey: String): List<TransactionItem> {
        return transactionDao.getTransactionsForOwner(usernameKey).map { it.toDomain() }
    }

    suspend fun recordTransaction(usernameKey: String, tx: TransactionItem) {
        transactionDao.insertTransaction(TransactionEntity.fromDomain(usernameKey, tx))
    }
}
