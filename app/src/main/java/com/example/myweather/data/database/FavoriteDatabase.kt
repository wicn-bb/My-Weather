package com.example.myweather.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myweather.data.dao.FavoriteDao
import com.example.myweather.data.dao.WeatherCacheDao
import com.example.myweather.data.entity.Favorite
import com.example.myweather.data.entity.WeatherCache
import com.example.myweather.widget.model.WidgetModel
import com.example.myweather.widget.model.WidgetModelDao

@Database(
    entities = [Favorite::class, WeatherCache::class, WidgetModel::class],
    version = 1,
    exportSchema = false
)
abstract class FavoriteDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun weatherCacheDao(): WeatherCacheDao
    abstract fun widgetModelDao(): WidgetModelDao

    companion object {
        @Volatile
        private var instance: FavoriteDatabase? = null

        fun getDatabase(context: Context): FavoriteDatabase {
            //不是双重判空，而是 Kotlin 推荐的简化版本。
            //因为 getDatabase 通常只在 App 启动时调用一次，极短时间内创建两次的概率非常低。
            //是 代码简洁、高可读性 与 实际风险 的权衡写法。
            //写成双重判空的形式也可以。
            return instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    FavoriteDatabase::class.java,
                    "favorite_search"
                )
                    .build()
                    .also { instance = it }
            }
        }
    }
}
