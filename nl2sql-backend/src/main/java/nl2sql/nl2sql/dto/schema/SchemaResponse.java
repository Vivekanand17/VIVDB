package nl2sql.nl2sql.dto.schema;

import java.util.List;

public record SchemaResponse(String databaseType, String databaseName, List<TableInfo> tables) {
    public record TableInfo(String name, String type, List<ColumnInfo> columns, List<RelationshipInfo> relationships) {}
    public record ColumnInfo(String name, String dataType, Integer size, boolean nullable, boolean primaryKey) {}
    public record RelationshipInfo(String column, String referencedTable, String referencedColumn) {}
}
