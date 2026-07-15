package cz.fi.muni.pb162.sqlike.query.builder.field;

import cz.fi.muni.pb162.sqlike.data.table.row.Row;
import cz.fi.muni.pb162.sqlike.data.table.value.Value;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class FieldFieldComparisonCondition extends ComparisonCondition {
    private final Field rightField;

    public FieldFieldComparisonCondition(Operator operator, Field leftField, Field rightField) {
        super(operator, leftField);
        this.rightField = Objects.requireNonNull(rightField, "Right field cannot be null");
    }

    @Override
    public Boolean apply(Row row) {
        Value leftValue = row.getValue(getLeftField().getFieldName());
        Value rightValue = row.getValue(rightField.getFieldName());

        Integer comparisonResult = compareValues(leftValue, rightValue);
        return evaluateOperator(comparisonResult);
    }

    @Override
    public Set<Field> getAssociatedFields() {
        Set<Field> fields = new HashSet<>(super.getAssociatedFields());
        fields.add(rightField);
        return fields;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FieldFieldComparisonCondition that = (FieldFieldComparisonCondition) o;
        return Objects.equals(rightField, that.rightField);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), rightField);
    }

    @Override
    public String toString() {
        return getLeftField().getFieldName() + " " + getOperator() + " " + rightField.getFieldName() + ")";
    }
}
