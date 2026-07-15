package cz.fi.muni.pb162.sqlike.query.builder;

import cz.fi.muni.pb162.sqlike.query.MyAlterTableQuery;
import cz.fi.muni.pb162.sqlike.query.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MyAlterTableQueryBuilder implements AlterTableQueryBuilder {
    private String tableName;
    private String newTableName;
    private final Map<String, String> columnsToAdd = new HashMap<>();
    private final List<String> columnsToDrop = new ArrayList<>();

    private boolean renameCalled = false;
    private boolean addColumnCalled = false;
    private boolean dropColumnCalled = false;

    @Override
    public AlterTableQueryBuilder alterTable(String tableName) {
        if (this.tableName != null) {
            throw new IllegalStateException("This function can only be called once.");
        }

        if (tableName == null || tableName.isBlank()) {
            throw new IllegalArgumentException("Table name cannot be null or blank.");
        }

        this.tableName = tableName;
        return this;
    }

    @Override
    public AlterTableQueryBuilder renameTo(String newTableName) {
        if (renameCalled) {
            throw new IllegalStateException("This function can only be called once.");
        }
        if (addColumnCalled || dropColumnCalled) {
            throw new IllegalStateException("Cannot mix with addColumn() or dropColumn().");
        }
        if (newTableName == null || newTableName.isBlank()) {
            throw new IllegalArgumentException("New table name cannot be null or blank.");
        }
        this.newTableName = newTableName;
        this.renameCalled = true;
        return this;
    }

    @Override
    public AlterTableQueryBuilder addColumn(String columnName, String columnType) {
        if (renameCalled || dropColumnCalled) {
            throw new IllegalStateException("Cannot mix with renameTo() or dropColumn().");
        }
        if (columnName == null || columnName.isBlank() || columnType == null || columnType.isBlank()) {
            throw new IllegalArgumentException("Column name and type cannot be null or blank.");
        }

        this.columnsToAdd.put(columnName, columnType);
        this.addColumnCalled = true;
        return this;
    }

    @Override
    public AlterTableQueryBuilder dropColumn(String columnName) {
        if (renameCalled || addColumnCalled) {
            throw new IllegalStateException("Cannot mix with renameTo() or addColumn().");
        }
        if (columnName == null || columnName.isBlank()) {
            throw new IllegalArgumentException("Column name cannot be null or blank.");
        }
        this.columnsToDrop.add(columnName);
        this.dropColumnCalled = true;
        return this;
    }

    @Override
    public Query build() {
        if (tableName == null) {
            return null;
        }

        int operations = (renameCalled ? 1 : 0) + (addColumnCalled ? 1 : 0) + (dropColumnCalled ? 1 : 0);
        if (operations != 1) {
            return null;
        }

        if (addColumnCalled && columnsToAdd.isEmpty()) {
            return null;
        }
        if (dropColumnCalled && columnsToDrop.isEmpty()) {
            return null;
        }

        if (renameCalled) {
            return MyAlterTableQuery.createRenameQuery(tableName, newTableName);
        } else if (addColumnCalled) {
            return MyAlterTableQuery.createAddColumnQuery(tableName, columnsToAdd);
        } else {
            return MyAlterTableQuery.createDropColumnQuery(tableName, columnsToDrop);
        }
    }
}
