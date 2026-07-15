package cz.fi.muni.pb162.sqlike.query.builder.field;

import java.util.Objects;

/**
 * Represents an aggregate function call (COUNT, SUM, AVG, MIN, MAX) as a Field.
 * @author Timotej Martykan
 */
public class AggregateField implements Field {

    /**
     * Enum defining the type of aggregate function.
     */
    public enum AggregateFunction {
        COUNT, SUM, AVG, MIN, MAX
    }

    private final AggregateFunction functionType;
    private final String targetColumnName;
    private String alias = null;

    /**
     * Creates a new AggregateField.
     * @param functionType The type of aggregate function.
     * @param targetColumnName The name of the column to aggregate, or null for COUNT(*).
     */
    public AggregateField(AggregateFunction functionType, String targetColumnName) {
        this.functionType = Objects.requireNonNull(functionType, "Function type cannot be null");

        if (functionType != AggregateFunction.COUNT && (targetColumnName == null || targetColumnName.isBlank())) {
            throw new IllegalArgumentException("Target column name must be provided for " + functionType);
        }

        this.targetColumnName = (targetColumnName == null || targetColumnName.isBlank()) ? null : targetColumnName;
    }

    public AggregateFunction getFunctionType() {
        return functionType;
    }

    public String getTargetColumnName() {
        return targetColumnName;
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
        return functionType.name() + "(" + (targetColumnName == null ? "*" : targetColumnName) + ")";
    }

    @Override
    public FieldClass getFieldClass() {
        return MyFieldClass.AGGREGATE;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AggregateField that = (AggregateField) o;
        return functionType == that.functionType &&
                Objects.equals(targetColumnName, that.targetColumnName) &&
                Objects.equals(alias, that.alias);
    }

    @Override
    public int hashCode() {
        return Objects.hash(functionType, targetColumnName, alias);
    }

    /**
     * Generates the SQL representation for the SELECT clause
     * (e.g., "COUNT(*)", "AVG(col)", "SUM(col) AS total").
     * @return SQL fragment.
     */
    public String getSelectSqlRepresentation() {
        String functionCall = functionType.name() + "(" + (targetColumnName == null ? "*" : targetColumnName) + ")";
        if (alias != null && !alias.isBlank()) {
            return functionCall + " AS " + alias;
        } else {
            return functionCall;
        }
    }

    @Override
    public String toString() {
        return getFieldName() + (alias == null ? "" : " AS " + alias);
    }
}
