package cz.fi.muni.pb162.sqlike.data.table.value;

import cz.fi.muni.pb162.sqlike.data.table.MyColumn;
import cz.fi.muni.pb162.sqlike.data.type.MyType;

import java.util.Objects;

/**
 * Class to represent single Value
 * Constains attributes ValueType, ActualValue and value name i.e. name of column in table (id, salary, etc..)
 *
 * @author Stanislav Vallus
 */
public class MyValue implements Value {
    private final MyType valueType;
    private final String nameOfValue;
    private final String originalFieldName;
    private final Object actualValue;

    public MyValue(Object actualValue, MyColumn column, String originalFieldName) {
        this.valueType = column.getType();
        this.nameOfValue = column.getName();
        this.originalFieldName = originalFieldName;
        this.actualValue = actualValue;
    }

    public MyValue(Object actualValue, MyColumn column) {
        this(actualValue, column, column.getName());
    }

    @Override
    public MyType getType() { return this.valueType; }

    @Override
    public String getName() {
        return this.nameOfValue;
    }

    public String getOriginalFieldName() {
        return this.originalFieldName;
    }

    @Override
    public Object getValue() { return this.actualValue; }


    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj.getClass() != getClass()) return false;
        MyValue otherValue = (MyValue) obj;
        return Objects.equals(getType(), otherValue.getType()) && Objects.deepEquals(getValue(), otherValue.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getValue(), getType());
    }

    @Override
    public String toString() {
        Object val = getValue();
        String valStr = (val == null) ? "NULL" : val.toString();
        if (getType() == MyType.TEXT && val != null) {
            valStr = "'" + valStr.replace("'", "''") + "'";
        }

        return valStr;
    }


    @Override
    public int compareTo(Value v) {
        if (!(v instanceof MyValue other)) {
            throw new ClassCastException("Cannot compare MyValue with " + v.getClass());
        }
        if (getType() != other.getType()) {
            throw new ClassCastException("Cannot compare two different types: " + getType() + " vs " + other.getType());
        }
        Object val1 = this.getValue();
        Object val2 = other.getValue();

        if (val1 == null && val2 == null) return 0;
        if (val1 == null) return -1;
        if (val2 == null) return 1;

        try {
            return ((Comparable) val1).compareTo(val2);
        } catch (ClassCastException e) {
            throw new IllegalStateException("Type mismatch during comparison despite initial check: " + e.getMessage(), e);
        }
    }
}
