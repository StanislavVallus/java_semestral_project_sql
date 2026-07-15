package cz.fi.muni.pb162.sqlike.query;


/**
 * This represents Query CREATE_TABLE
 *
 * @author Stanislav Vallus
 */
public class MyCreateTableQuery extends MyAbstractQuery {
    private final String tableName;
    private final String[] columnNames;
    private final String[] columnTypes;
    private final String primaryKey;

    public MyCreateTableQuery(String tableName, String[] columnNames, String[]columnTypes, String primaryKey) {
        this.tableName = tableName;
        this.columnTypes = columnTypes;
        this.columnNames = columnNames;
        this.primaryKey = primaryKey;
    }

    public String getPrimaryKey() {
        return primaryKey;
    }
    public String getTableName() {
        return tableName;
    }
    public String[] getColumnNames() {
        return columnNames;
    }
    public String[] getColumnTypes() {
        return columnTypes;
    }

    public String toSqlString() {
        StringBuilder str = new StringBuilder("CREATE TABLE ").append(tableName).append(" (");
        for (int i = 0; i < columnNames.length; ++i) {
            str.append(columnNames[i]).append(" ").append(columnTypes[i]);
            if (columnNames[i].equals(primaryKey)) {
                str.append(" PRIMARY KEY");
            }
            str.append(", ");
        }
        str.append(");");
        return str.toString().replace(", );", ");");
    }
    public MyQueryType getQueryType() {
        return MyQueryType.CREATE_TABLE;
    }
}
