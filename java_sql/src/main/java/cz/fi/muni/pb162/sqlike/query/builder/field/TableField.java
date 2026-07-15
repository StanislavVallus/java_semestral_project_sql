package cz.fi.muni.pb162.sqlike.query.builder.field;

import java.util.Objects;

/**
 * Represents a table name as a Field.
 * Used primarily for FROM clauses.
 * @author Timotej Martykan
 */
public class TableField implements Field {
    private final String tableName;

    /**
     * Creates a new TableField.
     * @param tableName The name of the table. Cannot be null or blank.
     */
    public TableField(String tableName) {
        this.tableName = Objects.requireNonNull(tableName, "Table name cannot be null");
        if (tableName.isBlank()) {
            throw new IllegalArgumentException("Table name cannot be blank");
        }
    }

    @Override
    public Field as(String alias) {
        throw new UnsupportedOperationException("Table names cannot be aliased using .as()");
    }

    @Override
    public String getAlias() {
        return null;
    }

    @Override
    public String getFieldName() {
        return tableName;
    }

    @Override
    public FieldClass getFieldClass() {
        return MyFieldClass.TABLE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TableField that = (TableField) o;
        return Objects.equals(tableName, that.tableName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tableName);
    }

    @Override
    public String toString() {
        return "Table(" + tableName + ")";
    }
}
