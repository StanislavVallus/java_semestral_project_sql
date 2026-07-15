package cz.fi.muni.pb162.sqlike.data.table;

import cz.fi.muni.pb162.sqlike.data.type.MyType;

/**
 * Represents column in a table
 * Have params of TypeOfColumn, name of column (such as id, salary etc...) and boolean value of
 * whether is column prmaryKeyColumn or not
 *
 * @author Stanislav Vallus
 */
public class MyColumn {
    private final String name;
    private final MyType type;
    private boolean isPrimaryKeyColumn;

    /**
     * Takes name of column and type of column, both as a string, and makes a new column
     * default isPrimaryKeyColumn value is false. It could be set to true later while creating table
     *
     * @param name name of column
     * @param type type of column
     */
    public MyColumn(String name, String type) {
        this.name = name;
        this.type = switch (type) {
            case "REAL" -> MyType.REAL;
            case "TEXT" -> MyType.TEXT;
            case "INTEGER" -> MyType.INTEGER;
            default -> null;
        };
        this.isPrimaryKeyColumn = false;
    }

    public String getName() {
        return name;
    }
    public MyType getType() {
        return type;
    }
    public Boolean getIsPrimaryKeyColumn () {
        return isPrimaryKeyColumn;
    }
    public void setIsPrimaryKeyColumn(Boolean bool) {
        isPrimaryKeyColumn = bool;
    }
}
