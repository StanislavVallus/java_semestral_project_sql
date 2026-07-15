package cz.fi.muni.pb162.sqlike.query;

import cz.fi.muni.pb162.sqlike.query.builder.field.Condition;
import cz.fi.muni.pb162.sqlike.query.builder.field.Field;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class MyUpdateQuery extends MyAbstractQuery {

    private final Field targetTable;
    private final Map<Field, Object> setAssignments;
    private final Condition whereCondition; // Optional


    /**
     * Creates a new MyUpdateQuery.
     * @param targetTable The table field to update.
     * @param setAssignments A map of column fields to their new literal values.
     * @param whereCondition The optional WHERE condition.
     */
    public MyUpdateQuery(Field targetTable, Map<Field, Object> setAssignments, Condition whereCondition) {
        this.targetTable = Objects.requireNonNull(targetTable, "Target table cannot be null");
        this.setAssignments = Map.copyOf(Objects.requireNonNull(setAssignments, "Set assignments map cannot be null"));
        if (this.setAssignments.isEmpty()) {
            throw new IllegalArgumentException("UPDATE query must have at least one SET assignment.");
        }
        this.whereCondition = whereCondition;
    }

    public Field getTargetTable() {
        return targetTable;
    }

    public Map<Field, Object> getSetAssignments() {
        return setAssignments;
    }

    public Condition getWhereCondition() {
        return whereCondition;
    }

    @Override
    public String toSqlString() {
        StringBuilder sql = new StringBuilder("UPDATE ");
        sql.append(targetTable.getFieldName()); // Append table name

        // Append SET clauses
        sql.append(" SET ");
        String setClauses = setAssignments.entrySet().stream()
                .map(entry -> entry.getKey().getFieldName() + " = " + entry.getValue())
                .collect(Collectors.joining(", "));
        sql.append(setClauses);

        // Append WHERE clause (if present)
        if (whereCondition != null) {
            sql.append(" WHERE ").append(whereCondition);
        }

        sql.append(";");
        return sql.toString();
    }

    @Override
    public QueryType getQueryType() {
        return MyQueryType.UPDATE;
    }
}
