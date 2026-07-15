package cz.fi.muni.pb162.sqlike.query.builder;

import cz.fi.muni.pb162.sqlike.query.MyUpdateQuery;
import cz.fi.muni.pb162.sqlike.query.Query;
import cz.fi.muni.pb162.sqlike.query.builder.field.Condition;
import cz.fi.muni.pb162.sqlike.query.builder.field.Field;
import cz.fi.muni.pb162.sqlike.query.builder.field.MyFieldClass;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Builder implementation for UPDATE queries.
 * @author Timotej Martykan
 */
public class MyUpdateQueryBuilder implements UpdateQueryBuilder {

    private Field targetTable = null;
    private final Map<Field, Object> setAssignments = new LinkedHashMap<>();
    private Condition whereCondition = null;

    @Override
    public UpdateQueryBuilder update(Field tableName) {
        if (this.targetTable != null) {
            return null;
        }
        Objects.requireNonNull(tableName, "Table name field cannot be null in update()");
        if (tableName.getFieldClass() != MyFieldClass.TABLE) {
            throw new IllegalArgumentException("Argument to update() must be a Table field.");
        }
        this.targetTable = tableName;
        return this;
    }

    @Override
    public UpdateQueryBuilder set(Field columnName, Object value) {
        Objects.requireNonNull(columnName, "Column field cannot be null in set()");
        this.setAssignments.put(columnName, value);
        return this;
    }

    @Override
    public Query build() {
        if (this.targetTable == null) {
            return null;
        }
        if (this.setAssignments.isEmpty()) {
            return null;
        }

        return new MyUpdateQuery (
                this.targetTable,
                this.setAssignments,
                this.whereCondition
        );
    }

    @Override
    public UpdateQueryBuilder where(Condition condition) {
        this.whereCondition = Objects.requireNonNull(condition, "Condition cannot be null in where()");
        return this;
    }
}
