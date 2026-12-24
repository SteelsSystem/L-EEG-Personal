package com.example.data

import androidx.room.RoomDatabase
import kotlin.reflect.KClass

/**
 * Thin wrapper kept so SpectDatabase_Impl keeps compiling unchanged.
 * SpectRoomDao is a typealias of SpectDao, so all queries are served by SpectDao_Impl
 * instead of a second ~51 KB copy of the same generated code.
 */
public class SpectRoomDao_Impl(__db: RoomDatabase) : SpectDao by SpectDao_Impl(__db) {
  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = SpectDao_Impl.getRequiredConverters()
  }
}
