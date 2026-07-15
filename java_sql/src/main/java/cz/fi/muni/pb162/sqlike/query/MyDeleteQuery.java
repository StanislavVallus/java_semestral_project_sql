package cz.fi.muni.pb162.sqlike.query;

import cz.fi.muni.pb162.sqlike.query.builder.field.Condition;
import cz.fi.muni.pb162.sqlike.query.builder.field.Field;

import java.util.Objects;

/**
 * Represents a DELETE query.
 * @author Timotej Martykan
 */
public class MyDeleteQuery extends MyAbstractQuery {

    private final Field targetTable;
    private final Condition whereCondition;

    /**
     * Creates a new MyDeleteQuery.
     * @param targetTable The table field to delete from.
     * @param whereCondition The optional WHERE condition (if null, delete all rows).
     */
    public MyDeleteQuery(Field targetTable, Condition whereCondition) {
        this.targetTable = Objects.requireNonNull(targetTable, "Target table cannot be null");
        this.whereCondition = whereCondition;
    }

    public Field getTargetTable() {
        return targetTable;
    }

    public Condition getWhereCondition() {
        return whereCondition;
    }

    @Override
    public String toSqlString() {
        StringBuilder sql = new StringBuilder("DELETE FROM ");
        sql.append(targetTable.getFieldName());

        if (whereCondition != null) {
            sql.append(" WHERE ").append(whereCondition);
        }

        sql.append(";");
        return sql.toString();
    }

    @Override
    public QueryType getQueryType() {
        return MyQueryType.DELETE;
    }
}
