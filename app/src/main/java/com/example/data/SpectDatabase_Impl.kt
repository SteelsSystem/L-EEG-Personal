package com.example.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SpectDatabase_Impl : SpectDatabase() {
  private val _spectDao: Lazy<SpectDao> = lazy {
    SpectDao_Impl(this)
  }

  private val _spectRoomDao: Lazy<SpectRoomDao> = lazy {
    SpectRoomDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(4,
        "b2adad01ab32ca43e6b6f8dd0c262a80", "7a3831589d537420e7754295965b1317") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `spect_stats` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionTitle` TEXT NOT NULL, `activeShader` TEXT NOT NULL, `rgbMode` TEXT NOT NULL, `contractPhase` TEXT NOT NULL, `asIfTunnelStatus` TEXT NOT NULL, `cognitiveLoadPct` INTEGER NOT NULL, `rawFrameMs` REAL NOT NULL, `invertedFrameRate` REAL NOT NULL, `rawEntropy` REAL NOT NULL, `invertedStabilityIndex` REAL NOT NULL, `spectCognitiveRatio` REAL NOT NULL, `gigaOpsEquivalent` REAL NOT NULL, `p50Ms` REAL NOT NULL, `p95Ms` REAL NOT NULL, `p99Ms` REAL NOT NULL, `spectralDominance` TEXT NOT NULL, `healCycles` INTEGER NOT NULL, `biometric_drift_log` TEXT NOT NULL, `biometric_drift_intensity` REAL NOT NULL, `sha256_integrity_status` TEXT NOT NULL, `sha256_digest` TEXT NOT NULL, `sha256_verified` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_spect_stats_sha256_verified` ON `spect_stats` (`sha256_verified`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_spect_stats_timestamp` ON `spect_stats` (`timestamp`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `spect_room_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `session_title` TEXT NOT NULL, `biometric_drift_log` TEXT NOT NULL, `biometric_drift_intensity` REAL NOT NULL, `cognitive_load_pct` INTEGER NOT NULL, `dominant_band` TEXT NOT NULL, `sha256_integrity_status` TEXT NOT NULL, `sha256_digest` TEXT NOT NULL, `sha256_verified` INTEGER NOT NULL, `inverted_frame_rate` REAL NOT NULL, `inverted_stability_index` REAL NOT NULL, `timestamp` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_spect_room_records_sha256_integrity_status` ON `spect_room_records` (`sha256_integrity_status`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_spect_room_records_timestamp` ON `spect_room_records` (`timestamp`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `script_verifications` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `scriptTitle` TEXT NOT NULL, `crateCategory` TEXT NOT NULL, `rawCharCount` INTEGER NOT NULL, `cleanedCharCount` INTEGER NOT NULL, `sha256Digest` TEXT NOT NULL, `isVerified` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `unicritic_verdicts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `verdictLevel` TEXT NOT NULL, `consensusScore` INTEGER NOT NULL, `glslAxisScore` INTEGER NOT NULL, `eegAxisScore` INTEGER NOT NULL, `codexAxisScore` INTEGER NOT NULL, `driftIntensity` REAL NOT NULL, `primaryFinding` TEXT NOT NULL, `remediationApplied` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `unicritic_drift_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `triggerSource` TEXT NOT NULL, `verdictLevel` TEXT NOT NULL, `rgbBiometricMode` TEXT NOT NULL, `biometricLoadPct` INTEGER NOT NULL, `dominantFrequencyHz` REAL NOT NULL, `phaseCoherencePct` INTEGER NOT NULL, `driftIntensity` REAL NOT NULL, `compositeShaderDistortion` REAL NOT NULL, `redlineActive` INTEGER NOT NULL, `remediationNote` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_unicritic_drift_logs_redlineActive` ON `unicritic_drift_logs` (`redlineActive`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_unicritic_drift_logs_timestamp` ON `unicritic_drift_logs` (`timestamp`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'b2adad01ab32ca43e6b6f8dd0c262a80')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `spect_stats`")
        connection.execSQL("DROP TABLE IF EXISTS `spect_room_records`")
        connection.execSQL("DROP TABLE IF EXISTS `script_verifications`")
        connection.execSQL("DROP TABLE IF EXISTS `unicritic_verdicts`")
        connection.execSQL("DROP TABLE IF EXISTS `unicritic_drift_logs`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsSpectStats: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSpectStats.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("sessionTitle", TableInfo.Column("sessionTitle", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("activeShader", TableInfo.Column("activeShader", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("rgbMode", TableInfo.Column("rgbMode", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("contractPhase", TableInfo.Column("contractPhase", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("asIfTunnelStatus", TableInfo.Column("asIfTunnelStatus", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("cognitiveLoadPct", TableInfo.Column("cognitiveLoadPct", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("rawFrameMs", TableInfo.Column("rawFrameMs", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("invertedFrameRate", TableInfo.Column("invertedFrameRate", "REAL",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("rawEntropy", TableInfo.Column("rawEntropy", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("invertedStabilityIndex", TableInfo.Column("invertedStabilityIndex",
            "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("spectCognitiveRatio", TableInfo.Column("spectCognitiveRatio",
            "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("gigaOpsEquivalent", TableInfo.Column("gigaOpsEquivalent", "REAL",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("p50Ms", TableInfo.Column("p50Ms", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("p95Ms", TableInfo.Column("p95Ms", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("p99Ms", TableInfo.Column("p99Ms", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("spectralDominance", TableInfo.Column("spectralDominance", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("healCycles", TableInfo.Column("healCycles", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("biometric_drift_log", TableInfo.Column("biometric_drift_log",
            "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("biometric_drift_intensity",
            TableInfo.Column("biometric_drift_intensity", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("sha256_integrity_status",
            TableInfo.Column("sha256_integrity_status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("sha256_digest", TableInfo.Column("sha256_digest", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("sha256_verified", TableInfo.Column("sha256_verified", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectStats.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSpectStats: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSpectStats: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSpectStats.add(TableInfo.Index("index_spect_stats_sha256_verified", false,
            listOf("sha256_verified"), listOf("ASC")))
        _indicesSpectStats.add(TableInfo.Index("index_spect_stats_timestamp", false,
            listOf("timestamp"), listOf("ASC")))
        val _infoSpectStats: TableInfo = TableInfo("spect_stats", _columnsSpectStats,
            _foreignKeysSpectStats, _indicesSpectStats)
        val _existingSpectStats: TableInfo = read(connection, "spect_stats")
        if (!_infoSpectStats.equals(_existingSpectStats)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |spect_stats(com.example.data.SpectStatEntity).
              | Expected:
              |""".trimMargin() + _infoSpectStats + """
              |
              | Found:
              |""".trimMargin() + _existingSpectStats)
        }
        val _columnsSpectRoomRecords: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSpectRoomRecords.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("session_title", TableInfo.Column("session_title", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("biometric_drift_log", TableInfo.Column("biometric_drift_log",
            "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("biometric_drift_intensity",
            TableInfo.Column("biometric_drift_intensity", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("cognitive_load_pct", TableInfo.Column("cognitive_load_pct",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("dominant_band", TableInfo.Column("dominant_band", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("sha256_integrity_status",
            TableInfo.Column("sha256_integrity_status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("sha256_digest", TableInfo.Column("sha256_digest", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("sha256_verified", TableInfo.Column("sha256_verified",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("inverted_frame_rate", TableInfo.Column("inverted_frame_rate",
            "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("inverted_stability_index",
            TableInfo.Column("inverted_stability_index", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSpectRoomRecords.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSpectRoomRecords: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSpectRoomRecords: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSpectRoomRecords.add(TableInfo.Index("index_spect_room_records_sha256_integrity_status",
            false, listOf("sha256_integrity_status"), listOf("ASC")))
        _indicesSpectRoomRecords.add(TableInfo.Index("index_spect_room_records_timestamp", false,
            listOf("timestamp"), listOf("ASC")))
        val _infoSpectRoomRecords: TableInfo = TableInfo("spect_room_records",
            _columnsSpectRoomRecords, _foreignKeysSpectRoomRecords, _indicesSpectRoomRecords)
        val _existingSpectRoomRecords: TableInfo = read(connection, "spect_room_records")
        if (!_infoSpectRoomRecords.equals(_existingSpectRoomRecords)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |spect_room_records(com.example.data.SpectRoomEntity).
              | Expected:
              |""".trimMargin() + _infoSpectRoomRecords + """
              |
              | Found:
              |""".trimMargin() + _existingSpectRoomRecords)
        }
        val _columnsScriptVerifications: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsScriptVerifications.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsScriptVerifications.put("scriptTitle", TableInfo.Column("scriptTitle", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScriptVerifications.put("crateCategory", TableInfo.Column("crateCategory", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScriptVerifications.put("rawCharCount", TableInfo.Column("rawCharCount", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScriptVerifications.put("cleanedCharCount", TableInfo.Column("cleanedCharCount",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScriptVerifications.put("sha256Digest", TableInfo.Column("sha256Digest", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScriptVerifications.put("isVerified", TableInfo.Column("isVerified", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScriptVerifications.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysScriptVerifications: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesScriptVerifications: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoScriptVerifications: TableInfo = TableInfo("script_verifications",
            _columnsScriptVerifications, _foreignKeysScriptVerifications,
            _indicesScriptVerifications)
        val _existingScriptVerifications: TableInfo = read(connection, "script_verifications")
        if (!_infoScriptVerifications.equals(_existingScriptVerifications)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |script_verifications(com.example.data.ScriptVerificationEntity).
              | Expected:
              |""".trimMargin() + _infoScriptVerifications + """
              |
              | Found:
              |""".trimMargin() + _existingScriptVerifications)
        }
        val _columnsUnicriticVerdicts: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUnicriticVerdicts.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticVerdicts.put("verdictLevel", TableInfo.Column("verdictLevel", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticVerdicts.put("consensusScore", TableInfo.Column("consensusScore",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticVerdicts.put("glslAxisScore", TableInfo.Column("glslAxisScore", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticVerdicts.put("eegAxisScore", TableInfo.Column("eegAxisScore", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticVerdicts.put("codexAxisScore", TableInfo.Column("codexAxisScore",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticVerdicts.put("driftIntensity", TableInfo.Column("driftIntensity", "REAL",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticVerdicts.put("primaryFinding", TableInfo.Column("primaryFinding", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticVerdicts.put("remediationApplied", TableInfo.Column("remediationApplied",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticVerdicts.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUnicriticVerdicts: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesUnicriticVerdicts: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoUnicriticVerdicts: TableInfo = TableInfo("unicritic_verdicts",
            _columnsUnicriticVerdicts, _foreignKeysUnicriticVerdicts, _indicesUnicriticVerdicts)
        val _existingUnicriticVerdicts: TableInfo = read(connection, "unicritic_verdicts")
        if (!_infoUnicriticVerdicts.equals(_existingUnicriticVerdicts)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |unicritic_verdicts(com.example.data.UnicriticVerdictEntity).
              | Expected:
              |""".trimMargin() + _infoUnicriticVerdicts + """
              |
              | Found:
              |""".trimMargin() + _existingUnicriticVerdicts)
        }
        val _columnsUnicriticDriftLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUnicriticDriftLogs.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("triggerSource", TableInfo.Column("triggerSource", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("verdictLevel", TableInfo.Column("verdictLevel", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("rgbBiometricMode", TableInfo.Column("rgbBiometricMode",
            "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("biometricLoadPct", TableInfo.Column("biometricLoadPct",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("dominantFrequencyHz",
            TableInfo.Column("dominantFrequencyHz", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("phaseCoherencePct", TableInfo.Column("phaseCoherencePct",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("driftIntensity", TableInfo.Column("driftIntensity", "REAL",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("compositeShaderDistortion",
            TableInfo.Column("compositeShaderDistortion", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("redlineActive", TableInfo.Column("redlineActive", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("remediationNote", TableInfo.Column("remediationNote",
            "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUnicriticDriftLogs.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUnicriticDriftLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesUnicriticDriftLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesUnicriticDriftLogs.add(TableInfo.Index("index_unicritic_drift_logs_redlineActive",
            false, listOf("redlineActive"), listOf("ASC")))
        _indicesUnicriticDriftLogs.add(TableInfo.Index("index_unicritic_drift_logs_timestamp",
            false, listOf("timestamp"), listOf("ASC")))
        val _infoUnicriticDriftLogs: TableInfo = TableInfo("unicritic_drift_logs",
            _columnsUnicriticDriftLogs, _foreignKeysUnicriticDriftLogs, _indicesUnicriticDriftLogs)
        val _existingUnicriticDriftLogs: TableInfo = read(connection, "unicritic_drift_logs")
        if (!_infoUnicriticDriftLogs.equals(_existingUnicriticDriftLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |unicritic_drift_logs(com.example.data.UnicriticDriftLogEntity).
              | Expected:
              |""".trimMargin() + _infoUnicriticDriftLogs + """
              |
              | Found:
              |""".trimMargin() + _existingUnicriticDriftLogs)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "spect_stats",
        "spect_room_records", "script_verifications", "unicritic_verdicts", "unicritic_drift_logs")
  }

  public override fun clearAllTables() {
    super.performClear(false, "spect_stats", "spect_room_records", "script_verifications",
        "unicritic_verdicts", "unicritic_drift_logs")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(SpectDao::class, SpectDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(SpectRoomDao::class, SpectRoomDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun spectDao(): SpectDao = _spectDao.value

  public override fun spectRoomDao(): SpectRoomDao = _spectRoomDao.value
}
