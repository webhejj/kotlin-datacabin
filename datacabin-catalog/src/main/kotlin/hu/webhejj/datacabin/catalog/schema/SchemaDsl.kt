package hu.webhejj.datacabin.catalog.schema

class SchemaBuilder(
    val version: String,
    val name: String,
) {
    private val tableBuilders = mutableListOf<TableBuilder>()

    fun table(
        name: String,
        init: TableBuilder.() -> Unit,
    ) {
        tableBuilders.add(TableBuilder(name).also { it.init() })
    }

    fun build(): Schema {
        return Schema(
            version = version,
            name = name,
        ).also { schema ->
            tableBuilders.forEach {
                schema.tables.add(it.build(schema))
            }
        }
    }
}

// DSL for building a table
class TableBuilder(
    val name: String,
) {
    private val columnBuilders = mutableListOf<ColumnsBuilder>()

    fun columns(init: ColumnsBuilder.() -> Unit) {
        columnBuilders.add(ColumnsBuilder().also(init))
    }

    fun build(schema: ISchema): Table {
        // Create the table with the schema
        return Table(
            schema = schema,
            name = name,
        ).also { table ->
            columnBuilders.forEach {
                table.columns.addAll(it.build(table))
            }
        }
    }
}

class ColumnsBuilder {
    private val columnData = mutableListOf<ColumnData>()
    private var position = 0

    // Column without a table, that's only available in build()
    private data class ColumnData(
        val position: Int,
        val name: String,
        val type: DataType,
        val description: String?,
        val aliases: List<String>,
        val properties: Map<String, String>,
    )

    fun column(
        name: String,
        type: DataType,
        alias: String,
    ) {
        column(name = name, type = type, aliases = listOf(alias))
    }

    fun column(
        name: String,
        type: DataType,
        description: String? = null,
        aliases: List<String> = emptyList(),
        properties: Map<String, String> = emptyMap(),
    ) {
        columnData.add(
            ColumnData(
                position = position++,
                name = name,
                type = type,
                description = description,
                aliases = aliases.toList(),
                properties = properties,
            ),
        )
    }

    fun string(
        maxLength: Int? = null,
        nullable: Boolean = true,
    ) = DataType.StringType(maxLength = maxLength, nullable = nullable)

    fun bool(nullable: Boolean = true) = DataType.BooleanType(nullable)

    fun int(nullable: Boolean = true) = DataType.NumberType(precision = 0, nullable = nullable)

    // TODO: handle date formats
    fun date(
        format: String? = null,
        nullable: Boolean = true,
    ) = DataType.DateType(format = format, nullable = nullable)

    fun enum(
        values: List<String>,
        nullable: Boolean = true,
    ) = DataType.EnumType(values = values, nullable = nullable)

    fun build(table: Table): List<Column> {
        return columnData.map { data ->
            Column(
                table = table,
                position = data.position,
                name = data.name,
                type = data.type,
                description = data.description,
                aliases = data.aliases,
                properties = data.properties,
            )
        }
    }
}

fun schema(
    version: String,
    name: String,
    init: SchemaBuilder.() -> Unit,
): Schema {
    val builder = SchemaBuilder(version, name)
    builder.init()
    return builder.build()
}

fun table(
    schema: ISchema,
    name: String,
    init: TableBuilder.() -> Unit,
): Table {
    val builder = TableBuilder(name)
    builder.init()
    return builder.build(schema)
}

fun columns(
    table: Table,
    init: ColumnsBuilder.() -> Unit,
): List<Column> {
    val builder = ColumnsBuilder()
    builder.init()
    return builder.build(table)
}
