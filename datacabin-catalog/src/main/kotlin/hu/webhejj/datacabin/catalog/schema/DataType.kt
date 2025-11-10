package hu.webhejj.datacabin.catalog.schema

sealed interface DataType {
    val nullable: Boolean

    data class BooleanType(
        override val nullable: Boolean = true,
    ) : DataType

    data class StringType(
        val maxLength: Int? = null,
        override val nullable: Boolean = true,
    ) : DataType

    data class NumberType(
        val precision: Int? = null,
        val scale: Int? = null,
        override val nullable: Boolean = true,
    ) : DataType

    data class DateType(
        val format: String? = null,
        override val nullable: Boolean = true,
    ) : DataType

    data class EnumType(
        val values: List<String>,
        override val nullable: Boolean = true,
    ) : DataType
}
