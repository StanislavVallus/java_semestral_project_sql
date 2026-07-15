package cz.fi.muni.pb162.sqlike.query.builder.field;

import java.util.Objects;
import java.util.Optional;

public class SimpleColumnField implements OrderedField {
    private static final String ASCENDING = " ASC";
    private static final String DESCENDING = " DESC";

    private final String columnName;
    private String alias = null;
    private Boolean ascending = null;

    public SimpleColumnField(String columnName) {
        this.columnName = Objects.requireNonNull(columnName, "Column name cannot be null");
        if (columnName.isBlank()) {
            throw new IllegalArgumentException("Column name cannot be blank");
        }
    }

    @Override
    public OrderedField asc() {
        this.ascending = true;
        return this;
    }

    @Override
    public OrderedField desc() {
        this.ascending = false;
        return this;
    }

    @Override
    public Optional<Boolean> isAscending() {
        return Optional.ofNullable(ascending);
    }

    @Override
    public Field as(String alias) {
        this.alias = alias;
        return this;
    }

    @Override
    public String getAlias() {
        return alias;
    }

    @Override
    public String getFieldName() {
        return columnName;
    }

    @Override
    public FieldClass getFieldClass() {
        return MyFieldClass.COLUMN;
    }


    public String getOrderBySqlRepresentation() {
    String namePart = (alias != null && !alias.isBlank()) ? alias : columnName;
    // Append ASC/DESC only if explicitly set
    if (ascending != null) {
        return namePart + (ascending ? ASCENDING : DESCENDING);
    } else {
        return namePart; // Default order (usually ASC, handled by DB)
    }
}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SimpleColumnField that = (SimpleColumnField) o;
        return Objects.equals(columnName, that.columnName) &&
                Objects.equals(alias, that.alias) &&
                Objects.equals(ascending, that.ascending);
    }

    @Override
    public int hashCode() {
        return Objects.hash(columnName, alias, ascending);
    }

    @Override
    public String toString() {
        // Basic representation
        return columnName +
                (alias == null ? "" : " AS " + alias) +
                (ascending == null ? "" : (ascending ? ASCENDING : DESCENDING));
    }
}
