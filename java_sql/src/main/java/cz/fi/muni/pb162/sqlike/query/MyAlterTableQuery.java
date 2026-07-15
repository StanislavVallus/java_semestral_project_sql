package cz.fi.muni.pb162.sqlike.query;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Represents an ALTER TABLE query.
 * Generates SQL string based on TestQueries.java examples.
 * Returns specific QueryType from MyQueryType based on QueryTest.java assertions.
 *
 * @author Stanislav Vallus (based on Gemini suggestion, corrected by user)
 */
public class MyAlterTableQuery extends MyAbstractQuery {

    /**
     * Enum defining the type of ALTER operation.
     */
    public enum AlterType {
        RENAME_TABLE,
        ADD_COLUMN,
        DROP_COLUMN
    }

    private final String tableName;
    private final AlterType alterType;

    private final String newTableName;
    private final Map<String, String> columnsToAdd;
    private final List<String> columnsToDrop;


    private MyAlterTableQuery(String tableName, String newTableName) {
        this.tableName = tableName;
        this.alterType = AlterType.RENAME_TABLE;
        this.newTableName = newTableName;
        this.columnsToAdd = Collections.emptyMap();
        this.columnsToDrop = Collections.emptyList();
    }

    private MyAlterTableQuery(String tableName, Map<String, String> columnsToAdd) {
        this.tableName = tableName;
        this.alterType = AlterType.ADD_COLUMN;
        this.newTableName = null;
        this.columnsToAdd = Map.copyOf(columnsToAdd);
        this.columnsToDrop = Collections.emptyList();
    }

    private MyAlterTableQuery(String tableName, List<String> columnsToDrop) {
        this.tableName = tableName;
        this.alterType = AlterType.DROP_COLUMN;
        this.newTableName = null;
        this.columnsToAdd = Collections.emptyMap();
        this.columnsToDrop = List.copyOf(columnsToDrop);
    }


    public static MyAlterTableQuery createRenameQuery(String tableName, String newTableName) {
        return new MyAlterTableQuery(tableName, newTableName);
    }

    public static MyAlterTableQuery createAddColumnQuery(String tableName, Map<String, String> columnsToAdd) {
        return new MyAlterTableQuery(tableName, columnsToAdd);
    }

    public static MyAlterTableQuery createDropColumnQuery(String tableName, List<String> columnsToDrop) {
        return new MyAlterTableQuery(tableName, columnsToDrop);
    }

    @Override
    public String toSqlString() {
        StringBuilder sql = new StringBuilder("ALTER TABLE ");
        sql.append(tableName);

        switch (alterType) {
            case RENAME_TABLE:
                sql.append(" RENAME TO ").append(newTableName);
                break;
            case ADD_COLUMN:
                sql.append(" ");
                String addClauses = columnsToAdd.entrySet().stream()
                        .map(entry -> "ADD COLUMN " + entry.getKey() + " " + entry.getValue())
                        .collect(Collectors.joining(", "));
                sql.append(addClauses);
                break;
            case DROP_COLUMN:
                sql.append(" ");
                String dropClauses = columnsToDrop.stream()
                        .map(colName -> "DROP COLUMN " + colName)
                        .collect(Collectors.joining(", "));
                sql.append(dropClauses);
                break;
            default:
                throw new IllegalStateException("Unknown alter type: " + alterType);
        }

        sql.append(";");
        return sql.toString();
    }

    @Override
    public QueryType getQueryType() {
        return switch (this.alterType) {
            case ADD_COLUMN -> MyQueryType.ALTER_TABLE_ADD_COLUMN;
            case RENAME_TABLE -> MyQueryType.ALTER_TABLE_RENAME_TABLE;
            case DROP_COLUMN -> MyQueryType.ALTER_TABLE_DROP_COLUMN;
        };
    }

    public String getTableName() {
        return tableName;
    }

    public AlterType getAlterType() {
        return alterType;
    }

    public String getNewTableName() {
        return newTableName;
    }

    public Map<String, String> getColumnsToAdd() {
        return columnsToAdd;
    }

    public List<String> getColumnsToDrop() {
        return columnsToDrop;
    }
}