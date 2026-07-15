package cz.fi.muni.pb162.sqlike.query.builder.field;

import cz.fi.muni.pb162.sqlike.data.table.row.Row;
import cz.fi.muni.pb162.sqlike.data.table.value.MyValue;
import cz.fi.muni.pb162.sqlike.data.table.value.Value;

import java.util.Objects;
import java.util.Set;

public class FieldLiteralComparisonCondition extends ComparisonCondition {

    private final Object literalValue;

    public FieldLiteralComparisonCondition(Operator operator, Field leftField, Object literalValue) {
        super(operator, leftField);
        this.literalValue = literalValue;
    }

    @Override
    public Boolean apply(Row row) {
        Value leftValue = row.getValue(getLeftField().getFieldName());
        MyValue rightValue;

        try {
            rightValue = createMyValueForLiteral(literalValue);
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid literal value for comparison: " + e.getMessage());
            return null;
        }

        Integer comparisonResult = compareValues(leftValue, rightValue);
        return evaluateOperator(comparisonResult);
    }

    @Override
    public Set<Field> getAssociatedFields() {
        return super.getAssociatedFields();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;

        FieldLiteralComparisonCondition that = (FieldLiteralComparisonCondition) o;
        return Objects.equals(literalValue, that.literalValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), literalValue);
    }

    @Override
    public String toString() {
        String formattedLiteral;
        if (literalValue instanceof String) {
            formattedLiteral = "'" + literalValue + "'";
        } else {
            formattedLiteral = literalValue.toString();
        }

        return getLeftField().getFieldName() + " " + getOperator() + " " + formattedLiteral;
    }
}
