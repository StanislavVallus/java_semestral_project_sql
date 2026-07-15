package cz.fi.muni.pb162.sqlike.query.builder.field;

import cz.fi.muni.pb162.sqlike.data.table.row.Row;

import java.util.Objects;
import java.util.Set;

public class NotCondition implements Condition {
    private final Condition condition;

    public NotCondition(Condition condition) {
        this.condition = condition;
    }

    @Override
    public Boolean apply(Row row) {
        Boolean originalResult = condition.apply(row);
        return (originalResult == null) ? null : !originalResult;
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
        return condition;
    }

    @Override
    public Set<Field> getAssociatedFields() {
        return condition.getAssociatedFields();
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotCondition that = (NotCondition) o;
        return Objects.equals(condition, that.condition);
    }

    @Override
    public int hashCode() {
        return Objects.hash(condition);
    }

    @Override
    public String toString() {
        return "NOT (" + condition.toString() + ")";
    }
}
