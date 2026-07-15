package cz.fi.muni.pb162.sqlike.query;

import cz.fi.muni.pb162.sqlike.query.builder.field.AggregateField;
import cz.fi.muni.pb162.sqlike.query.builder.field.ComparisonCondition;
import cz.fi.muni.pb162.sqlike.query.builder.field.Condition;
import cz.fi.muni.pb162.sqlike.query.builder.field.Field;
import cz.fi.muni.pb162.sqlike.query.builder.field.FieldFieldComparisonCondition;
import cz.fi.muni.pb162.sqlike.query.builder.field.FieldLiteralComparisonCondition;
import cz.fi.muni.pb162.sqlike.query.builder.field.OrderedField;
import cz.fi.muni.pb162.sqlike.query.builder.field.SimpleColumnField;
import cz.fi.muni.pb162.sqlike.query.builder.field.TableField;

/**
 * This interface provides a DSL (Domain Specific Language) for building SQL-like queries.
 * It includes methods for creating aggregate fields, column fields, and table fields.
 * The methods are static and can be used without instantiating the class.
 */
public interface Dsl {

    /**
     * Creates an aggregate field with the specified name. (count)
     *
     * @param columnName the name of the column, which will be used in the aggregate function
     * @return an instance of AggregateField
     */
    static Field count(String columnName) {
        return new AggregateField(AggregateField.AggregateFunction.COUNT, columnName);
        //throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Creates an aggregate field with the specified name. (count) for all columns (e.g. count(*))
     *
     * @return an instance of AggregateField
     */
    static Field count() {
        return new AggregateField(AggregateField.AggregateFunction.COUNT, null);
        //throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Creates an aggregate field with the specified name. (sum)
     *
     * @param columnName the name of the column, which will be used in the aggregate function
     * @return an instance of AggregateField
     */
    static Field sum(String columnName) {
        return new AggregateField(AggregateField.AggregateFunction.SUM, columnName);
        //throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Creates an aggregate field with the specified name. (avg)
     *
     * @param columnName the name of the column, which will be used in the aggregate function
     * @return an instance of AggregateField
     */
    static Field avg(String columnName) {
        return new AggregateField(AggregateField.AggregateFunction.AVG, columnName);
        //throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Creates an aggregate field with the specified name. (min)
     *
     * @param columnName the name of the column, which will be used in the aggregate function
     * @return an instance of AggregateField
     */
    static Field min(String columnName) {
        return new AggregateField(AggregateField.AggregateFunction.MIN, columnName);
        //throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Creates an aggregate field with the specified name. (max)
     *
     * @param columnName the name of the column, which will be used in the aggregate function
     * @return an instance of AggregateField
     */
    static Field max(String columnName) {
        return new AggregateField(AggregateField.AggregateFunction.MAX, columnName);
        //throw new UnsupportedOperationException("Not implemented");
    }

    /**
     * Creates a column field with the specified name.
     *
     * @param columnName the name of the column
     * @return an instance of ColumnField
     */
    static Field col(String columnName) {
        return new SimpleColumnField(columnName);
        //throw new UnsupportedOperationException("Not implemented");
    }

    static OrderedField ord(String columnName) {
        return new SimpleColumnField(columnName);
        //throw new UnsupportedOperationException("Not implemented");
    }

    static Field table(String tableName) {
        return new TableField(tableName);
        //throw new UnsupportedOperationException("Not implemented");
    }


    /**
     * Negates the given condition.
     *
     * @param condition the condition to be negated
     * @return negated condition
     */
    static Condition not(Condition condition) {
        return condition.not();
    }

    static Condition eq(Field field, Object value) {
        if (value instanceof Field valueAsField) {
            return new FieldFieldComparisonCondition(ComparisonCondition.Operator.EQ, field, valueAsField);
        } else {
            return new FieldLiteralComparisonCondition(ComparisonCondition.Operator.EQ, field, value);
        }
        //throw new UnsupportedOperationException("Not implemented");
    }

    static Condition eq(Field field1, Field field2) {
        return new FieldFieldComparisonCondition(ComparisonCondition.Operator.EQ, field1, field2);
        //throw new UnsupportedOperationException("Not implemented");
    }

    static Condition gt(Field field, Object value) {
        if (value instanceof Field valueAsField) {
            return new FieldFieldComparisonCondition(ComparisonCondition.Operator.GT, field, valueAsField);
        } else {
            return new FieldLiteralComparisonCondition(ComparisonCondition.Operator.GT, field, value);
        }

        //throw new UnsupportedOperationException("Not implemented");
    }

    static Condition gt(Field field1, Field field2) {
        return new FieldFieldComparisonCondition(ComparisonCondition.Operator.GT, field1, field2);
        //throw new UnsupportedOperationException("Not implemented");
    }

    static Condition lt(Field field, Object value) {
        if (value instanceof Field valueAsField) {
            return new FieldFieldComparisonCondition(ComparisonCondition.Operator.LT, field, valueAsField);
        } else {
            return new FieldLiteralComparisonCondition(ComparisonCondition.Operator.LT, field, value);
        }

    //throw new UnsupportedOperationException("Not implemented");
    }

    static Condition lt(Field field1, Field field2) {
        return new FieldFieldComparisonCondition(ComparisonCondition.Operator.LT, field1, field2);
        //throw new UnsupportedOperationException("Not implemented");
    }

}
