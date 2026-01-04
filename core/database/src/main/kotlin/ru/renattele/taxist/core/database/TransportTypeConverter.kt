package ru.renattele.taxist.core.database

import androidx.room.TypeConverter
import ru.renattele.taxist.core.model.TransportType

class TransportTypeConverter {

  @TypeConverter
  fun fromTransportType(transportType: TransportType): String {
    return transportType.name
  }

  @TypeConverter
  fun toTransportType(value: String): TransportType {
    return TransportType.valueOf(value)
  }
}
