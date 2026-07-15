package cz.fi.muni.pb162.sqlike.data.table.row;

import cz.fi.muni.pb162.sqlike.data.table.MyColumn;
import cz.fi.muni.pb162.sqlike.data.table.value.MyValue;
import cz.fi.muni.pb162.sqlike.data.table.value.Value;
import cz.fi.muni.pb162.sqlike.data.type.MyType;
import cz.fi.muni.pb162.sqlike.query.result.ResultRow;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Class represents row in table
 * it is implemented as list of values
 *
 * @author Stanislav Vallus
 */
public class MyRow implements Row, ResultRow {
    private final List<MyValue> listOfValues;
    private final String associatedTableName;

    /**
     * Creates a new row based on the full table schema and a map of provided values.
     * Columns in the schema that are not present in the providedValues map will be assigned null.
     * The order of values in the created row will match the order of columns in the tableSchema.
     *
     * @param tableSchema The complete array of MyColumn objects for the target table.
     * @param providedValues A map where keys are column names (from the INSERT query)
     * and values are the corresponding data to be inserted.
     * @param tableName The name of the table this row belongs to.
     * @throws NullPointerException if tableSchema, providedValues, or tableName is null.
     * @throws IllegalArgumentException if a key in providedValues does not correspond to a column name in tableSchema.
     */
    public MyRow(MyColumn[] tableSchema, Map<String, Object> providedValues, String tableName) {
        Objects.requireNonNull(tableSchema, "Table schema cannot be null");
        Objects.requireNonNull(providedValues, "Provided values map cannot be null");
        this.associatedTableName = Objects.requireNonNull(tableName, "Table name cannot be null");
        this.listOfValues = new ArrayList<>(tableSchema.length);

        Set<String> schemaColumnNames = Arrays.stream(tableSchema)
                .map(MyColumn::getName)
                .collect(Collectors.toSet());
        for (String providedColName : providedValues.keySet()) {
            if (!schemaColumnNames.contains(providedColName)) {
                throw new IllegalArgumentException("Column '" + providedColName + "' specified in INSERT does not exist in table '" + tableName + "'.");
            }
        }

        for (MyColumn column : tableSchema) {
            String colName = column.getName();
            Object value = providedValues.getOrDefault(colName, null);
            this.listOfValues.add(new MyValue(value, column));
        }
    }



    /**
     * created just an empty ArrayList, which is used in selectMethod
     */
    public MyRow(String associatedTableName) {
        listOfValues = new ArrayList<>();
        this.associatedTableName = associatedTableName;
    }

    /**
     * Overloaded constructor which takes Array of objects for general purposes
     * and array of columns. It creates values based on type of objects and assigned to its columns
     *
     * @param values array of Objects ()
     * @param columns given columns
     */
    public MyRow(Object[] values, MyColumn[] columns, String associatedTableName) {
        listOfValues = new ArrayList<>();
        this.associatedTableName = associatedTableName;
        for (int i = 0; i < values.length; ++i) {
            listOfValues.add(new MyValue(values[i], columns[i]));
        }
    }

    /**
     * Creates a new row from a pre-defined list of MyValue objects and associates a table name.
     * Used internally, for example, when reconstructing an updated row.
     *
     * @param values The list of MyValue objects for the row (List is copied). Cannot be null.
     * @param tableName The non-null name of the table this row belongs to.
     * @throws NullPointerException if values or tableName is null.
     */
    public MyRow(List<MyValue> values, String tableName) {
        this.listOfValues = new ArrayList<>(Objects.requireNonNull(values, "Value list cannot be null"));
        this.associatedTableName = Objects.requireNonNull(tableName, "Table name cannot be null for a ResultRow");
    }

    @Override
    public Value[] getValues() {
        return listOfValues.toArray(new Value[0]);
    }

    /**
     * Used in select method,
     * @param value given value to be added to row
     */
    public void addValueToRow(MyValue value) {
        listOfValues.add(value);
    }

    @Override
    public MyValue getValue(String name) {
        if (listOfValues == null) return null;

        for (MyValue value : listOfValues) {
            if (value != null) {
                if (value.getName() != null && value.getName().equals(name)) {
                    return value;
                }

                if (value.getOriginalFieldName() != null && value.getOriginalFieldName().equals(name)) {
                    return value;
                }
            }
        }
        return null;
    }


    @Override
    public String toString() {
        StringBuilder str = new StringBuilder();
        if (listOfValues == null || listOfValues.isEmpty()) {
            return "";
        }
        for(int i = 0; i < listOfValues.size() - 1; ++i) {
            str.append(listOfValues.get(i).toString()).append("|");
        }
        str.append(listOfValues.getLast().toString());
        return str.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj.getClass() != getClass()) {
            return false;
        }
        MyRow other = (MyRow) obj;
        return Arrays.deepEquals(getValues(), other.getValues()) &&
                Objects.equals(this.associatedTableName, other.associatedTableName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(Arrays.hashCode(getValues()), associatedTableName);
    }

    @Override
    public Optional<Integer> getInt(String columnName) {
        MyValue value = getValue(columnName);
        if (value != null && value.getType() == MyType.INTEGER &&
                value.getValue() instanceof Integer) {
            return Optional.of((Integer) value.getValue());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Double> getDouble(String columnName) {
        MyValue value = getValue(columnName);
        if (value != null && value.getType() == MyType.REAL &&
            value.getValue() instanceof Double) {
            return Optional.of((Double) value.getValue());
        }
        return Optional.empty();
    }

    @Override
    public Optional<String> getString(String columnName) {
        MyValue value = getValue(columnName);
        if (value != null && value.getType() == MyType.TEXT &&
            value.getValue() instanceof String) {
            return Optional.of((String) value.getValue());
        }
        return Optional.empty();
    }

    @Override
    public String getTableName() {
        return associatedTableName;
    }
}
