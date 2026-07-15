package cz.fi.muni.pb162.sqlike.data.table;

import cz.fi.muni.pb162.sqlike.data.table.row.MyRow;
import cz.fi.muni.pb162.sqlike.data.table.row.Row;
import cz.fi.muni.pb162.sqlike.data.table.value.MyValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represelnts table, have name, columns and rows
 *
 * @author Stanislav Vallus
 */
public class MyTable implements Table{
    private String name;
    private final List<MyColumn> columns;
    private List<Row> rows;

    public MyTable(String name) {
        this.name = name;
        columns = new ArrayList<>();
        rows = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public List<Row> getRows() {
        return rows;
    }

    public void setRows(List<Row> newRows) {
        rows = new ArrayList<>(Objects.requireNonNull(newRows));
    }

    @Override
    public String getPrimaryKeyColumnName() {
        for (MyColumn column : columns) {
            if (column.getIsPrimaryKeyColumn()) {
                return column.getName();
            }
        }
        return null;
    }

    @Override
    public String[] getColumnNames() {
        String[] columnNames = new String[columns.size()];
        for (int i = 0; i < columnNames.length; ++i) {
            columnNames[i] = columns.get(i).getName();
        }
        return columnNames;
    }


    /**
     * Two tables are equal if they have same names and same columns
     * @param obj oter (possibly) table
     * @return if obj equals to table
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        MyTable otherTable = (MyTable) obj;
        if (!name.equals(otherTable.name)) {
            return false;
        }
        if (columns.size() != otherTable.columns.size()) {
            return false;
        }
        for (int i = 0; i < columns.size(); ++i) {
            if(!columns.get(i).getName().equals(otherTable.columns.get(i).getName())) {
                return false;
            }
            if(!columns.get(i).getType().equals(otherTable.columns.get(i).getType())) {
                return false;
            }
        }
        return true;
    }

    /**
     *
     * @return String representations of table given by column names and types
     */
    @Override
    public String toString(){
        StringBuilder stringRepresentation = new StringBuilder();
        for(int i = 0; i < columns.size(); ++i) {
            stringRepresentation.append(i).append("|").append(columns.get(i).getName());
            stringRepresentation.append("|").append(columns.get(i).getType()).append(System.lineSeparator());
        }
        return stringRepresentation.toString();
    }

    /**
     * Takes an array of rows which should be inserted into the table
     * and tries to insert them all. If insertion of some row fails, it moves on.
     *
     * @param rows rows to be inserted
     * @return number of inserted rows
     */
    @Override
    public int insert(Row[] rows) {
        int counter = 0;
        for (Row row : rows) {
            if (addRow(row)) {
                counter++;
            }
        }
        return counter;
    }

    /**
     * Method to insert row, to table
     *
     * @param row row to be inserted
     * @return true if insertion was successfull, otherwise fale
     */
    public boolean addRow(Row row) {
        if (row.getValues().length != columns.size()) {
            return false;
        }

        for (int i = 0; i < columns.size(); ++i) {
            if(!columns.get(i).getType().equals(row.getValues()[i].getType())) {
                return false;
            }
        }

        MyValue rowId = (MyValue) row.getValue(getPrimaryKeyColumnName());
        for (Row otherRow : rows) {
            MyValue otherRowValue = (MyValue) otherRow.getValue(getPrimaryKeyColumnName());
            if (otherRowValue != null && otherRowValue.equals(rowId)) {
                return false;
            }
        }
        rows.add(row);
        return true;
    }

    /**
     * Method to select columns. If columns == null, that means,
     * select was called from select all i.e. select *, in that case we give back all
     * columns for all rows from table
     *
     * @param columns columns to select (if empty, all columns are selected)
     * @return rows with selected columns
     */
    @Override
    public MyRow[] select(String... columns) {
        if(columns == null || columns.length == 0) {
            return rows.toArray(new MyRow[0]);
        }
        List<MyRow> rowsWithSelectedColumns = new ArrayList<>();
        for (Row row : rows) {
            MyRow newRow = new MyRow(name);
            for (String col : columns) {
                newRow.addValueToRow((MyValue) row.getValue(col));
            }
            rowsWithSelectedColumns.add(newRow);
        }
        return rowsWithSelectedColumns.toArray(new MyRow[0]);
    }

    /**
     * Adds column to columns
     * @param column to add
     */
    public void addColumn(MyColumn column) {
        columns.add(Objects.requireNonNull(column));
    }


    public MyColumn[] getColumns() {
        return columns.toArray(new MyColumn[0]);
    }

    public void setName(String newName) {
        this.name = Objects.requireNonNull(newName);
    }

    public boolean dropColumnDefinition(String columnName) {
        return this.columns.removeIf(col -> col.getName().equals(columnName));
    }
}
