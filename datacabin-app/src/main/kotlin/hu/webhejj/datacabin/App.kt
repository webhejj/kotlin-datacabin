package hu.webhejj.datacabin

import hu.webhejj.datacabin.catalog.schema.schema

fun main() {
    val testSchema =
        schema("v1", "test") {
            table("vehicle") {
                columns {
                    column("id", int(), "vehicle_id")
                    column("make", string())
                    column("model", string())
                    column("year", int())
                    column("electric", bool())
                }
            }
        }

    println("Schema: ${testSchema.name}")
    testSchema.tables.forEach { table ->
        println("  Table: ${table.name}")
        table.columns.forEach { column ->
            println(
                "    Column: ${column.position}. ${column.name} (${column.type})" +
                    if (column.aliases.isNotEmpty()) " aliases: ${column.aliases.joinToString()}" else "",
            )
        }
    }
}
