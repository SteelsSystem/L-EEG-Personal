package com.example.`data`

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import kotlin.Boolean
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SpectRoomDao_Impl(
  __db: RoomDatabase,
) : SpectRoomDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSpectStatEntity: EntityInsertAdapter<SpectStatEntity>

  private val __insertAdapterOfSpectRoomEntity: EntityInsertAdapter<SpectRoomEntity>

  private val __insertAdapterOfScriptVerificationEntity:
      EntityInsertAdapter<ScriptVerificationEntity>

  private val __insertAdapterOfUnicriticVerdictEntity: EntityInsertAdapter<UnicriticVerdictEntity>

  private val __insertAdapterOfUnicriticDriftLogEntity: EntityInsertAdapter<UnicriticDriftLogEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSpectStatEntity = object : EntityInsertAdapter<SpectStatEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `spect_stats` (`id`,`sessionTitle`,`activeShader`,`rgbMode`,`contractPhase`,`asIfTunnelStatus`,`cognitiveLoadPct`,`rawFrameMs`,`invertedFrameRate`,`rawEntropy`,`invertedStabilityIndex`,`spectCognitiveRatio`,`gigaOpsEquivalent`,`p50Ms`,`p95Ms`,`p99Ms`,`spectralDominance`,`healCycles`,`biometric_drift_log`,`biometric_drift_intensity`,`sha256_integrity_status`,`sha256_digest`,`sha256_verified`,`timestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SpectStatEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.sessionTitle)
        statement.bindText(3, entity.activeShader)
        statement.bindText(4, entity.rgbMode)
        statement.bindText(5, entity.contractPhase)
        statement.bindText(6, entity.asIfTunnelStatus)
        statement.bindLong(7, entity.cognitiveLoadPct.toLong())
        statement.bindDouble(8, entity.rawFrameMs.toDouble())
        statement.bindDouble(9, entity.invertedFrameRate.toDouble())
        statement.bindDouble(10, entity.rawEntropy.toDouble())
        statement.bindDouble(11, entity.invertedStabilityIndex.toDouble())
        statement.bindDouble(12, entity.spectCognitiveRatio.toDouble())
        statement.bindDouble(13, entity.gigaOpsEquivalent.toDouble())
        statement.bindDouble(14, entity.p50Ms.toDouble())
        statement.bindDouble(15, entity.p95Ms.toDouble())
        statement.bindDouble(16, entity.p99Ms.toDouble())
        statement.bindText(17, entity.spectralDominance)
        statement.bindLong(18, entity.healCycles.toLong())
        statement.bindText(19, entity.biometricDriftLog)
        statement.bindDouble(20, entity.biometricDriftIntensity.toDouble())
        statement.bindText(21, entity.sha256IntegrityStatus)
        statement.bindText(22, entity.sha256Digest)
        val _tmp: Int = if (entity.sha256Verified) 1 else 0
        statement.bindLong(23, _tmp.toLong())
        statement.bindLong(24, entity.timestamp)
      }
    }
    this.__insertAdapterOfSpectRoomEntity = object : EntityInsertAdapter<SpectRoomEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `spect_room_records` (`id`,`session_title`,`biometric_drift_log`,`biometric_drift_intensity`,`cognitive_load_pct`,`dominant_band`,`sha256_integrity_status`,`sha256_digest`,`sha256_verified`,`inverted_frame_rate`,`inverted_stability_index`,`timestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SpectRoomEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.sessionTitle)
        statement.bindText(3, entity.biometricDriftLog)
        statement.bindDouble(4, entity.biometricDriftIntensity.toDouble())
        statement.bindLong(5, entity.cognitiveLoadPct.toLong())
        statement.bindText(6, entity.dominantBand)
        statement.bindText(7, entity.sha256IntegrityStatus)
        statement.bindText(8, entity.sha256Digest)
        val _tmp: Int = if (entity.sha256Verified) 1 else 0
        statement.bindLong(9, _tmp.toLong())
        statement.bindDouble(10, entity.invertedFrameRate.toDouble())
        statement.bindDouble(11, entity.invertedStabilityIndex.toDouble())
        statement.bindLong(12, entity.timestamp)
      }
    }
    this.__insertAdapterOfScriptVerificationEntity = object :
        EntityInsertAdapter<ScriptVerificationEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `script_verifications` (`id`,`scriptTitle`,`crateCategory`,`rawCharCount`,`cleanedCharCount`,`sha256Digest`,`isVerified`,`timestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ScriptVerificationEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.scriptTitle)
        statement.bindText(3, entity.crateCategory)
        statement.bindLong(4, entity.rawCharCount.toLong())
        statement.bindLong(5, entity.cleanedCharCount.toLong())
        statement.bindText(6, entity.sha256Digest)
        val _tmp: Int = if (entity.isVerified) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindLong(8, entity.timestamp)
      }
    }
    this.__insertAdapterOfUnicriticVerdictEntity = object :
        EntityInsertAdapter<UnicriticVerdictEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `unicritic_verdicts` (`id`,`verdictLevel`,`consensusScore`,`glslAxisScore`,`eegAxisScore`,`codexAxisScore`,`driftIntensity`,`primaryFinding`,`remediationApplied`,`timestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: UnicriticVerdictEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.verdictLevel)
        statement.bindLong(3, entity.consensusScore.toLong())
        statement.bindLong(4, entity.glslAxisScore.toLong())
        statement.bindLong(5, entity.eegAxisScore.toLong())
        statement.bindLong(6, entity.codexAxisScore.toLong())
        statement.bindDouble(7, entity.driftIntensity.toDouble())
        statement.bindText(8, entity.primaryFinding)
        val _tmp: Int = if (entity.remediationApplied) 1 else 0
        statement.bindLong(9, _tmp.toLong())
        statement.bindLong(10, entity.timestamp)
      }
    }
    this.__insertAdapterOfUnicriticDriftLogEntity = object :
        EntityInsertAdapter<UnicriticDriftLogEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `unicritic_drift_logs` (`id`,`triggerSource`,`verdictLevel`,`rgbBiometricMode`,`biometricLoadPct`,`dominantFrequencyHz`,`phaseCoherencePct`,`driftIntensity`,`compositeShaderDistortion`,`redlineActive`,`remediationNote`,`timestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: UnicriticDriftLogEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.triggerSource)
        statement.bindText(3, entity.verdictLevel)
        statement.bindText(4, entity.rgbBiometricMode)
        statement.bindLong(5, entity.biometricLoadPct.toLong())
        statement.bindDouble(6, entity.dominantFrequencyHz.toDouble())
        statement.bindLong(7, entity.phaseCoherencePct.toLong())
        statement.bindDouble(8, entity.driftIntensity.toDouble())
        statement.bindDouble(9, entity.compositeShaderDistortion.toDouble())
        val _tmp: Int = if (entity.redlineActive) 1 else 0
        statement.bindLong(10, _tmp.toLong())
        statement.bindText(11, entity.remediationNote)
        statement.bindLong(12, entity.timestamp)
      }
    }
  }

  public override suspend fun insertSpectStat(stat: SpectStatEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfSpectStatEntity.insert(_connection, stat)
  }

  public override suspend fun insertSpectRoomRecord(record: SpectRoomEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSpectRoomEntity.insert(_connection, record)
  }

  public override suspend fun insertVerification(verification: ScriptVerificationEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfScriptVerificationEntity.insert(_connection, verification)
  }

  public override suspend fun insertUnicriticVerdict(verdict: UnicriticVerdictEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfUnicriticVerdictEntity.insert(_connection, verdict)
  }

  public override suspend fun insertUnicriticDriftLog(driftLog: UnicriticDriftLogEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfUnicriticDriftLogEntity.insert(_connection, driftLog)
  }

  public override suspend fun insertBiometricVerdictAndDriftLog(verdict: UnicriticVerdictEntity,
      driftLog: UnicriticDriftLogEntity): Unit = performInTransactionSuspending(__db) {
    super@SpectRoomDao_Impl.insertBiometricVerdictAndDriftLog(verdict, driftLog)
  }

  public override fun getAllSpectStats(): Flow<List<SpectStatEntity>> {
    val _sql: String = "SELECT * FROM spect_stats ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("spect_stats")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionTitle: Int = getColumnIndexOrThrow(_stmt, "sessionTitle")
        val _columnIndexOfActiveShader: Int = getColumnIndexOrThrow(_stmt, "activeShader")
        val _columnIndexOfRgbMode: Int = getColumnIndexOrThrow(_stmt, "rgbMode")
        val _columnIndexOfContractPhase: Int = getColumnIndexOrThrow(_stmt, "contractPhase")
        val _columnIndexOfAsIfTunnelStatus: Int = getColumnIndexOrThrow(_stmt, "asIfTunnelStatus")
        val _columnIndexOfCognitiveLoadPct: Int = getColumnIndexOrThrow(_stmt, "cognitiveLoadPct")
        val _columnIndexOfRawFrameMs: Int = getColumnIndexOrThrow(_stmt, "rawFrameMs")
        val _columnIndexOfInvertedFrameRate: Int = getColumnIndexOrThrow(_stmt, "invertedFrameRate")
        val _columnIndexOfRawEntropy: Int = getColumnIndexOrThrow(_stmt, "rawEntropy")
        val _columnIndexOfInvertedStabilityIndex: Int = getColumnIndexOrThrow(_stmt,
            "invertedStabilityIndex")
        val _columnIndexOfSpectCognitiveRatio: Int = getColumnIndexOrThrow(_stmt,
            "spectCognitiveRatio")
        val _columnIndexOfGigaOpsEquivalent: Int = getColumnIndexOrThrow(_stmt, "gigaOpsEquivalent")
        val _columnIndexOfP50Ms: Int = getColumnIndexOrThrow(_stmt, "p50Ms")
        val _columnIndexOfP95Ms: Int = getColumnIndexOrThrow(_stmt, "p95Ms")
        val _columnIndexOfP99Ms: Int = getColumnIndexOrThrow(_stmt, "p99Ms")
        val _columnIndexOfSpectralDominance: Int = getColumnIndexOrThrow(_stmt, "spectralDominance")
        val _columnIndexOfHealCycles: Int = getColumnIndexOrThrow(_stmt, "healCycles")
        val _columnIndexOfBiometricDriftLog: Int = getColumnIndexOrThrow(_stmt,
            "biometric_drift_log")
        val _columnIndexOfBiometricDriftIntensity: Int = getColumnIndexOrThrow(_stmt,
            "biometric_drift_intensity")
        val _columnIndexOfSha256IntegrityStatus: Int = getColumnIndexOrThrow(_stmt,
            "sha256_integrity_status")
        val _columnIndexOfSha256Digest: Int = getColumnIndexOrThrow(_stmt, "sha256_digest")
        val _columnIndexOfSha256Verified: Int = getColumnIndexOrThrow(_stmt, "sha256_verified")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<SpectStatEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SpectStatEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSessionTitle: String
          _tmpSessionTitle = _stmt.getText(_columnIndexOfSessionTitle)
          val _tmpActiveShader: String
          _tmpActiveShader = _stmt.getText(_columnIndexOfActiveShader)
          val _tmpRgbMode: String
          _tmpRgbMode = _stmt.getText(_columnIndexOfRgbMode)
          val _tmpContractPhase: String
          _tmpContractPhase = _stmt.getText(_columnIndexOfContractPhase)
          val _tmpAsIfTunnelStatus: String
          _tmpAsIfTunnelStatus = _stmt.getText(_columnIndexOfAsIfTunnelStatus)
          val _tmpCognitiveLoadPct: Int
          _tmpCognitiveLoadPct = _stmt.getLong(_columnIndexOfCognitiveLoadPct).toInt()
          val _tmpRawFrameMs: Float
          _tmpRawFrameMs = _stmt.getDouble(_columnIndexOfRawFrameMs).toFloat()
          val _tmpInvertedFrameRate: Float
          _tmpInvertedFrameRate = _stmt.getDouble(_columnIndexOfInvertedFrameRate).toFloat()
          val _tmpRawEntropy: Float
          _tmpRawEntropy = _stmt.getDouble(_columnIndexOfRawEntropy).toFloat()
          val _tmpInvertedStabilityIndex: Float
          _tmpInvertedStabilityIndex =
              _stmt.getDouble(_columnIndexOfInvertedStabilityIndex).toFloat()
          val _tmpSpectCognitiveRatio: Float
          _tmpSpectCognitiveRatio = _stmt.getDouble(_columnIndexOfSpectCognitiveRatio).toFloat()
          val _tmpGigaOpsEquivalent: Float
          _tmpGigaOpsEquivalent = _stmt.getDouble(_columnIndexOfGigaOpsEquivalent).toFloat()
          val _tmpP50Ms: Float
          _tmpP50Ms = _stmt.getDouble(_columnIndexOfP50Ms).toFloat()
          val _tmpP95Ms: Float
          _tmpP95Ms = _stmt.getDouble(_columnIndexOfP95Ms).toFloat()
          val _tmpP99Ms: Float
          _tmpP99Ms = _stmt.getDouble(_columnIndexOfP99Ms).toFloat()
          val _tmpSpectralDominance: String
          _tmpSpectralDominance = _stmt.getText(_columnIndexOfSpectralDominance)
          val _tmpHealCycles: Int
          _tmpHealCycles = _stmt.getLong(_columnIndexOfHealCycles).toInt()
          val _tmpBiometricDriftLog: String
          _tmpBiometricDriftLog = _stmt.getText(_columnIndexOfBiometricDriftLog)
          val _tmpBiometricDriftIntensity: Float
          _tmpBiometricDriftIntensity =
              _stmt.getDouble(_columnIndexOfBiometricDriftIntensity).toFloat()
          val _tmpSha256IntegrityStatus: String
          _tmpSha256IntegrityStatus = _stmt.getText(_columnIndexOfSha256IntegrityStatus)
          val _tmpSha256Digest: String
          _tmpSha256Digest = _stmt.getText(_columnIndexOfSha256Digest)
          val _tmpSha256Verified: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfSha256Verified).toInt()
          _tmpSha256Verified = _tmp != 0
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              SpectStatEntity(_tmpId,_tmpSessionTitle,_tmpActiveShader,_tmpRgbMode,_tmpContractPhase,_tmpAsIfTunnelStatus,_tmpCognitiveLoadPct,_tmpRawFrameMs,_tmpInvertedFrameRate,_tmpRawEntropy,_tmpInvertedStabilityIndex,_tmpSpectCognitiveRatio,_tmpGigaOpsEquivalent,_tmpP50Ms,_tmpP95Ms,_tmpP99Ms,_tmpSpectralDominance,_tmpHealCycles,_tmpBiometricDriftLog,_tmpBiometricDriftIntensity,_tmpSha256IntegrityStatus,_tmpSha256Digest,_tmpSha256Verified,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getSpectStatsBySha256Verified(verified: Boolean):
      Flow<List<SpectStatEntity>> {
    val _sql: String = "SELECT * FROM spect_stats WHERE sha256_verified = ? ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("spect_stats")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (verified) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionTitle: Int = getColumnIndexOrThrow(_stmt, "sessionTitle")
        val _columnIndexOfActiveShader: Int = getColumnIndexOrThrow(_stmt, "activeShader")
        val _columnIndexOfRgbMode: Int = getColumnIndexOrThrow(_stmt, "rgbMode")
        val _columnIndexOfContractPhase: Int = getColumnIndexOrThrow(_stmt, "contractPhase")
        val _columnIndexOfAsIfTunnelStatus: Int = getColumnIndexOrThrow(_stmt, "asIfTunnelStatus")
        val _columnIndexOfCognitiveLoadPct: Int = getColumnIndexOrThrow(_stmt, "cognitiveLoadPct")
        val _columnIndexOfRawFrameMs: Int = getColumnIndexOrThrow(_stmt, "rawFrameMs")
        val _columnIndexOfInvertedFrameRate: Int = getColumnIndexOrThrow(_stmt, "invertedFrameRate")
        val _columnIndexOfRawEntropy: Int = getColumnIndexOrThrow(_stmt, "rawEntropy")
        val _columnIndexOfInvertedStabilityIndex: Int = getColumnIndexOrThrow(_stmt,
            "invertedStabilityIndex")
        val _columnIndexOfSpectCognitiveRatio: Int = getColumnIndexOrThrow(_stmt,
            "spectCognitiveRatio")
        val _columnIndexOfGigaOpsEquivalent: Int = getColumnIndexOrThrow(_stmt, "gigaOpsEquivalent")
        val _columnIndexOfP50Ms: Int = getColumnIndexOrThrow(_stmt, "p50Ms")
        val _columnIndexOfP95Ms: Int = getColumnIndexOrThrow(_stmt, "p95Ms")
        val _columnIndexOfP99Ms: Int = getColumnIndexOrThrow(_stmt, "p99Ms")
        val _columnIndexOfSpectralDominance: Int = getColumnIndexOrThrow(_stmt, "spectralDominance")
        val _columnIndexOfHealCycles: Int = getColumnIndexOrThrow(_stmt, "healCycles")
        val _columnIndexOfBiometricDriftLog: Int = getColumnIndexOrThrow(_stmt,
            "biometric_drift_log")
        val _columnIndexOfBiometricDriftIntensity: Int = getColumnIndexOrThrow(_stmt,
            "biometric_drift_intensity")
        val _columnIndexOfSha256IntegrityStatus: Int = getColumnIndexOrThrow(_stmt,
            "sha256_integrity_status")
        val _columnIndexOfSha256Digest: Int = getColumnIndexOrThrow(_stmt, "sha256_digest")
        val _columnIndexOfSha256Verified: Int = getColumnIndexOrThrow(_stmt, "sha256_verified")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<SpectStatEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SpectStatEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSessionTitle: String
          _tmpSessionTitle = _stmt.getText(_columnIndexOfSessionTitle)
          val _tmpActiveShader: String
          _tmpActiveShader = _stmt.getText(_columnIndexOfActiveShader)
          val _tmpRgbMode: String
          _tmpRgbMode = _stmt.getText(_columnIndexOfRgbMode)
          val _tmpContractPhase: String
          _tmpContractPhase = _stmt.getText(_columnIndexOfContractPhase)
          val _tmpAsIfTunnelStatus: String
          _tmpAsIfTunnelStatus = _stmt.getText(_columnIndexOfAsIfTunnelStatus)
          val _tmpCognitiveLoadPct: Int
          _tmpCognitiveLoadPct = _stmt.getLong(_columnIndexOfCognitiveLoadPct).toInt()
          val _tmpRawFrameMs: Float
          _tmpRawFrameMs = _stmt.getDouble(_columnIndexOfRawFrameMs).toFloat()
          val _tmpInvertedFrameRate: Float
          _tmpInvertedFrameRate = _stmt.getDouble(_columnIndexOfInvertedFrameRate).toFloat()
          val _tmpRawEntropy: Float
          _tmpRawEntropy = _stmt.getDouble(_columnIndexOfRawEntropy).toFloat()
          val _tmpInvertedStabilityIndex: Float
          _tmpInvertedStabilityIndex =
              _stmt.getDouble(_columnIndexOfInvertedStabilityIndex).toFloat()
          val _tmpSpectCognitiveRatio: Float
          _tmpSpectCognitiveRatio = _stmt.getDouble(_columnIndexOfSpectCognitiveRatio).toFloat()
          val _tmpGigaOpsEquivalent: Float
          _tmpGigaOpsEquivalent = _stmt.getDouble(_columnIndexOfGigaOpsEquivalent).toFloat()
          val _tmpP50Ms: Float
          _tmpP50Ms = _stmt.getDouble(_columnIndexOfP50Ms).toFloat()
          val _tmpP95Ms: Float
          _tmpP95Ms = _stmt.getDouble(_columnIndexOfP95Ms).toFloat()
          val _tmpP99Ms: Float
          _tmpP99Ms = _stmt.getDouble(_columnIndexOfP99Ms).toFloat()
          val _tmpSpectralDominance: String
          _tmpSpectralDominance = _stmt.getText(_columnIndexOfSpectralDominance)
          val _tmpHealCycles: Int
          _tmpHealCycles = _stmt.getLong(_columnIndexOfHealCycles).toInt()
          val _tmpBiometricDriftLog: String
          _tmpBiometricDriftLog = _stmt.getText(_columnIndexOfBiometricDriftLog)
          val _tmpBiometricDriftIntensity: Float
          _tmpBiometricDriftIntensity =
              _stmt.getDouble(_columnIndexOfBiometricDriftIntensity).toFloat()
          val _tmpSha256IntegrityStatus: String
          _tmpSha256IntegrityStatus = _stmt.getText(_columnIndexOfSha256IntegrityStatus)
          val _tmpSha256Digest: String
          _tmpSha256Digest = _stmt.getText(_columnIndexOfSha256Digest)
          val _tmpSha256Verified: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfSha256Verified).toInt()
          _tmpSha256Verified = _tmp_1 != 0
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              SpectStatEntity(_tmpId,_tmpSessionTitle,_tmpActiveShader,_tmpRgbMode,_tmpContractPhase,_tmpAsIfTunnelStatus,_tmpCognitiveLoadPct,_tmpRawFrameMs,_tmpInvertedFrameRate,_tmpRawEntropy,_tmpInvertedStabilityIndex,_tmpSpectCognitiveRatio,_tmpGigaOpsEquivalent,_tmpP50Ms,_tmpP95Ms,_tmpP99Ms,_tmpSpectralDominance,_tmpHealCycles,_tmpBiometricDriftLog,_tmpBiometricDriftIntensity,_tmpSha256IntegrityStatus,_tmpSha256Digest,_tmpSha256Verified,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getSpectStatsByBiometricDrift(minDrift: Float): Flow<List<SpectStatEntity>> {
    val _sql: String =
        "SELECT * FROM spect_stats WHERE biometric_drift_intensity >= ? ORDER BY biometric_drift_intensity DESC"
    return createFlow(__db, false, arrayOf("spect_stats")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindDouble(_argIndex, minDrift.toDouble())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionTitle: Int = getColumnIndexOrThrow(_stmt, "sessionTitle")
        val _columnIndexOfActiveShader: Int = getColumnIndexOrThrow(_stmt, "activeShader")
        val _columnIndexOfRgbMode: Int = getColumnIndexOrThrow(_stmt, "rgbMode")
        val _columnIndexOfContractPhase: Int = getColumnIndexOrThrow(_stmt, "contractPhase")
        val _columnIndexOfAsIfTunnelStatus: Int = getColumnIndexOrThrow(_stmt, "asIfTunnelStatus")
        val _columnIndexOfCognitiveLoadPct: Int = getColumnIndexOrThrow(_stmt, "cognitiveLoadPct")
        val _columnIndexOfRawFrameMs: Int = getColumnIndexOrThrow(_stmt, "rawFrameMs")
        val _columnIndexOfInvertedFrameRate: Int = getColumnIndexOrThrow(_stmt, "invertedFrameRate")
        val _columnIndexOfRawEntropy: Int = getColumnIndexOrThrow(_stmt, "rawEntropy")
        val _columnIndexOfInvertedStabilityIndex: Int = getColumnIndexOrThrow(_stmt,
            "invertedStabilityIndex")
        val _columnIndexOfSpectCognitiveRatio: Int = getColumnIndexOrThrow(_stmt,
            "spectCognitiveRatio")
        val _columnIndexOfGigaOpsEquivalent: Int = getColumnIndexOrThrow(_stmt, "gigaOpsEquivalent")
        val _columnIndexOfP50Ms: Int = getColumnIndexOrThrow(_stmt, "p50Ms")
        val _columnIndexOfP95Ms: Int = getColumnIndexOrThrow(_stmt, "p95Ms")
        val _columnIndexOfP99Ms: Int = getColumnIndexOrThrow(_stmt, "p99Ms")
        val _columnIndexOfSpectralDominance: Int = getColumnIndexOrThrow(_stmt, "spectralDominance")
        val _columnIndexOfHealCycles: Int = getColumnIndexOrThrow(_stmt, "healCycles")
        val _columnIndexOfBiometricDriftLog: Int = getColumnIndexOrThrow(_stmt,
            "biometric_drift_log")
        val _columnIndexOfBiometricDriftIntensity: Int = getColumnIndexOrThrow(_stmt,
            "biometric_drift_intensity")
        val _columnIndexOfSha256IntegrityStatus: Int = getColumnIndexOrThrow(_stmt,
            "sha256_integrity_status")
        val _columnIndexOfSha256Digest: Int = getColumnIndexOrThrow(_stmt, "sha256_digest")
        val _columnIndexOfSha256Verified: Int = getColumnIndexOrThrow(_stmt, "sha256_verified")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<SpectStatEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SpectStatEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSessionTitle: String
          _tmpSessionTitle = _stmt.getText(_columnIndexOfSessionTitle)
          val _tmpActiveShader: String
          _tmpActiveShader = _stmt.getText(_columnIndexOfActiveShader)
          val _tmpRgbMode: String
          _tmpRgbMode = _stmt.getText(_columnIndexOfRgbMode)
          val _tmpContractPhase: String
          _tmpContractPhase = _stmt.getText(_columnIndexOfContractPhase)
          val _tmpAsIfTunnelStatus: String
          _tmpAsIfTunnelStatus = _stmt.getText(_columnIndexOfAsIfTunnelStatus)
          val _tmpCognitiveLoadPct: Int
          _tmpCognitiveLoadPct = _stmt.getLong(_columnIndexOfCognitiveLoadPct).toInt()
          val _tmpRawFrameMs: Float
          _tmpRawFrameMs = _stmt.getDouble(_columnIndexOfRawFrameMs).toFloat()
          val _tmpInvertedFrameRate: Float
          _tmpInvertedFrameRate = _stmt.getDouble(_columnIndexOfInvertedFrameRate).toFloat()
          val _tmpRawEntropy: Float
          _tmpRawEntropy = _stmt.getDouble(_columnIndexOfRawEntropy).toFloat()
          val _tmpInvertedStabilityIndex: Float
          _tmpInvertedStabilityIndex =
              _stmt.getDouble(_columnIndexOfInvertedStabilityIndex).toFloat()
          val _tmpSpectCognitiveRatio: Float
          _tmpSpectCognitiveRatio = _stmt.getDouble(_columnIndexOfSpectCognitiveRatio).toFloat()
          val _tmpGigaOpsEquivalent: Float
          _tmpGigaOpsEquivalent = _stmt.getDouble(_columnIndexOfGigaOpsEquivalent).toFloat()
          val _tmpP50Ms: Float
          _tmpP50Ms = _stmt.getDouble(_columnIndexOfP50Ms).toFloat()
          val _tmpP95Ms: Float
          _tmpP95Ms = _stmt.getDouble(_columnIndexOfP95Ms).toFloat()
          val _tmpP99Ms: Float
          _tmpP99Ms = _stmt.getDouble(_columnIndexOfP99Ms).toFloat()
          val _tmpSpectralDominance: String
          _tmpSpectralDominance = _stmt.getText(_columnIndexOfSpectralDominance)
          val _tmpHealCycles: Int
          _tmpHealCycles = _stmt.getLong(_columnIndexOfHealCycles).toInt()
          val _tmpBiometricDriftLog: String
          _tmpBiometricDriftLog = _stmt.getText(_columnIndexOfBiometricDriftLog)
          val _tmpBiometricDriftIntensity: Float
          _tmpBiometricDriftIntensity =
              _stmt.getDouble(_columnIndexOfBiometricDriftIntensity).toFloat()
          val _tmpSha256IntegrityStatus: String
          _tmpSha256IntegrityStatus = _stmt.getText(_columnIndexOfSha256IntegrityStatus)
          val _tmpSha256Digest: String
          _tmpSha256Digest = _stmt.getText(_columnIndexOfSha256Digest)
          val _tmpSha256Verified: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfSha256Verified).toInt()
          _tmpSha256Verified = _tmp != 0
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              SpectStatEntity(_tmpId,_tmpSessionTitle,_tmpActiveShader,_tmpRgbMode,_tmpContractPhase,_tmpAsIfTunnelStatus,_tmpCognitiveLoadPct,_tmpRawFrameMs,_tmpInvertedFrameRate,_tmpRawEntropy,_tmpInvertedStabilityIndex,_tmpSpectCognitiveRatio,_tmpGigaOpsEquivalent,_tmpP50Ms,_tmpP95Ms,_tmpP99Ms,_tmpSpectralDominance,_tmpHealCycles,_tmpBiometricDriftLog,_tmpBiometricDriftIntensity,_tmpSha256IntegrityStatus,_tmpSha256Digest,_tmpSha256Verified,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSpectCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM spect_stats"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllSpectRoomRecords(): Flow<List<SpectRoomEntity>> {
    val _sql: String = "SELECT * FROM spect_room_records ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("spect_room_records")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionTitle: Int = getColumnIndexOrThrow(_stmt, "session_title")
        val _columnIndexOfBiometricDriftLog: Int = getColumnIndexOrThrow(_stmt,
            "biometric_drift_log")
        val _columnIndexOfBiometricDriftIntensity: Int = getColumnIndexOrThrow(_stmt,
            "biometric_drift_intensity")
        val _columnIndexOfCognitiveLoadPct: Int = getColumnIndexOrThrow(_stmt, "cognitive_load_pct")
        val _columnIndexOfDominantBand: Int = getColumnIndexOrThrow(_stmt, "dominant_band")
        val _columnIndexOfSha256IntegrityStatus: Int = getColumnIndexOrThrow(_stmt,
            "sha256_integrity_status")
        val _columnIndexOfSha256Digest: Int = getColumnIndexOrThrow(_stmt, "sha256_digest")
        val _columnIndexOfSha256Verified: Int = getColumnIndexOrThrow(_stmt, "sha256_verified")
        val _columnIndexOfInvertedFrameRate: Int = getColumnIndexOrThrow(_stmt,
            "inverted_frame_rate")
        val _columnIndexOfInvertedStabilityIndex: Int = getColumnIndexOrThrow(_stmt,
            "inverted_stability_index")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<SpectRoomEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SpectRoomEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSessionTitle: String
          _tmpSessionTitle = _stmt.getText(_columnIndexOfSessionTitle)
          val _tmpBiometricDriftLog: String
          _tmpBiometricDriftLog = _stmt.getText(_columnIndexOfBiometricDriftLog)
          val _tmpBiometricDriftIntensity: Float
          _tmpBiometricDriftIntensity =
              _stmt.getDouble(_columnIndexOfBiometricDriftIntensity).toFloat()
          val _tmpCognitiveLoadPct: Int
          _tmpCognitiveLoadPct = _stmt.getLong(_columnIndexOfCognitiveLoadPct).toInt()
          val _tmpDominantBand: String
          _tmpDominantBand = _stmt.getText(_columnIndexOfDominantBand)
          val _tmpSha256IntegrityStatus: String
          _tmpSha256IntegrityStatus = _stmt.getText(_columnIndexOfSha256IntegrityStatus)
          val _tmpSha256Digest: String
          _tmpSha256Digest = _stmt.getText(_columnIndexOfSha256Digest)
          val _tmpSha256Verified: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfSha256Verified).toInt()
          _tmpSha256Verified = _tmp != 0
          val _tmpInvertedFrameRate: Float
          _tmpInvertedFrameRate = _stmt.getDouble(_columnIndexOfInvertedFrameRate).toFloat()
          val _tmpInvertedStabilityIndex: Float
          _tmpInvertedStabilityIndex =
              _stmt.getDouble(_columnIndexOfInvertedStabilityIndex).toFloat()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              SpectRoomEntity(_tmpId,_tmpSessionTitle,_tmpBiometricDriftLog,_tmpBiometricDriftIntensity,_tmpCognitiveLoadPct,_tmpDominantBand,_tmpSha256IntegrityStatus,_tmpSha256Digest,_tmpSha256Verified,_tmpInvertedFrameRate,_tmpInvertedStabilityIndex,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getSpectRoomRecordsByShaStatus(verified: Boolean):
      Flow<List<SpectRoomEntity>> {
    val _sql: String =
        "SELECT * FROM spect_room_records WHERE sha256_verified = ? ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("spect_room_records")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        val _tmp: Int = if (verified) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionTitle: Int = getColumnIndexOrThrow(_stmt, "session_title")
        val _columnIndexOfBiometricDriftLog: Int = getColumnIndexOrThrow(_stmt,
            "biometric_drift_log")
        val _columnIndexOfBiometricDriftIntensity: Int = getColumnIndexOrThrow(_stmt,
            "biometric_drift_intensity")
        val _columnIndexOfCognitiveLoadPct: Int = getColumnIndexOrThrow(_stmt, "cognitive_load_pct")
        val _columnIndexOfDominantBand: Int = getColumnIndexOrThrow(_stmt, "dominant_band")
        val _columnIndexOfSha256IntegrityStatus: Int = getColumnIndexOrThrow(_stmt,
            "sha256_integrity_status")
        val _columnIndexOfSha256Digest: Int = getColumnIndexOrThrow(_stmt, "sha256_digest")
        val _columnIndexOfSha256Verified: Int = getColumnIndexOrThrow(_stmt, "sha256_verified")
        val _columnIndexOfInvertedFrameRate: Int = getColumnIndexOrThrow(_stmt,
            "inverted_frame_rate")
        val _columnIndexOfInvertedStabilityIndex: Int = getColumnIndexOrThrow(_stmt,
            "inverted_stability_index")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<SpectRoomEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SpectRoomEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpSessionTitle: String
          _tmpSessionTitle = _stmt.getText(_columnIndexOfSessionTitle)
          val _tmpBiometricDriftLog: String
          _tmpBiometricDriftLog = _stmt.getText(_columnIndexOfBiometricDriftLog)
          val _tmpBiometricDriftIntensity: Float
          _tmpBiometricDriftIntensity =
              _stmt.getDouble(_columnIndexOfBiometricDriftIntensity).toFloat()
          val _tmpCognitiveLoadPct: Int
          _tmpCognitiveLoadPct = _stmt.getLong(_columnIndexOfCognitiveLoadPct).toInt()
          val _tmpDominantBand: String
          _tmpDominantBand = _stmt.getText(_columnIndexOfDominantBand)
          val _tmpSha256IntegrityStatus: String
          _tmpSha256IntegrityStatus = _stmt.getText(_columnIndexOfSha256IntegrityStatus)
          val _tmpSha256Digest: String
          _tmpSha256Digest = _stmt.getText(_columnIndexOfSha256Digest)
          val _tmpSha256Verified: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfSha256Verified).toInt()
          _tmpSha256Verified = _tmp_1 != 0
          val _tmpInvertedFrameRate: Float
          _tmpInvertedFrameRate = _stmt.getDouble(_columnIndexOfInvertedFrameRate).toFloat()
          val _tmpInvertedStabilityIndex: Float
          _tmpInvertedStabilityIndex =
              _stmt.getDouble(_columnIndexOfInvertedStabilityIndex).toFloat()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              SpectRoomEntity(_tmpId,_tmpSessionTitle,_tmpBiometricDriftLog,_tmpBiometricDriftIntensity,_tmpCognitiveLoadPct,_tmpDominantBand,_tmpSha256IntegrityStatus,_tmpSha256Digest,_tmpSha256Verified,_tmpInvertedFrameRate,_tmpInvertedStabilityIndex,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllVerifications(): Flow<List<ScriptVerificationEntity>> {
    val _sql: String = "SELECT * FROM script_verifications ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("script_verifications")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfScriptTitle: Int = getColumnIndexOrThrow(_stmt, "scriptTitle")
        val _columnIndexOfCrateCategory: Int = getColumnIndexOrThrow(_stmt, "crateCategory")
        val _columnIndexOfRawCharCount: Int = getColumnIndexOrThrow(_stmt, "rawCharCount")
        val _columnIndexOfCleanedCharCount: Int = getColumnIndexOrThrow(_stmt, "cleanedCharCount")
        val _columnIndexOfSha256Digest: Int = getColumnIndexOrThrow(_stmt, "sha256Digest")
        val _columnIndexOfIsVerified: Int = getColumnIndexOrThrow(_stmt, "isVerified")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<ScriptVerificationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ScriptVerificationEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpScriptTitle: String
          _tmpScriptTitle = _stmt.getText(_columnIndexOfScriptTitle)
          val _tmpCrateCategory: String
          _tmpCrateCategory = _stmt.getText(_columnIndexOfCrateCategory)
          val _tmpRawCharCount: Int
          _tmpRawCharCount = _stmt.getLong(_columnIndexOfRawCharCount).toInt()
          val _tmpCleanedCharCount: Int
          _tmpCleanedCharCount = _stmt.getLong(_columnIndexOfCleanedCharCount).toInt()
          val _tmpSha256Digest: String
          _tmpSha256Digest = _stmt.getText(_columnIndexOfSha256Digest)
          val _tmpIsVerified: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsVerified).toInt()
          _tmpIsVerified = _tmp != 0
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              ScriptVerificationEntity(_tmpId,_tmpScriptTitle,_tmpCrateCategory,_tmpRawCharCount,_tmpCleanedCharCount,_tmpSha256Digest,_tmpIsVerified,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllUnicriticVerdicts(): Flow<List<UnicriticVerdictEntity>> {
    val _sql: String = "SELECT * FROM unicritic_verdicts ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("unicritic_verdicts")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfVerdictLevel: Int = getColumnIndexOrThrow(_stmt, "verdictLevel")
        val _columnIndexOfConsensusScore: Int = getColumnIndexOrThrow(_stmt, "consensusScore")
        val _columnIndexOfGlslAxisScore: Int = getColumnIndexOrThrow(_stmt, "glslAxisScore")
        val _columnIndexOfEegAxisScore: Int = getColumnIndexOrThrow(_stmt, "eegAxisScore")
        val _columnIndexOfCodexAxisScore: Int = getColumnIndexOrThrow(_stmt, "codexAxisScore")
        val _columnIndexOfDriftIntensity: Int = getColumnIndexOrThrow(_stmt, "driftIntensity")
        val _columnIndexOfPrimaryFinding: Int = getColumnIndexOrThrow(_stmt, "primaryFinding")
        val _columnIndexOfRemediationApplied: Int = getColumnIndexOrThrow(_stmt,
            "remediationApplied")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<UnicriticVerdictEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: UnicriticVerdictEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpVerdictLevel: String
          _tmpVerdictLevel = _stmt.getText(_columnIndexOfVerdictLevel)
          val _tmpConsensusScore: Int
          _tmpConsensusScore = _stmt.getLong(_columnIndexOfConsensusScore).toInt()
          val _tmpGlslAxisScore: Int
          _tmpGlslAxisScore = _stmt.getLong(_columnIndexOfGlslAxisScore).toInt()
          val _tmpEegAxisScore: Int
          _tmpEegAxisScore = _stmt.getLong(_columnIndexOfEegAxisScore).toInt()
          val _tmpCodexAxisScore: Int
          _tmpCodexAxisScore = _stmt.getLong(_columnIndexOfCodexAxisScore).toInt()
          val _tmpDriftIntensity: Float
          _tmpDriftIntensity = _stmt.getDouble(_columnIndexOfDriftIntensity).toFloat()
          val _tmpPrimaryFinding: String
          _tmpPrimaryFinding = _stmt.getText(_columnIndexOfPrimaryFinding)
          val _tmpRemediationApplied: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfRemediationApplied).toInt()
          _tmpRemediationApplied = _tmp != 0
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              UnicriticVerdictEntity(_tmpId,_tmpVerdictLevel,_tmpConsensusScore,_tmpGlslAxisScore,_tmpEegAxisScore,_tmpCodexAxisScore,_tmpDriftIntensity,_tmpPrimaryFinding,_tmpRemediationApplied,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getUnicriticCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM unicritic_verdicts"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllUnicriticDriftLogs(): Flow<List<UnicriticDriftLogEntity>> {
    val _sql: String = "SELECT * FROM unicritic_drift_logs ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("unicritic_drift_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTriggerSource: Int = getColumnIndexOrThrow(_stmt, "triggerSource")
        val _columnIndexOfVerdictLevel: Int = getColumnIndexOrThrow(_stmt, "verdictLevel")
        val _columnIndexOfRgbBiometricMode: Int = getColumnIndexOrThrow(_stmt, "rgbBiometricMode")
        val _columnIndexOfBiometricLoadPct: Int = getColumnIndexOrThrow(_stmt, "biometricLoadPct")
        val _columnIndexOfDominantFrequencyHz: Int = getColumnIndexOrThrow(_stmt,
            "dominantFrequencyHz")
        val _columnIndexOfPhaseCoherencePct: Int = getColumnIndexOrThrow(_stmt, "phaseCoherencePct")
        val _columnIndexOfDriftIntensity: Int = getColumnIndexOrThrow(_stmt, "driftIntensity")
        val _columnIndexOfCompositeShaderDistortion: Int = getColumnIndexOrThrow(_stmt,
            "compositeShaderDistortion")
        val _columnIndexOfRedlineActive: Int = getColumnIndexOrThrow(_stmt, "redlineActive")
        val _columnIndexOfRemediationNote: Int = getColumnIndexOrThrow(_stmt, "remediationNote")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _result: MutableList<UnicriticDriftLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: UnicriticDriftLogEntity
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpTriggerSource: String
          _tmpTriggerSource = _stmt.getText(_columnIndexOfTriggerSource)
          val _tmpVerdictLevel: String
          _tmpVerdictLevel = _stmt.getText(_columnIndexOfVerdictLevel)
          val _tmpRgbBiometricMode: String
          _tmpRgbBiometricMode = _stmt.getText(_columnIndexOfRgbBiometricMode)
          val _tmpBiometricLoadPct: Int
          _tmpBiometricLoadPct = _stmt.getLong(_columnIndexOfBiometricLoadPct).toInt()
          val _tmpDominantFrequencyHz: Float
          _tmpDominantFrequencyHz = _stmt.getDouble(_columnIndexOfDominantFrequencyHz).toFloat()
          val _tmpPhaseCoherencePct: Int
          _tmpPhaseCoherencePct = _stmt.getLong(_columnIndexOfPhaseCoherencePct).toInt()
          val _tmpDriftIntensity: Float
          _tmpDriftIntensity = _stmt.getDouble(_columnIndexOfDriftIntensity).toFloat()
          val _tmpCompositeShaderDistortion: Float
          _tmpCompositeShaderDistortion =
              _stmt.getDouble(_columnIndexOfCompositeShaderDistortion).toFloat()
          val _tmpRedlineActive: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfRedlineActive).toInt()
          _tmpRedlineActive = _tmp != 0
          val _tmpRemediationNote: String
          _tmpRemediationNote = _stmt.getText(_columnIndexOfRemediationNote)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          _item =
              UnicriticDriftLogEntity(_tmpId,_tmpTriggerSource,_tmpVerdictLevel,_tmpRgbBiometricMode,_tmpBiometricLoadPct,_tmpDominantFrequencyHz,_tmpPhaseCoherencePct,_tmpDriftIntensity,_tmpCompositeShaderDistortion,_tmpRedlineActive,_tmpRemediationNote,_tmpTimestamp)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getUnicriticDriftLogCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM unicritic_drift_logs"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateSpectSha256Status(
    id: Int,
    status: String,
    digest: String,
    verified: Boolean,
  ) {
    val _sql: String =
        "UPDATE spect_stats SET sha256_integrity_status = ?, sha256_digest = ?, sha256_verified = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, status)
        _argIndex = 2
        _stmt.bindText(_argIndex, digest)
        _argIndex = 3
        val _tmp: Int = if (verified) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        _argIndex = 4
        _stmt.bindLong(_argIndex, id.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteSpectStatById(id: Int) {
    val _sql: String = "DELETE FROM spect_stats WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllSpectStats() {
    val _sql: String = "DELETE FROM spect_stats"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteSpectRoomRecordById(id: Int) {
    val _sql: String = "DELETE FROM spect_room_records WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllSpectRoomRecords() {
    val _sql: String = "DELETE FROM spect_room_records"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllVerifications() {
    val _sql: String = "DELETE FROM script_verifications"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteUnicriticVerdictById(id: Int) {
    val _sql: String = "DELETE FROM unicritic_verdicts WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllUnicriticVerdicts() {
    val _sql: String = "DELETE FROM unicritic_verdicts"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteUnicriticDriftLogById(id: Int) {
    val _sql: String = "DELETE FROM unicritic_drift_logs WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllUnicriticDriftLogs() {
    val _sql: String = "DELETE FROM unicritic_drift_logs"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
