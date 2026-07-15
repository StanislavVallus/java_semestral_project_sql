package cz.fi.muni.pb162.sqlike.query.builder;

import cz.fi.muni.pb162.sqlike.query.MyDeleteQuery;
import cz.fi.muni.pb162.sqlike.query.Query;
import cz.fi.muni.pb162.sqlike.query.builder.field.Condition;
import cz.fi.muni.pb162.sqlike.query.builder.field.Field;
import cz.fi.muni.pb162.sqlike.query.builder.field.MyFieldClass;

import java.util.Objects;

public class MyDeleteQueryBuilder implements DeleteQueryBuilder {

    private Field targetTable = null;
    private Condition whereCondition = null;

    @Override
    public DeleteQueryBuilder deleteFrom(Field tableName) {
        if (this.targetTable != null) {
            return null;
        }
        Objects.requireNonNull(tableName, "Table name field cannot be null in deleteFrom()");
        if (tableName.getFieldClass() != MyFieldClass.TABLE) {
            throw new IllegalArgumentException("Argument to deleteFrom() must be a Table field.");
        }
        this.targetTable = tableName;
        return this;
    }

    @Override
    public DeleteQueryBuilder where(Condition condition) {
        this.whereCondition = Objects.requireNonNull(condition, "Condition cannot be null in where()");
        return this;
    }

    @Override
    public Query build() {
        if (this.targetTable == null) {
            return null;
        }

        return new MyDeleteQuery(
                this.targetTable,
                this.whereCondition
        );
    }
}
