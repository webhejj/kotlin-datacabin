package hu.webhejj.datacabin.catalog.schema

interface ISchema {
    val version: String
    val name: String
    val tables: List<Table>

    fun getTable(name: String): Table = tables.first { it.name == name }

    fun getTableOrNull(name: String): Table? = tables.firstOrNull { it.name == name }
}

data class Schema(
    override val version: String,
    override val name: String,
    override val tables: MutableList<Table> = mutableListOf(),
) : ISchema

data class Table(
    val schema: ISchema,
    val name: String,
    val columns: MutableList<Column> = mutableListOf(),
) {
    fun getColumn(name: String): Column = columns.first { it.name == name }

    fun getColumnOrNull(name: String): Column? = columns.firstOrNull { it.name == name }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Table

        if (name != other.name) return false
        if (columns != other.columns) return false
        // Compare schema by reference to avoid infinite loops
        if (schema !== other.schema) return false

        return true
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + columns.hashCode()
        // Use System.identityHashCode to avoid infinite loops
        result = 31 * result + System.identityHashCode(schema)
        return result
    }

    override fun toString(): String {
        return "Table(name='$name', columns=$columns, schema=${schema.name})"
    }

    fun aliasLookupMap(): Map<String, String> {
        return columns
            .flatMap { column ->
                (column.aliases + column.name).map { alias -> alias to column.name }
            }.toMap()
    }
}

data class Column(
    val table: Table,
    val position: Int,
    val name: String,
    val type: DataType,
    val description: String?,
    val aliases: List<String>,
    val properties: Map<String, String>,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Column

        if (position != other.position) return false
        if (name != other.name) return false
        if (type != other.type) return false
        if (description != other.description) return false
        if (aliases != other.aliases) return false
        if (properties != other.properties) return false
        // Compare table by reference to avoid infinite loops
        if (table !== other.table) return false

        return true
    }

    override fun hashCode(): Int {
        var result = position
        result = 31 * result + name.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + (description?.hashCode() ?: 0)
        result = 31 * result + aliases.hashCode()
        result = 31 * result + properties.hashCode()
        // Use System.identityHashCode to avoid infinite loops
        result = 31 * result + (table.let { System.identityHashCode(it) })
        return result
    }

    override fun toString(): String {
        return "Column(position=$position, name='$name', type=$type, description=$description, aliases=$aliases, properties=$properties, table=${table.name})"
    }
}
