package cz.fi.muni.pb162.sqlike.query.builder.field;

import cz.fi.muni.pb162.sqlike.data.table.MyColumn;
import cz.fi.muni.pb162.sqlike.data.table.value.MyValue;
import cz.fi.muni.pb162.sqlike.data.table.value.Value;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a comparison condition (EQ, GT, LT) between a field and a value,
 * or between two fields.
 * @author Timotej Martykan
 */
public abstract class ComparisonCondition implements Condition {

    /**
     * Enum for the comparison operator type.
     */
    public enum Operator {
        EQ("="),
        GT(">"),
        LT("<");

        private final String symbol;

        Operator(String symbol) {
            this.symbol = symbol;
        }

        @Override
        public String toString() {
            return this.symbol;
        }
    }

    private final Operator operator;
    private final Field leftField;

    public Operator getOperator() {
        return operator;
    }

    public Field getLeftField() {
        return leftField;
    }

    protected ComparisonCondition(Operator operator, Field leftField) {
        this.operator = Objects.requireNonNull(operator, "Operator cannot be null");
        this.leftField = Objects.requireNonNull(leftField, "Left field cannot be null");
    }


    @Override
    public Condition and(Condition condition) {
        return new LogicalCondition(LogicalCondition.Operator.AND, this, condition);
    }

    @Override
    public Condition or(Condition condition) {
        return new LogicalCondition(LogicalCondition.Operator.OR, this, condition);
    }

    @Override
    public Condition not() {
        return new NotCondition(this);
    }

    @Override
    public Set<Field> getAssociatedFields() {
        Set<Field> fields = new HashSet<>();
        fields.add(leftField);
        return fields;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComparisonCondition that)) return false;
        return operator == that.operator && Objects.equals(leftField, that.leftField);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operator, leftField);
    }

    /**
     * Compares two Value objects using MyValue.compareTo, handling nulls and exceptions.
     * @param leftValue The left value (can be null).
     * @param rightValue The right value (can be null).
     * @return Comparison result (-1, 0, 1) or null if comparison is undefined/fails.
     */
    protected Integer compareValues(Value leftValue, Value rightValue) {
        MyValue leftMyValue = (leftValue instanceof MyValue) ? (MyValue) leftValue : null;
        MyValue rightMyValue = (rightValue != null) ? (MyValue) rightValue : null;

        try {
            if (leftMyValue == null && rightMyValue == null) return 0;
            if (leftMyValue == null) return -1;
            if (rightMyValue == null) return 1;

            return leftMyValue.compareTo(rightMyValue);

        } catch (ClassCastException e) {
            System.err.println("Comparison failed between '" + leftField.getFieldName() + "' and operand: " + e.getMessage());
            return null;
        }
    }

    /**
     * Creates a temporary MyValue object for a literal value.
     * @param literal The literal value (Integer, Double, String).
     * @return The created MyValue.
     * @throws IllegalArgumentException if the literal type is unsupported.
     */
    protected MyValue createMyValueForLiteral(Object literal) throws IllegalArgumentException {
        if (literal == null) {
            return new MyValue(null, new MyColumn("literal", "TEXT"));
        }
        String typeStr = switch (literal) {
            case Integer ignored -> "INTEGER";
            case Double ignored -> "REAL";
            case String ignored -> "TEXT";
            default -> throw new IllegalArgumentException("Unsupported literal type: " + literal.getClass().getName());
        };

        return new MyValue(literal, new MyColumn("literal", typeStr));
    }

    /**
     * Evaluates the comparison result against the operator.
     * @param comparisonResult The result from compareValues (-1, 0, 1, or null).
     * @return Boolean result (true, false, or null for UNKNOWN).
     */
    protected Boolean evaluateOperator(Integer comparisonResult) {
        if (comparisonResult == null) {
            return null;
        }
        return switch (operator) {
            case EQ -> comparisonResult == 0;
            case GT -> comparisonResult > 0;
            case LT -> comparisonResult < 0;
        };
    }

}