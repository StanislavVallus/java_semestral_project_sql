package cz.fi.muni.pb162.sqlike.query.builder.field;

import cz.fi.muni.pb162.sqlike.data.table.row.Row;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a logical condition combining two other conditions (AND, OR).
 * @author Timotej Martykan
 */
public class LogicalCondition implements Condition {

    public enum Operator {
        AND,
        OR,
    }

    private final Operator operator;
    private final Condition leftCondition;
    private final Condition rightCondition;

    public LogicalCondition(Operator operator, Condition leftCondition, Condition rightCondition) {
        this.operator = Objects.requireNonNull(operator, "Operator cannot be null");
        this.leftCondition = Objects.requireNonNull(leftCondition, "Left condition cannot be null");
        this.rightCondition = Objects.requireNonNull(rightCondition, "Right condition cannot be null");
    }

    @Override
    public Boolean apply(Row row) {
        Boolean leftResult = leftCondition.apply(row);
        Boolean rightResult = rightCondition.apply(row);

        switch (operator) {
            case AND -> {
                if (Boolean.FALSE.equals(leftResult) || Boolean.FALSE.equals(rightResult)) {
                    return false;
                }

                if (leftResult == null || rightResult == null) {
                    return null;
                }
                return true;
            }
            case OR -> {
                if (Boolean.TRUE.equals(leftResult) || Boolean.TRUE.equals(rightResult)) {
                    return true;
                }

                if (leftResult == null || rightResult == null) {
                    return null;
                }
                return false;
            }
            default -> throw new IllegalStateException("Unknown logical operator" + operator);
        }
    }

    @Override
    public Condition and(Condition condition) {
        return new LogicalCondition(Operator.AND, this, condition);
    }

    @Override
    public Condition or(Condition condition) {
        return new LogicalCondition(Operator.OR, this, condition);
    }

    @Override
    public Condition not() {
        return new NotCondition(this);
    }

    @Override
    public Set<Field> getAssociatedFields() {
        Set<Field> fields = new HashSet<>(leftCondition.getAssociatedFields());
        fields.addAll(rightCondition.getAssociatedFields());
        return fields;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LogicalCondition that = (LogicalCondition) o;
        return operator == that.operator &&
                Objects.equals(leftCondition, that.leftCondition) &&
                Objects.equals(rightCondition, that.rightCondition);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operator, leftCondition, rightCondition);
    }

    @Override
    public String toString() {
        return leftCondition + " " + operator + " " + rightCondition;
    }
}
